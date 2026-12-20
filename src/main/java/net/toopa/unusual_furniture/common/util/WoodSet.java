package net.toopa.unusual_furniture.common.util;

import java.util.Objects;
import java.util.stream.Stream;

import net.toopa.unusual_furniture.common.block.BarrierBlock;
import net.toopa.unusual_furniture.common.block.BlackboardMenuBlock;
import net.toopa.unusual_furniture.common.block.TrashBlock;
import net.toopa.unusual_furniture.common.block.WallClockBlock;
import net.toopa.unusual_furniture.common.block.BeamBlock;
import net.toopa.unusual_furniture.common.block.BenchBlock;
import net.toopa.unusual_furniture.common.block.CarvedPlanksBlock;
import net.toopa.unusual_furniture.common.block.CeilingLampBlock;
import net.toopa.unusual_furniture.common.block.ChairBlock;
import net.toopa.unusual_furniture.common.block.ConnectedTableBlock;
import net.toopa.unusual_furniture.common.block.DrawerBlock;
import net.toopa.unusual_furniture.common.block.OpenRiserStairBlock;
import net.toopa.unusual_furniture.common.block.RailingBlock;
import net.toopa.unusual_furniture.common.block.ShelfBlock;
import net.toopa.unusual_furniture.common.block.StoolBlock;
import net.toopa.unusual_furniture.common.block.TableBlock;

import net.minecraft.world.level.block.Block;

public record WoodSet(
		Block plank,
		Block log,
		Block wood,
		TableBlock legacy_table,
		ConnectedTableBlock table,
		ChairBlock chair,
		StoolBlock stool,
		CeilingLampBlock ceiling_lamp,
		DrawerBlock drawer,
		BenchBlock bench,
		ShelfBlock shelf,
		CarvedPlanksBlock carved_planks,
		OpenRiserStairBlock open_riser_stairs,
		RailingBlock railing,
		BeamBlock beam,
		BarrierBlock barrier,
		TrashBlock trash,
		WallClockBlock clock,
		BlackboardMenuBlock blackboard_menu
) {
	public Stream<? extends Block> stream() {
		return Stream.of(
				plank,
				log,
				wood,
				legacy_table,
				table,
				chair,
				stool,
				ceiling_lamp,
				drawer,
				bench,
				shelf,
				carved_planks,
				open_riser_stairs,
				railing,
				beam,
				barrier,
				trash,
				clock,
				blackboard_menu
		).filter(Objects::nonNull);
	}
}
