import me.modmuss50.mpp.ReleaseType
import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
	id("net.neoforged.moddev")
	id("me.modmuss50.mod-publish-plugin")
	`maven-publish`
	alias(ft.plugins.default)
}

// DO NOT set group = ...!
version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-neoforge"

val requiredJava: JavaVersion = when {
	sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
	else -> JavaVersion.VERSION_21
}

// This can be used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
	?.asList().orEmpty().map { it.toString() }

// Adds the `client` source set used by Fabric to the main sources.
// NeoForge doesn't support split sources, so this option only mimics them, and relies on Fabric to verify the code.
sourceSets {
	main {
		java.srcDir("src/client/java")
		resources.srcDir("src/client/resources")
		// Data generation runs on Fabric, the other loader of the same version reads its output
		resources.srcDir(rootProject.file("versions/${sc.current.version}-fabric/src/main/generated"))
		resources.exclude(".cache/**")
	}
}

val localRuntime: Configuration = configurations.create("localRuntime")
configurations.runtimeClasspath { extendsFrom(localRuntime) }

neoForge {
	version = sc.properties["deps.neo_loader"]
	validateAccessTransformers = true

	mods {
		register(sc.properties["mod.id"]) {
			sourceSet(sourceSets.main.get())
		}
	}

	runs {
		register("client") {
			gameDirectory = rootProject.file("run") // Shares the run directory between versions
			client()
		}
		register("server") {
			gameDirectory = rootProject.file("run")
			server()
		}
	}
}

// IntelliJ adds its own launch task with the Java of the project SDK, which can be older than what
// the Minecraft version needs. This makes it use the toolchain, like the Gradle run tasks.
val toolchainLauncher = javaToolchains.launcherFor(java.toolchain)
val ideLaunchTasks = tasks.withType<JavaExec>().matching { it.name.endsWith("Main.main()") }
ideLaunchTasks.configureEach { javaLauncher = toolchainLauncher }
// IntelliJ sets the executable after creating the task, so it can only be replaced later
gradle.taskGraph.whenReady {
	ideLaunchTasks.configureEach { setExecutable(toolchainLauncher.get().executablePath.asFile.absolutePath) }
}

fletchingTable {
	// Registers the classes annotated with `@Mixin` in the mixin configs
	mixins.configure(sourceSets.main) {
		mixin("${sc.properties["mod.id"]}.mixins.json")
		mixin("${sc.properties["mod.id"]}.client.mixins.json", "client") { env("CLIENT") }
	}
}

val mappingsAttribute: Attribute<String> = Attribute.of("net.minecraft.mappings", String::class.java)

dependencies {
	attributesSchema {
		attribute(mappingsAttribute)
	}

	compileOnly("org.jspecify:jspecify:${sc.properties["deps.jspecify"]}")

	// Tells where Sable's sub-levels are drawn, does nothing when Sable is not installed
	if (sc.current.version == "1.21.1") {
		val sableCompanion = "dev.ryanhcode.sable-companion:sable-companion-common-1.21.1"
		val sableCompanionVersion: String = sc.properties["deps.sable_companion"]
		jarJar(implementation(sableCompanion) {
			version {
				strictly("[$sableCompanionVersion,2)")
				prefer(sableCompanionVersion)
			}
		})
	}

	// common optimization mods to test
	if (sc.current.version == "1.21.1") {
		localRuntime("maven.modrinth:sodium:mc1.21.1-0.8.13-neoforge")
		localRuntime("maven.modrinth:ferrite-core:7.0.3-neoforge")
		localRuntime("maven.modrinth:lithium:mc1.21.1-0.15.4-neoforge")
		localRuntime("maven.modrinth:modernfix:5.27.27+mc1.21.1")
		localRuntime("dev.lambdaurora.lambdynamiclights:lambdynamiclights-runtime:4.8.11+1.21.1") {
			attributes {
				attribute(mappingsAttribute, "mojmap")
			}
		}
		localRuntime("maven.modrinth:scalablelux:0.3.0-alpha.0.8+1.21.1")
		localRuntime("dev.emi:emi-neoforge:1.1.24+1.21.1")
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

		filesMatching("META-INF/neoforge.mods.toml") { expand(props) }

		val mixinJava = "JAVA_${requiredJava.majorVersion}"
		inputs.property("java", mixinJava)
		filesMatching("*.mixins.json") { expand("java" to mixinJava) }

		exclude("fabric.mod.json", "**/*.accesswidener", "META-INF/mods.toml", "pack.mcmeta", "**/.DS_Store")
	}

	named("createMinecraftArtifacts") {
		dependsOn("stonecutterGenerate")

		// Recompiling Minecraft for multiple versions in parallel can slow down the system
		usesService(StonecutterTaskMutexService.create(gradle, name))
	}

	jar {
		val licenseName = "${sc.properties["mod.name"]}_LICENSE"
		from(rootProject.file("LICENSE")) { rename { licenseName } }
	}

	register<Copy>("buildAndCollect") {
		group = "build"
		description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

		inputs.property("version", sc.properties["mod.version"])
		from(jar.flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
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
	file = tasks.jar.flatMap { it.archiveFile }
	additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
	displayName = "${sc.properties["mod.name"]} NeoForge ${sc.properties["mod.version"]} for ${sc.current.version}"
	version = "${sc.properties["mod.version"]}+${sc.current.version}-neoforge"
	changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG-latest.md")).asText
	modLoaders.add("neoforge")

	if (publishMr) modrinth {
		projectId = sc.properties["publish.modrinth_id"]
		accessToken = modrinthToken
		environment = CLIENT_AND_SERVER
		minecraftVersions.addAll(compatibleVersions)
		optional("offgrid")
		optional("sable")
	}

	if (publishCf) curseforge {
		projectId = sc.properties["publish.curseforge_id"]
		accessToken = curseforgeToken
		minecraftVersions.addAll(compatibleVersions)
		client = true
		server = true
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
			artifactId = "${sc.properties["mod.id"]}-neoforge"
			from(components["java"])
		}
	}
}
