@file:Suppress("UnstableApiUsage")

plugins {
    id("net.neoforged.moddev.legacyforge")
    id("dev.kikugie.postprocess.jsonlang")
    id("me.modmuss50.mod-publish-plugin")
    id("maven-publish")
    id("unusual_furniture.package-info")
    // Data generation only runs on the newest version, Forge 1.20.1 reads a converted copy
    id("unusual_furniture.legacy-data")
}

val dotenv = rootProject.extra["dotenv"] as? Map<*, *> ?: emptyMap<String, String>()
fun env(name: String): String? =
    providers.environmentVariable(name).orNull ?: (dotenv[name] as? String)

val javaVersion = JavaVersion.VERSION_17
val mixinRefmap = "${property("mod.id")}.refmap.json"
val mixinConfig = "${property("mod.id")}.mixins.json"

tasks.named<ProcessResources>("processResources") {
    fun prop(name: String) = project.property(name) as String

    val props = HashMap<String, String>().apply {
        this["version"] = prop("mod.version")
        this["minecraft"] = prop("mod.mc_dep_forgelike")
        this["loader"] = prop("mod.loader_dep_forge")
        this["javaVersion"] = "JAVA_${javaVersion.majorVersion}"
        this["pack_format"] = prop("mod.pack_format")
    }

    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta", mixinConfig)) {
        expand(props)
    }
    // Legacy Forge needs the refmap to be named in the mixin config
    filesMatching(mixinConfig) {
        filter { if (it == "{") """{ "refmap": "$mixinRefmap",""" else it }
    }
}

version = "${property("mod.version")}+${property("deps.minecraft")}-forge"
base.archivesName = property("mod.id") as String

jsonlang {
    languageDirectories = listOf("assets/${property("mod.id")}/lang")
    prettyPrint = true
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
    exclusiveContent {
        forRepository { maven("https://cursemaven.com") }
        filter { includeGroup("curse.maven") }
    }
    exclusiveContent {
        forRepository { maven("https://maven.parchmentmc.org") }
        filter { includeGroupAndSubgroups("org.parchmentmc") }
    }
}

legacyForge {
    version = property("deps.forge") as String
    validateAccessTransformers = true

    runs {
        register("client") {
            gameDirectory = file("run/")
            client()
        }
        register("server") {
            gameDirectory = file("run/")
            server()
        }
    }

    mods {
        register(property("mod.id") as String) {
            sourceSet(sourceSets["main"])
        }
    }
}

mixin {
    add(sourceSets["main"], mixinRefmap)
    config(mixinConfig)
}

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.0")!!)
    implementation(jarJar("io.github.llamalad7:mixinextras-forge:0.5.0")!!)
    compileOnly("org.jspecify:jspecify:1.0.0")
}

tasks {
    processResources {
        exclude("**/fabric.mod.json", "**/*.accesswidener", "**/neoforge.mods.toml", "data/neoforge/**")
    }

    jar {
        manifest.attributes("MixinConfigs" to mixinConfig)
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        from(named<Jar>("reobfJar").map { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
        dependsOn("build")
    }
}

java {
    withSourcesJar()
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

// Compiles against the Java version's own library, not the newer JDK Gradle runs on
tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion.majorVersion.toInt()
}

val additionalVersionsStr = findProperty("publish.additionalVersions") as String?
val additionalVersions: List<String> = additionalVersionsStr
    ?.split(",")
    ?.map { it.trim() }
    ?.filter { it.isNotEmpty() }
    ?: emptyList()

publishMods {
    file = tasks.named<Jar>("reobfJar").map { it.archiveFile.get() }
    additionalFiles.from(tasks.named<org.gradle.jvm.tasks.Jar>("sourcesJar").map { it.archiveFile.get() })

    type = STABLE
    displayName = "${property("mod.name")} ${property("mod.version")} for ${stonecutter.current.version} Forge"
    version = "${property("mod.version")}+${property("deps.minecraft")}-forge"
    changelog = provider { rootProject.file("CHANGELOG-LATEST.md").readText() }
    modLoaders.add("forge")

    modrinth {
        projectId = property("publish.modrinth") as String
        accessToken = env("MODRINTH_API_KEY")
        environment = CLIENT_AND_SERVER
        minecraftVersions.add(stonecutter.current.version)
        minecraftVersions.addAll(additionalVersions)
    }

    curseforge {
        projectId = property("publish.curseforge") as String
        accessToken = env("CURSEFORGE_API_KEY")
        client = true
        server = true
        minecraftVersions.add(stonecutter.current.version)
        minecraftVersions.addAll(additionalVersions)
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            groupId = property("mod.group") as String
            artifactId = (property("mod.id") as String) + "-forge"
            version = (property("mod.version") as String) + "+${property("deps.minecraft")}"
            from(components["java"])
        }
    }
    repositories {
        mavenLocal()
        maven {
            name = "macuguita"
            url = uri("https://maven.macuguita.com/releases")

            credentials {
                username = env("MAVEN_USERNAME")
                password = env("MAVEN_KEY")
            }
        }
    }
}
