package net.to0pa.unusual_furniture.common.item;

import java.util.List;
import java.util.OptionalDouble;

import net.to0pa.unusual_furniture.common.entity.PlushEntity;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
//? if <1.20.5 {
/*import org.jspecify.annotations.Nullable;
*///?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Places a {@link PlushEntity} on top of the clicked block, at whatever height its top is. */
public class PlushItem extends Item {

	public static final String DESCRIPTION_KEY = "item.unusual_furniture.plush.description_0";

	public PlushItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Direction face = context.getClickedFace();
		if (face == Direction.DOWN) {
			return InteractionResult.FAIL;
		}

		Level level = context.getLevel();
		// On top of the clicked block, or in front of the clicked side
		BlockPos column = face == Direction.UP ? context.getClickedPos() : context.getClickedPos().relative(face);
		Player player = context.getPlayer();
		if (player != null && (!player.mayBuild() || !level.mayInteract(player, column))) {
			return InteractionResult.FAIL;
		}
		OptionalDouble found = PlushEntity.findSurface(level, column);
		if (found.isEmpty()) {
			return InteractionResult.FAIL;
		}
		double surface = found.getAsDouble();

		double x = column.getX() + 0.5;
		double z = column.getZ() + 0.5;
		if (!PlushEntity.canStandAt(level, UFEntityTypes.PLUSH, x, surface, z)) {
			return InteractionResult.FAIL;
		}

		ItemStack stack = context.getItemInHand();
		if (!level.isClientSide()) {
			float yaw = player != null ? player.getYRot() : context.getRotation();
			PlushEntity plush = new PlushEntity(level, x, surface, z, stack, PlushEntity.rotationFromYaw(yaw));
			if (!level.addFreshEntity(plush)) {
				return InteractionResult.FAIL;
			}
			level.playSound(null, x, surface, z, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
			level.gameEvent(player, GameEvent.ENTITY_PLACE, plush.position());
		}
		if (player == null || !player.getAbilities().instabuild) {
			stack.shrink(1);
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
