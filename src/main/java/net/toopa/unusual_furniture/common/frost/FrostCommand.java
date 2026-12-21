package net.toopa.unusual_furniture.common.frost;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * {@code /unusual_furniture frost add|remove <from> [<to>]}: frosts or scrapes one block, like {@code /setblock}, or
 * every block between two corners, like {@code /fill}. Needs the same permission level and has the same size limit.
 * {@code add} only frosts the blocks with no full block on top of them, see {@link Frost#placeAll}.
 */
public final class FrostCommand {

	private static final int MAX_BLOCKS = 32768;
	private static final Dynamic2CommandExceptionType TOO_BIG = new Dynamic2CommandExceptionType(
			(max, count) -> Component.translatable("commands.fill.toobig", max, count));
	private static final SimpleCommandExceptionType ADD_FAILED = new SimpleCommandExceptionType(
			Component.translatable("commands.unusual_furniture.frost.add.failed"));
	private static final SimpleCommandExceptionType REMOVE_FAILED = new SimpleCommandExceptionType(
			Component.translatable("commands.unusual_furniture.frost.remove.failed"));

	private FrostCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("unusual_furniture")
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("frost")
						.then(Commands.literal("add")
								.then(Commands.argument("from", BlockPosArgument.blockPos())
										.executes(context -> run(context, true, false))
										.then(Commands.argument("to", BlockPosArgument.blockPos())
												.executes(context -> run(context, true, true)))))
						.then(Commands.literal("remove")
								.then(Commands.argument("from", BlockPosArgument.blockPos())
										.executes(context -> run(context, false, false))
										.then(Commands.argument("to", BlockPosArgument.blockPos())
												.executes(context -> run(context, false, true)))))));
	}

	private static int run(CommandContext<CommandSourceStack> context, boolean add, boolean area) throws CommandSyntaxException {
		BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
		BlockPos to = area ? BlockPosArgument.getLoadedBlockPos(context, "to") : from;
		BoundingBox box = BoundingBox.fromCorners(from, to);
		long size = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
		if (size > MAX_BLOCKS) {
			throw TOO_BIG.create(MAX_BLOCKS, size);
		}

		ServerLevel level = context.getSource().getLevel();
		Iterable<BlockPos> positions = BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
		int count = add ? Frost.placeAll(level, positions) : Frost.removeAll(level, positions);
		if (count == 0) {
			throw (add ? ADD_FAILED : REMOVE_FAILED).create();
		}
		String key = "commands.unusual_furniture.frost." + (add ? "add" : "remove") + ".success";
		context.getSource().sendSuccess(() -> Component.translatable(key, count), true);
		return count;
	}
}
