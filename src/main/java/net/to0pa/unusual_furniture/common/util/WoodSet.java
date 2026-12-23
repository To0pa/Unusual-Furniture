package net.to0pa.unusual_furniture.common.util;

import java.util.Objects;
import java.util.stream.Stream;

import net.to0pa.unusual_furniture.common.block.BarrierBlock;
import net.to0pa.unusual_furniture.common.block.BlackboardMenuBlock;
import net.to0pa.unusual_furniture.common.block.TrashBlock;
import net.to0pa.unusual_furniture.common.block.WallClockBlock;
import net.to0pa.unusual_furniture.common.block.BeamBlock;
import net.to0pa.unusual_furniture.common.block.BenchBlock;
import net.to0pa.unusual_furniture.common.block.CarvedPlanksBlock;
import net.to0pa.unusual_furniture.common.block.CeilingLampBlock;
import net.to0pa.unusual_furniture.common.block.ChairBlock;
import net.to0pa.unusual_furniture.common.block.ConnectedTableBlock;
import net.to0pa.unusual_furniture.common.block.DrawerBlock;
import net.to0pa.unusual_furniture.common.block.LedgeBlock;
import net.to0pa.unusual_furniture.common.block.OpenRiserStairBlock;
import net.to0pa.unusual_furniture.common.block.RailingBlock;
import net.to0pa.unusual_furniture.common.block.StoolBlock;
import net.to0pa.unusual_furniture.common.block.TableBlock;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.level.block.Block;

public record WoodSet(
		Block plank,
		Block log,
		Block wood,
		@Nullable TableBlock legacy_table,
		ConnectedTableBlock table,
		ChairBlock chair,
		StoolBlock stool,
		CeilingLampBlock ceiling_lamp,
		DrawerBlock drawer,
		BenchBlock bench,
		LedgeBlock ledge,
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
				ledge,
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
