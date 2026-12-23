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

	// ResourceLocation was renamed in 1.21.11
	val locationName = if (eval(current.version, ">1.21.10")) "Identifier" else "ResourceLocation"

	replacements {
		// 1.20.1 names of APIs that only moved or were renamed.
		string {
			direction = eval(current.version, ">=1.20.5")
			replace("new ResourceLocation(", "$locationName.fromNamespaceAndPath(")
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

		// 26.1 names of APIs that only moved or were renamed. Every replacement also runs backwards on older
		// versions, so the 26.1 side must never appear in code those versions share.
		string {
			direction = eval(current.version, ">=26.1")
			replace(".noCollission()", ".noCollision()")
			replace(".dimension().location()", ".dimension().identifier()")
			replace("TAB_KEY.location()", "TAB_KEY.identifier()")
			replace("level.getMaxBuildHeight() - 1", "level.getMaxY()")
			replace("net.minecraft.world.entity.vehicle.Boat;", "net.minecraft.world.entity.vehicle.boat.Boat;")
			replace("PayloadTypeRegistry.playC2S()", "PayloadTypeRegistry.serverboundPlay()")
			replace("PayloadTypeRegistry.playS2C()", "PayloadTypeRegistry.clientboundPlay()")
			replace("net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup", "net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab")
			replace("FabricItemGroup.builder()", "FabricCreativeModeTab.builder()")
			replace("net.minecraft.world.level.GameRules;", "net.minecraft.world.level.gamerules.GameRules;")
			replace("getBoolean(GameRules.RULE_DOENTITYDROPS)", "get(GameRules.ENTITY_DROPS)")
			replace("level.isNight()", "level.isDarkOutside()")
			replace("OxidizableBlocksRegistry.registerOxidizableBlockPair(", "OxidizableBlocksRegistry.registerNextStage(")
			replace("OxidizableBlocksRegistry.registerWaxableBlockPair(", "OxidizableBlocksRegistry.registerWaxable(")
			// Entities
			replace("InteractionResult interact(Player player, InteractionHand hand)", "InteractionResult interact(Player player, InteractionHand hand, Vec3 location)")
			replace("boolean canBeCollidedWith()", "boolean canBeCollidedWith(Entity other)")
			replace("spawnAtLocation(drop", "spawnAtLocation(serverLevel, drop")
			// Item tooltips
			replace(
				"appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)",
				"appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag)",
			)
			replace("super.appendHoverText(stack, context, tooltip, flag)", "super.appendHoverText(stack, context, display, tooltip, flag)")
			replace("tooltip.add(Component.", "tooltip.accept(Component.")
			// ItemInteractionResult was merged into InteractionResult
			// Before 1.20.5 the import belongs to the backport replacement above
			if (eval(current.version, ">=1.20.5")) {
				replace("import net.minecraft.world.ItemInteractionResult;", "import net.minecraft.world.InteractionResult.TryEmptyHandInteraction;")
			}
			replace("public ItemInteractionResult useItemOn(", "public InteractionResult useItemOn(")
			replace("ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION", "InteractionResult.TRY_WITH_EMPTY_HAND")
			replace("ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION", "InteractionResult.PASS /* skip the block */")
		}

		// Client classes that moved or were renamed
		string {
			direction = eval(current.version, ">=26.1")
			replace("net.minecraft.client.renderer.RenderType;", "net.minecraft.client.renderer.rendertype.RenderType;")
			replace("net.minecraft.client.renderer.block.model.BakedQuad;", "net.minecraft.client.resources.model.geometry.BakedQuad;")
			replace("LevelRenderer.getLightColor(", "LevelRenderer.getLightCoords(")
			replace("net.minecraft.client.renderer.LightTexture;", "net.minecraft.util.LightCoordsUtil;")
			replace("LightTexture.pack(", "LightCoordsUtil.pack(")
			replace("LightTexture.block(", "LightCoordsUtil.block(")
			replace("LightTexture.sky(", "LightCoordsUtil.sky(")
			replace(".getPixelRGBA(", ".getPixel(")
			replace(".setPixelRGBA(", ".setPixel(")
			replace("graphics.drawCenteredString(", "graphics.centeredText(")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bGuiGraphics\b""", "GuiGraphicsExtractor", """\bGuiGraphicsExtractor\b""", "GuiGraphics")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bBlockColor\b""", "BlockTintSource", """\bBlockTintSource\b""", "BlockColor")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bParticleFactoryRegistry\b""", "ParticleProviderRegistry", """\bParticleProviderRegistry\b""", "ParticleFactoryRegistry")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bEntityModelLayerRegistry\b""", "ModelLayerRegistry", """\bModelLayerRegistry\b""", "EntityModelLayerRegistry")
		}
		// The imports are conditional, as the packages differ too
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""(?<![.\w])BakedModel\b""", "BlockStateModel", """(?<![.\w])BlockStateModel\b""", "BakedModel")
		}
		// Data generation
		string {
			direction = eval(current.version, ">=26.1")
			replace("net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;", "net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;")
			replace("net.minecraft.data.models.", "net.minecraft.client.data.models.")
			replace("net.minecraft.advancements.critereon.", "net.minecraft.advancements.criterion.")
			replace("blockModelGenerators.delegateItemModel(", "blockModelGenerators.registerSimpleItemModel(")
			replace("itemModelGenerators.output", "itemModelGenerators.modelOutput")
			replace("getOrCreateTagBuilder(", "valueLookupBuilder(")
			replace("ShapedRecipeBuilder.shaped(RecipeCategory", "ShapedRecipeBuilder.shaped(items, RecipeCategory")
			replace("ShapelessRecipeBuilder.shapeless(RecipeCategory", "ShapelessRecipeBuilder.shapeless(items, RecipeCategory")
			replace("AxeItemAccessor.getStrippedBlocks()", "AxeItemAccessor.getStrippables()")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bFabricDataOutput\b""", "FabricPackOutput", """\bFabricPackOutput\b""", "FabricDataOutput")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bFabricBlockLootTableProvider\b""", "FabricBlockLootSubProvider", """\bFabricBlockLootSubProvider\b""", "FabricBlockLootTableProvider")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bFabricTagProvider\b""", "FabricTagsProvider", """\bFabricTagsProvider\b""", "FabricTagProvider")
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\.(Block|Item|EntityType)TagProvider\b""", ".\$1TagsProvider", """\.(Block|Item|EntityType)TagsProvider\b""", ".\$1TagProvider")
		}
		// Registry.get returns an Optional holder now
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""\bBuiltInRegistries\.(BLOCK|ITEM)\.get\(""", "BuiltInRegistries.\$1.getValue(",
				"""\bBuiltInRegistries\.(BLOCK|ITEM)\.getValue\(""", "BuiltInRegistries.\$1.get(",
			)
		}

		// BushBlock became one of the kinds of VegetationBlock
		regex {
			direction = eval(current.version, ">=26.1")
			replace("""\bBushBlock\b""", "VegetationBlock", """\bVegetationBlock\b""", "BushBlock")
		}

		// SUCCESS now only swings on the client, which is what sidedSuccess did
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""InteractionResult\.sidedSuccess\((level(?:\(\))?)\.isClientSide\(\)\)""", "InteractionResult.SUCCESS /* sided: \$1 */",
				"""InteractionResult\.SUCCESS /\* sided: (level(?:\(\))?) \*/""", "InteractionResult.sidedSuccess(\$1.isClientSide())",
			)
		}

		// Block methods whose parameters changed. Types are fully qualified so files need no extra imports.
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""updateShape\(BlockState (\w+), Direction (\w+), BlockState (\w+), LevelAccessor (\w+), BlockPos (\w+), BlockPos (\w+)\)""",
				"updateShape(BlockState \$1, net.minecraft.world.level.LevelReader \$4, net.minecraft.world.level.ScheduledTickAccess tickAccess, BlockPos \$5, Direction \$2, BlockPos \$6, BlockState \$3, net.minecraft.util.RandomSource random)",
				"""updateShape\(BlockState (\w+), net\.minecraft\.world\.level\.LevelReader (\w+), net\.minecraft\.world\.level\.ScheduledTickAccess tickAccess, BlockPos (\w+), Direction (\w+), BlockPos (\w+), BlockState (\w+), net\.minecraft\.util\.RandomSource random\)""",
				"updateShape(BlockState \$1, Direction \$4, BlockState \$6, LevelAccessor \$2, BlockPos \$3, BlockPos \$5)",
			)
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""super\.updateShape\((\w+), (\w+), (\w+), (\w+), (\w+), (\w+)\)""", "super.updateShape(\$1, \$4, tickAccess, \$5, \$2, \$6, \$3, random)",
				"""super\.updateShape\((\w+), (\w+), tickAccess, (\w+), (\w+), (\w+), (\w+), random\)""", "super.updateShape(\$1, \$4, \$6, \$2, \$3, \$5)",
			)
		}
		// This exact shape is only for updateShape, elsewhere the level schedules its own ticks
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""\b(\w+)\.scheduleTick\((\w+), Fluids\.WATER, Fluids\.WATER\.getTickDelay\(\1\)\)""", "tickAccess.scheduleTick(\$2, Fluids.WATER, Fluids.WATER.getTickDelay(\$1))",
				"""\btickAccess\.scheduleTick\((\w+), Fluids\.WATER, Fluids\.WATER\.getTickDelay\((\w+)\)\)""", "\$2.scheduleTick(\$1, Fluids.WATER, Fluids.WATER.getTickDelay(\$2))",
			)
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""neighborChanged\(BlockState (\w+), Level (\w+), BlockPos (\w+), Block (\w+), BlockPos (\w+), boolean""",
				"neighborChanged(BlockState \$1, Level \$2, BlockPos \$3, Block \$4, net.minecraft.world.level.redstone.Orientation \$5, boolean",
				"""neighborChanged\(BlockState (\w+), Level (\w+), BlockPos (\w+), Block (\w+), net\.minecraft\.world\.level\.redstone\.Orientation (\w+), boolean""",
				"neighborChanged(BlockState \$1, Level \$2, BlockPos \$3, Block \$4, BlockPos \$5, boolean",
			)
		}
		regex {
			direction = eval(current.version, ">=26.1")
			replace(
				"""getCloneItemStack\(LevelReader level, BlockPos pos, BlockState state\)""", "getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData)",
				"""getCloneItemStack\(LevelReader level, BlockPos pos, BlockState state, boolean includeData\)""", "getCloneItemStack(LevelReader level, BlockPos pos, BlockState state)",
			)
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
