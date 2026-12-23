package net.to0pa.unusual_furniture.common.item;

import java.util.List;

import net.to0pa.unusual_furniture.common.cloth.Cloth;
//? if <1.20.5 {
/*import org.jspecify.annotations.Nullable;
*///?}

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
public class ClothItem extends Item {

	public static final String DESCRIPTION_KEY = "item.unusual_furniture.cloth.description_0";

	private final DyeColor color;

	public ClothItem(DyeColor color, Properties properties) {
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
		Player player = context.getPlayer();
		if (player != null && (!player.mayBuild() || !level.mayInteract(player, pos))) {
			return InteractionResult.FAIL;
		}
		if (!Cloth.canCover(level.getBlockState(pos)) || Cloth.isCovered(level, pos)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel && Cloth.place(serverLevel, pos, color)) {
			level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			if (player == null || !player.getAbilities().instabuild) {
				context.getItemInHand().shrink(1);
			}
		}
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	//? if >=1.20.5 {
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
	//?} else {
	/*public void appendHoverText(ItemStack stack, @Nullable Level context, List<Component> tooltip, TooltipFlag flag) {
	*///?}
		super.appendHoverText(stack, context, tooltip, flag);
		tooltip.add(Component.translatable(DESCRIPTION_KEY));
	}
}
