package net.toopa.unusual_furniture.common.item;

import java.util.List;

import net.toopa.unusual_furniture.common.tablecloth.Tablecloth;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Right-click a block to lay the cloth on its top. */
public class TableclothItem extends Item {

	public static final String DESCRIPTION_KEY = "item.unusual_furniture.tablecloth.description_0";

	private final DyeColor color;

	public TableclothItem(DyeColor color, Properties properties) {
		super(properties);
		this.color = color;
	}

	public DyeColor getColor() {
		return color;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!Tablecloth.canCover(level.getBlockState(pos)) || Tablecloth.isCovered(level, pos)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel && Tablecloth.place(serverLevel, pos, color)) {
			Player player = context.getPlayer();
			level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			if (player == null || !player.getAbilities().instabuild) {
				context.getItemInHand().shrink(1);
			}
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		tooltip.add(Component.translatable(DESCRIPTION_KEY));
	}
}
