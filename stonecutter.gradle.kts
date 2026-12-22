import me.modmuss50.mpp.ReleaseType

plugins {
	id("net.neoforged.moddev") version "2.0.148" apply false
	id("net.neoforged.moddev.legacyforge") version "2.0.148" apply false
	id("me.modmuss50.mod-publish-plugin") version "2.2.1"
	id("co.uzzu.dotenv.gradle") version "4.0.0"
}

// The version the source files in src/ are written for (the Stonecutter comments
// are in this version's state). Change it with the "Set active project to ..." tasks
// in the Gradle tool window (group "stonecutter"), never by hand.
stonecutter active "1.21.1-fabric"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
	val (version, loader) = current.project.split('-', limit = 2)

	// Makes version- and loader-specific properties apply from `stonecutter.properties.toml`
	properties {
		tags(version, loader)
	}

	// Adds constants to Stonecutter comments (i.e. for `//? if fabric {...`)
	constants {
		match(loader, "fabric", "neoforge", "forge")
	}

	val backport = "net.to0pa.unusual_furniture.common.backport"

	replacements {
		// 1.20.1 names of APIs that only moved or were renamed.
		string {
			direction = eval(current.version, ">=1.20.5")
			replace("new ResourceLocation(", "ResourceLocation.fromNamespaceAndPath(")
			replace("BlockBehaviour.Properties.copy(", "BlockBehaviour.Properties.ofFullCopy(")
		}

		// APIs that do not exist before 1.20.5 are backported in common.backport. On versions that ship
		// them, the backport names are rewritten to the vanilla ones. The direction must match the
		// `//? if <1.20.5` mask on the files in common/backport.
		string {
			direction = eval(current.version, ">=1.20.5")
			replace("$backport.CustomPacketPayload", "net.minecraft.network.protocol.common.custom.CustomPacketPayload")
			replace("$backport.RegistryFriendlyByteBuf", "net.minecraft.network.RegistryFriendlyByteBuf")
			replace("$backport.ByteBufCodecs", "net.minecraft.network.codec.ByteBufCodecs")
			replace("$backport.StreamCodec", "net.minecraft.network.codec.StreamCodec")
			replace("$backport.ItemInteractionResult", "net.minecraft.world.ItemInteractionResult")
		}

		string {
			direction = eval(current.version, ">1.21.10")
			replace("ResourceLocation", "Identifier")
		}
	}
}

publishMods {
	val token: String? = env.fetchOrNull("GITHUB_TOKEN")
	dryRun = token == null || sc.properties.getAs<Boolean>("publish.dry_run")

	type = ReleaseType.of(sc.properties["publish.status"])
	version = sc.properties["mod.version"]
	displayName = "${sc.properties["mod.name"]} ${sc.properties["mod.version"]}"
	changelog = providers.fileContents(layout.projectDirectory.file("CHANGELOG-latest.md")).asText

	github {
		accessToken = token
		repository = "To0pa/Unusual-Furniture"
		commitish = "main"
		tagName = "v${sc.properties["mod.version"]}"
		allowEmptyFiles = true
	}
}

stonecutter tasks {
	order("publishModrinth")
	order("publishCurseforge")
}

// ./gradlew buildAll -> builds every version and copies the jars to build/libs/<mod version>/
if (project == rootProject) {
	tasks.register("buildAll") {
		group = "unusual furniture"
		description = "Builds the mod for every Minecraft version and loader."
		subprojects.forEach { dependsOn("${it.path}:buildAndCollect") }
	}
}
