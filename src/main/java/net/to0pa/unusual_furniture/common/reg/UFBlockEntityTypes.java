package net.to0pa.unusual_furniture.common.reg;

//? if >=26.1 && fabric {
/*import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
*///?} else if >=26.1 {
/*import java.util.Set;
*///?}
import java.util.function.BiFunction;

import net.to0pa.unusual_furniture.common.block.entity.DrawerBlockEntity;
import net.to0pa.unusual_furniture.common.block.entity.WallClockBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class UFBlockEntityTypes {

	private UFBlockEntityTypes() {}

	public static final BlockEntityType<DrawerBlockEntity> DRAWER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			"drawer",
			create(DrawerBlockEntity::new, UFObjects.DRAWER_BLOCKS.keys(Block[]::new)));

	public static final BlockEntityType<WallClockBlockEntity> WALL_CLOCK_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			"wall_clock", create(WallClockBlockEntity::new, UFObjects.CLOCK_BLOCKS.keys(Block[]::new)));

	private static <T extends BlockEntity> BlockEntityType<T> create(BiFunction<BlockPos, BlockState, T> factory, Block[] blocks) {
		//? if >=26.1 && fabric {
		/*return FabricBlockEntityTypeBuilder.<T>create(factory::apply, blocks).build();
		*///?} else if >=26.1 {
		/*return new BlockEntityType<>(factory::apply, Set.of(blocks));
		*///?} else {
		return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
		//?}
	}

	public static void init() {
	}
}
