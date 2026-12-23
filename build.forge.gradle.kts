import me.modmuss50.mpp.ReleaseType
import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
	id("net.neoforged.moddev.legacyforge")
	id("me.modmuss50.mod-publish-plugin")
	`maven-publish`
	alias(ft.plugins.default)
}

// DO NOT set group = ...!
version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-forge"

val requiredJava: JavaVersion = JavaVersion.VERSION_17

// This can be used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
	?.asList().orEmpty().map { it.toString() }

// Adds the `client` source set used by Fabric to the main sources.
// Forge doesn't support split sources, so this option only mimics them, and relies on Fabric to verify the code.
sourceSets {
	main {
		java.srcDir("src/client/java")
		resources.srcDir("src/client/resources")
		// Data generation runs on Fabric, the other loader of the same version reads its output
		resources.srcDir(rootProject.file("versions/${sc.current.version}-fabric/src/main/generated"))
		resources.exclude(".cache/**")
	}
}

val mixinRefmap = "${sc.properties["mod.id"]}.refmap.json"
val mixinConfig = "${sc.properties["mod.id"]}.mixins.json"
val clientMixinConfig = "${sc.properties["mod.id"]}.client.mixins.json"

legacyForge {
	enable {
		forgeVersion = sc.properties["deps.forge_loader"]
	}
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

mixin {
	add(sourceSets.main.get(), mixinRefmap)
	config(mixinConfig)
	config(clientMixinConfig)
}

fletchingTable {
	// Registers the classes annotated with `@Mixin` in the mixin configs
	mixins.configure(sourceSets.main) {
		mixin(mixinConfig)
		mixin(clientMixinConfig, "client") { env("CLIENT") }
	}
}

dependencies {
	annotationProcessor("org.spongepowered:mixin:${sc.properties["deps.mixin"]}:processor")
	compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:${sc.properties["deps.mixinextras"]}")!!)
	implementation("io.github.llamalad7:mixinextras-forge:${sc.properties["deps.mixinextras"]}")
    jarJar("io.github.llamalad7:mixinextras-forge:${sc.properties["deps.mixinextras"]}:slim")
	compileOnly("org.jspecify:jspecify:${sc.properties["deps.jspecify"]}")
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
			register("pack_format", "mod.pack_format")
		}

		filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) { expand(props) }

		val mixinJava = "JAVA_${requiredJava.majorVersion}"
		inputs.property("java", mixinJava)
		// Legacy Forge needs the refmap to be named in the mixin config
		// A copy of its own, as the configuration cache cannot keep a reference to this script
		val refmap = mixinRefmap
		filesMatching("*.mixins.json") {
			expand("java" to mixinJava)
			filter { line: String -> if (line == "{") """{ "refmap": "$refmap",""" else line }
		}

		exclude("fabric.mod.json", "**/*.accesswidener", "META-INF/neoforge.mods.toml", "data/neoforge/**", "**/.DS_Store")
	}

	named("createMinecraftArtifacts") {
		dependsOn("stonecutterGenerate")

		// Recompiling Minecraft for multiple versions in parallel can slow down the system
		usesService(StonecutterTaskMutexService.create(gradle, name))
	}

	jar {
		val licenseName = "${sc.properties["mod.name"]}_LICENSE"
		from(rootProject.file("LICENSE")) { rename { licenseName } }
		manifest.attributes("MixinConfigs" to "$mixinConfig,$clientMixinConfig")
	}

	register<Copy>("buildAndCollect") {
		group = "build"
		description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

		inputs.property("version", sc.properties["mod.version"])
		from(named<Jar>("reobfJar").flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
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
	file = tasks.named<Jar>("reobfJar").flatMap { it.archiveFile }
	additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
	displayName = "${sc.properties["mod.name"]} Forge ${sc.properties["mod.version"]} for ${sc.current.version}"
	version = "${sc.properties["mod.version"]}+${sc.current.version}-forge"
	changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG-latest.md")).asText
	modLoaders.add("forge")

	if (publishMr) modrinth {
		projectId = sc.properties["publish.modrinth_id"]
		accessToken = modrinthToken
		environment = CLIENT_AND_SERVER
		minecraftVersions.addAll(compatibleVersions)
	}

	if (publishCf) curseforge {
		projectId = sc.properties["publish.curseforge_id"]
		accessToken = curseforgeToken
		minecraftVersions.addAll(compatibleVersions)
		client = true
		server = true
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
			artifactId = "${sc.properties["mod.id"]}-forge"
			from(components["java"])
		}
	}
}
