package net.to0pa.unusual_furniture.common.util;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import net.to0pa.unusual_furniture.common.block.CurtainBlock;
import net.to0pa.unusual_furniture.common.block.SofaBlock;
import net.to0pa.unusual_furniture.common.block.TableLampBlock;

import net.minecraft.world.level.block.Block;

/**
 * @param sofas one sofa per wood, keyed by wood name (in {@code UFObjects.WOODS} order)
 */
public record DyeSet(
		Block base,
		Map<String, SofaBlock> sofas,
		CurtainBlock curtain,
		TableLampBlock floorLamp
) {
	public Stream<? extends Block> stream() {
		return Stream.of(
				Stream.of(base),
				sofas.values().stream(),
				Stream.of(curtain, floorLamp)
		).flatMap(Function.identity());
	}
}
