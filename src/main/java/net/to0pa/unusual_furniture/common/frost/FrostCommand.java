package net.to0pa.unusual_furniture.common.frost;

import java.util.Locale;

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
				//? if >=26.1 {
				/*.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				*///?} else {
				.requires(source -> source.hasPermission(2))
				//?}
				.then(Commands.literal("frost")
						.then(Commands.literal("add")
								.then(Commands.argument("from", BlockPosArgument.blockPos())
										.executes(context -> run(context, Action.ADD, "from"))
										.then(Commands.argument("to", BlockPosArgument.blockPos())
												.executes(context -> run(context, Action.ADD, "to")))))
						.then(Commands.literal("remove")
								.then(Commands.argument("from", BlockPosArgument.blockPos())
										.executes(context -> run(context, Action.REMOVE, "from"))
										.then(Commands.argument("to", BlockPosArgument.blockPos())
												.executes(context -> run(context, Action.REMOVE, "to")))))));
	}

	private static int run(CommandContext<CommandSourceStack> context, Action action, String endArgument) throws CommandSyntaxException {
		BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
		BlockPos to = BlockPosArgument.getLoadedBlockPos(context, endArgument);
		BoundingBox box = BoundingBox.fromCorners(from, to);
		long size = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
		if (size > MAX_BLOCKS) {
			throw TOO_BIG.create(MAX_BLOCKS, size);
		}

		ServerLevel level = context.getSource().getLevel();
		if (!level.hasChunksAt(new BlockPos(box.minX(), box.minY(), box.minZ()), new BlockPos(box.maxX(), box.maxY(), box.maxZ()))) {
			throw BlockPosArgument.ERROR_NOT_LOADED.create();
		}
		Iterable<BlockPos> positions = BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
		int count = switch (action) {
			case ADD -> Frost.placeAll(level, positions);
			case REMOVE -> Frost.removeAll(level, positions);
		};
		if (count == 0) {
			throw (action == Action.ADD ? ADD_FAILED : REMOVE_FAILED).create();
		}
		String key = "commands.unusual_furniture.frost." + action.name().toLowerCase(Locale.ROOT) + ".success";
		context.getSource().sendSuccess(() -> Component.translatable(key, count), true);
		return count;
	}

	private enum Action {
		ADD,
		REMOVE
	}
}
