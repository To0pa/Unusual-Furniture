import me.modmuss50.mpp.ReleaseType
import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
	// This plugin applies the correct loom variant based on the Minecraft version
	id("dev.kikugie.loom-back-compat")
	id("me.modmuss50.mod-publish-plugin")
	`maven-publish`
	alias(ft.plugins.default)
	alias(ft.plugins.fabric)
}

// DO NOT set group = ...!
version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-fabric"

val requiredJava: JavaVersion = when {
	sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
	sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
	else -> JavaVersion.VERSION_17
}

// This can be used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
	?.asList().orEmpty().map { it.toString() }

loom {
	// Separates client-only code into a dedicated `client` source set
	splitEnvironmentSourceSets()
	mods {
		register(sc.properties["mod.id"]) {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
	fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection

	decompilerOptions.named("vineflower") {
		options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
	}

	runConfigs.all {
		preferGradleTask = true
		generateRunConfig = true
		runDirectory = rootProject.file("run") // Shares the run directory between versions
		jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
	}
}

// Writes to versions/<version>-fabric/src/main/generated, which the other loader of that version reads too
fabricApi.configureDataGeneration {
	client = true
	modId = sc.properties["mod.id"]
}

tasks.named("runDatagen") {
	usesService(StonecutterTaskMutexService.create(gradle, name))
}

fletchingTable {
	// Registers the classes annotated with `@Mixin` in the mixin configs
	mixins.configure(sourceSets.main) {
		mixin("${sc.properties["mod.id"]}.mixins.json")
	}
	mixins.configure("client") {
		mixin("${sc.properties["mod.id"]}.client.mixins.json") { env("CLIENT") }
	}

	// Adds the classes annotated with `@Entrypoint` to fabric.mod.json
	fabric.configure(sourceSets.main) {
		entrypoint("fabric-datagen", "net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint")
		sourceSet("client")
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	// Applies Mojang Mappings on obfuscated versions
	loomx.applyMojangMappings()

	// Use `mod{dependency type}` even on 26.1+ - loom-back-compat converts them
	modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
	compileOnly("org.jspecify:jspecify:${sc.properties["deps.jspecify"]}")

	modLocalRuntime("com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}")

	// Tells where Sable's sub-levels are drawn, does nothing when Sable is not installed
	if (sc.current.version == "1.21.1") {
		include(modImplementation("dev.ryanhcode.sable-companion:sable-companion-fabric-1.21.1:${sc.properties["deps.sable_companion"]}")!!)
	}

	// common optimization mods to test
	if (sc.current.version == "1.21.1") {
		modLocalRuntime("maven.modrinth:sodium:mc1.21.1-0.8.13-fabric")
		modLocalRuntime("maven.modrinth:ferrite-core:7.0.3-fabric")
		modLocalRuntime("maven.modrinth:lithium:mc1.21.1-0.15.4-fabric")
		modLocalRuntime("maven.modrinth:modernfix:5.25.1+mc1.21.1")
		modLocalRuntime("dev.lambdaurora.lambdynamiclights:lambdynamiclights-runtime:4.8.11+1.21.1")
		modLocalRuntime("maven.modrinth:scalablelux:0.3.0-alpha.0.7+1.21.1")
		modLocalRuntime("dev.emi:emi-fabric:1.1.24+1.21.1")
	}
}

configurations.all {
	resolutionStrategy {
		force("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	}
}

java {
	withSourcesJar()
	targetCompatibility = requiredJava
	sourceCompatibility = requiredJava

	toolchain {
		vendor = JvmVendorSpec.ADOPTIUM
		languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
	}
}

tasks {
	// The client source set has resources of its own
	withType<ProcessResources>().configureEach {
		val mixinJava = "JAVA_${requiredJava.majorVersion}"
		inputs.property("java", mixinJava)
		filesMatching("*.mixins.json") { expand("java" to mixinJava) }
	}

	processResources {
		fun MutableMap<String, String>.register(key: String, property: String) {
			val value: String = sc.properties[property]
			inputs.property(key, value)
			set(key, value)
		}

		val props = buildMap {
			register("id", "mod.id")
			register("name", "mod.name")
			register("version", "mod.version")
			register("description", "mod.description")
			register("license", "mod.license")
			register("loader_range", "mod.loader_range")
			register("minecraft", "mod.mc_compat")
		}

		filesMatching("fabric.mod.json") { expand(props) }

		exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta", ".cache/**", "**/.DS_Store")
	}

	jar {
		val licenseName = "${sc.properties["mod.name"]}_LICENSE"
		from(rootProject.file("LICENSE")) { rename { licenseName } }
	}

	register<Copy>("buildAndCollect") {
		group = "build"
		description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

		inputs.property("version", sc.properties["mod.version"])
		// loomx.mod(Sources)Jar returns the jar task for the applied loom variant
		from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
		into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
	}

	withType<AbstractPublishToMaven>().configureEach {
		usesService(StonecutterTaskMutexService.create(gradle, name))
	}
}

publishMods {
	val modrinthToken: String? = env.fetchOrNull("MODRINTH_TOKEN")
	val publishMr: Boolean = sc.properties.getAs("publish.modrinth")
	val curseforgeToken: String? = env.fetchOrNull("CURSEFORGE_TOKEN")
	val publishCf: Boolean = sc.properties.getAs("publish.curseforge")
	val releaseToken: String? = env.fetchOrNull("GITHUB_TOKEN")
	val publishRelease: Boolean = sc.properties.getAs("publish.github")

	dryRun = sc.properties.getAs<Boolean>("publish.dry_run")
		|| (publishMr && modrinthToken == null)
		|| (publishCf && curseforgeToken == null)
		|| (publishRelease && releaseToken == null)
	type = ReleaseType.of(sc.properties["publish.status"])
	file = loomx.modJar.flatMap { it.archiveFile }
	additionalFiles.from(loomx.modSourcesJar.flatMap { it.archiveFile })
	displayName = "${sc.properties["mod.name"]} Fabric ${sc.properties["mod.version"]} for ${sc.current.version}"
	version = "${sc.properties["mod.version"]}+${sc.current.version}-fabric"
	changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG-latest.md")).asText
	modLoaders.add("fabric")
	modLoaders.add("quilt")

	if (publishMr) modrinth {
		projectId = sc.properties["publish.modrinth_id"]
		accessToken = modrinthToken
		environment = CLIENT_AND_SERVER
		minecraftVersions.addAll(compatibleVersions)
		requires("fabric-api")
		optional("offgrid")
		optional("sable")
	}

	if (publishCf) curseforge {
		projectId = sc.properties["publish.curseforge_id"]
		accessToken = curseforgeToken
		minecraftVersions.addAll(compatibleVersions)
		client = true
		server = true
		requires("fabric-api")
		optional("offgrid")
		optional("sable")
	}

	if (publishRelease) github {
		accessToken = releaseToken
		parent(rootProject.tasks.named("publishGithub"))
	}
}

publishing {
	repositories {
		val mavenUsername: String? = env.fetchOrNull("MAVEN_USERNAME")
		val mavenPassword: String? = env.fetchOrNull("MAVEN_PASSWORD")
		if (sc.properties.getAs<Boolean>("publish.maven") && mavenUsername != null && mavenPassword != null) maven(sc.properties["publish.maven_url"]) {
			name = "Maven"
			credentials {
				username = mavenUsername
				password = mavenPassword
			}
		}
	}

	publications {
		register<MavenPublication>("maven") {
			groupId = sc.properties["mod.group"]
			artifactId = "${sc.properties["mod.id"]}-fabric"
			from(components["java"])
		}
	}
}
