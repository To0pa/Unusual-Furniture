import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive

/**
 * Data generation only runs on the newest Minecraft version, into the shared `src/main/generated`.
 * Versions before 1.20.5 read data packs in an older layout, so this plugin converts that output
 * into `build/generated/legacyData` and adds it to the main resources:
 *  - registry folders use their plural names (`recipe` -> `recipes`, `tags/block` -> `tags/blocks`, ...)
 *  - recipe results are `{"item": ...}` (or a plain id for stonecutting) instead of `{"id": ...}`
 *  - advancement item predicates list their items in an array
 */

plugins {
    java
}

abstract class ConvertLegacyData : DefaultTask() {

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val generatedDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    private val gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    // Folder renames inside data/<namespace>/, longest first.
    private val folderRenames = listOf(
        "tags/block/" to "tags/blocks/",
        "tags/item/" to "tags/items/",
        "tags/entity_type/" to "tags/entity_types/",
        "tags/fluid/" to "tags/fluids/",
        "advancement/" to "advancements/",
        "loot_table/" to "loot_tables/",
        "recipe/" to "recipes/",
    )

    @TaskAction
    fun run() {
        val input = generatedDir.get().asFile
        val output = outputDir.get().asFile
        output.deleteRecursively()

        input.walkTopDown().filter { it.isFile && !it.path.contains(".cache") }.forEach { file ->
            val relative = file.relativeTo(input).invariantSeparatorsPath
            val target = output.resolve(legacyPath(relative))
            target.parentFile.mkdirs()

            if (relative.startsWith("data/") && file.extension == "json") {
                val json = JsonParser.parseString(file.readText())
                val converted = when {
                    relative.contains("/recipe/") -> convertRecipe(json.asJsonObject)
                    relative.contains("/advancement/") -> convertAdvancement(json.asJsonObject)
                    else -> json
                }
                target.writeText(gson.toJson(converted))
            } else {
                file.copyTo(target, overwrite = true)
            }
        }
    }

    private fun legacyPath(path: String): String {
        if (!path.startsWith("data/")) return path
        val namespaceEnd = path.indexOf('/', "data/".length) + 1
        val inNamespace = path.substring(namespaceEnd)
        val rename = folderRenames.firstOrNull { inNamespace.startsWith(it.first) } ?: return path
        return path.substring(0, namespaceEnd) + rename.second + inNamespace.removePrefix(rename.first)
    }

    private fun convertRecipe(recipe: JsonObject): JsonObject {
        val result = recipe.get("result")
        if (result is JsonObject && result.has("id")) {
            val id = result.remove("id")
            if (recipe.get("type")?.asString == "minecraft:stonecutting") {
                recipe.add("result", id)
                recipe.add("count", result.get("count") ?: JsonPrimitive(1))
            } else {
                result.add("item", id)
            }
        }
        return recipe
    }

    private fun convertAdvancement(advancement: JsonObject): JsonObject {
        advancement.getAsJsonObject("criteria")?.entrySet()?.forEach { (_, criterion) ->
            criterion.asJsonObject.getAsJsonObject("conditions")
                ?.getAsJsonArray("items")
                ?.forEach { convertItemPredicate(it) }
        }
        return advancement
    }

    private fun convertItemPredicate(predicate: JsonElement) {
        if (predicate !is JsonObject) return
        val items = predicate.get("items") as? JsonPrimitive ?: return
        predicate.remove("items")
        if (items.asString.startsWith("#")) {
            predicate.addProperty("tag", items.asString.substring(1))
        } else {
            predicate.add("items", JsonArray().apply { add(items) })
        }
    }
}

val convertLegacyData = tasks.register<ConvertLegacyData>("convertLegacyData") {
    group = "generation"
    description = "Converts the shared generated data to the pre-1.20.5 data pack layout."
    generatedDir.set(rootProject.layout.projectDirectory.dir("src/main/generated"))
    outputDir.set(layout.buildDirectory.dir("generated/legacyData"))
}

sourceSets.named("main") {
    resources.srcDir(convertLegacyData)
}
