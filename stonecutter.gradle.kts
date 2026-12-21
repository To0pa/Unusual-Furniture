plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
    id("net.neoforged.moddev") version "2.0.148" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.148" apply false
    id("dev.kikugie.postprocess.jsonlang") version "2.1-beta.4" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
}

val dotenv = java.util.Properties().apply {
    val dotenvFile = file(".env")
    if (dotenvFile.isFile) {
        dotenvFile.reader(Charsets.UTF_8).use { load(it) }
    }
}
rootProject.extra["dotenv"] = dotenv.stringPropertyNames().associateWith { dotenv.getProperty(it) }

stonecutter active "1.21.1-fabric"

stonecutter parameters {
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")

    val minecraft = node.metadata.version
    val backport = "net.toopa.unusual_furniture.common.backport"

    // 1.20.1 names of APIs that only moved or were renamed.
    replacements.string {
        direction = eval(minecraft, ">=1.20.5")
        replace("new ResourceLocation(", "ResourceLocation.fromNamespaceAndPath(")
        replace("BlockBehaviour.Properties.copy(", "BlockBehaviour.Properties.ofFullCopy(")
    }

    // APIs that do not exist before 1.20.5 are backported in common.backport. On versions that ship
    // them, the backport names are rewritten to the vanilla ones. The direction must match the
    // `//? if <1.20.5` mask on the files in common/backport.
    replacements.string {
        direction = eval(minecraft, ">=1.20.5")
        replace("$backport.CustomPacketPayload", "net.minecraft.network.protocol.common.custom.CustomPacketPayload")
        replace("$backport.RegistryFriendlyByteBuf", "net.minecraft.network.RegistryFriendlyByteBuf")
        replace("$backport.ByteBufCodecs", "net.minecraft.network.codec.ByteBufCodecs")
        replace("$backport.StreamCodec", "net.minecraft.network.codec.StreamCodec")
        replace("$backport.ItemInteractionResult", "net.minecraft.world.ItemInteractionResult")
    }
}

stonecutter tasks {
    order("publishModrinth")
    order("publishCurseforge")
}

for (version in stonecutter.versions.map { it.version }.distinct()) tasks.register("publish$version") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishMods") { metadata.version == version })
}
