import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.writeText
import org.jetbrains.gradle.ext.settings
import org.jetbrains.gradle.ext.taskTriggers
import org.gradle.plugins.ide.idea.model.IdeaModel

plugins {
    java
}

rootProject.pluginManager.apply("idea")
rootProject.pluginManager.apply("org.jetbrains.gradle.plugin.idea-ext")

abstract class GeneratePackageInfos : DefaultTask() {

    @get:SkipWhenEmpty
    @get:InputFiles
    abstract val sourceRoots: ConfigurableFileCollection

    /** Source roots whose packages already get their package-info.java elsewhere. */
    @get:InputFiles
    abstract val skippedRoots: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Input
    abstract val projectName: Property<String>

    @TaskAction
    fun run() {
        // Packages move and disappear, so nothing is kept from an earlier run
        outputDir.get().asFile.deleteRecursively()
        val output = outputDir.get().asFile.toPath().createDirectories()

        sourceRoots.files
            .filter(File::isDirectory)
            .forEach { sourceRoot -> generateForRoot(sourceRoot.toPath(), output) }
    }

    private fun generateForRoot(sourceRoot: java.nio.file.Path, output: java.nio.file.Path) {
        Files.walk(sourceRoot).use { stream ->
            stream.filter { it.isDirectory() }.forEach { dir ->
                val containsSource = dir.listDirectoryEntries().any {
                    it.isRegularFile() &&
                            (it.fileName.toString().endsWith(".java") || it.fileName.toString().endsWith(".kt"))
                }
                if (!containsSource) return@forEach

                val relativePath = sourceRoot.relativize(dir)
                if (relativePath.toString().isEmpty()) return@forEach

                val inOtherRoot = skippedRoots.files.any { root ->
                    root.resolve(relativePath.toString()).listFiles()?.any { it.name.endsWith(".java") } == true
                }
                if (inOtherRoot) return@forEach

                val existingPackageInfo = dir.resolve("package-info.java")
                if (existingPackageInfo.exists()) return@forEach

                val target = output.resolve(relativePath)
                target.createDirectories()

                val packageName = relativePath.toString().replace(File.separatorChar, '.')

                target.resolve("package-info.java").writeText(
                    """
                    |/**
                    | * Auto-generated package-info for ${projectName.get()}.
                    | */
                    |@NullMarked
                    |package $packageName;
                    |
                    |import org.jspecify.annotations.NullMarked;
                    |""".trimMargin()
                )
            }
        }
    }
}

// Hardcoded to the shared stonecutter source root
val mainSourceDir = rootProject.file("src/main/java")
val clientSourceDir = rootProject.file("src/client/java")

val mainOutputDir = rootProject.file("src/generated/main/java")
val clientOutputDir = rootProject.file("src/generated/client/java")

data class PackageInfoTarget(val sourceDir: File, val outputDir: File)

val targets = mapOf(
    "main" to PackageInfoTarget(mainSourceDir, mainOutputDir),
    "client" to PackageInfoTarget(clientSourceDir, clientOutputDir)
)

// Both tasks exist in every project: Forge and NeoForge have no client source set, but compile its packages
targets.forEach { (sourceSetName, target) ->
    val capitalized = sourceSetName.replaceFirstChar { it.uppercase() }
    val generateTaskName = "generate${capitalized}PackageInfos"
    val cleanTaskName = "clean${capitalized}PackageInfos"
    if (generateTaskName !in rootProject.tasks.names) {
        rootProject.tasks.register<GeneratePackageInfos>(generateTaskName) {
            group = "generation"
            description = "Generates package-info.java files for the $sourceSetName source set."
            sourceRoots.from(target.sourceDir)
            if (sourceSetName == "client") skippedRoots.from(mainSourceDir)
            outputDir.set(target.outputDir)
            projectName.set(rootProject.name)
        }
    }
    if (cleanTaskName !in rootProject.tasks.names) {
        rootProject.tasks.register<Delete>(cleanTaskName) {
            group = "generation"
            description = "Deletes generated package-info.java files for the $sourceSetName source set."
            delete(target.outputDir)
        }
    }
}

if ("generatePackageInfos" !in rootProject.tasks.names) {
    val generateAll = rootProject.tasks.register("generatePackageInfos") {
        group = "generation"
        description = "Generates package-info.java files for all source sets."
        dependsOn(targets.keys.map { "generate${it.replaceFirstChar { c -> c.uppercase() }}PackageInfos" })
    }
    rootProject.tasks.register("cleanPackageInfos") {
        group = "generation"
        description = "Deletes generated package-info.java files for all source sets."
        dependsOn(targets.keys.map { "clean${it.replaceFirstChar { c -> c.uppercase() }}PackageInfos" })
    }

    val ideaModel = rootProject.extensions.getByType<IdeaModel>()
    ideaModel.project.settings {
        taskTriggers {
            afterSync(generateAll)
        }
    }
    ideaModel.module.generatedSourceDirs.addAll(targets.values.map { it.outputDir })
}

sourceSets.configureEach {
    val sourceSetName = name
    targets[sourceSetName] ?: return@configureEach

    val capitalized = sourceSetName.replaceFirstChar { it.uppercase() }
    val generateTask = rootProject.tasks.named<GeneratePackageInfos>("generate${capitalized}PackageInfos")
    val cleanTask = rootProject.tasks.named<Delete>("clean${capitalized}PackageInfos")

    java.srcDir(generateTask)
    tasks.matching { it.name == "compileClientJava" }.configureEach { dependsOn(generateTask) }
    tasks.matching { it.name == "compileJava" }.configureEach { dependsOn(generateTask) }
    tasks.matching { it.name == "sourcesJar" }.configureEach { dependsOn(generateTask) }
    tasks.named("clean") { dependsOn(cleanTask) }
}
