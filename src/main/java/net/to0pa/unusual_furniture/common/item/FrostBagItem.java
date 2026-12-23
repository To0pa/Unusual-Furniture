package net.to0pa.unusual_furniture.common.item;

import java.util.List;

import net.to0pa.unusual_furniture.common.frost.Frost;
//? if <1.20.5 {
/*import org.jspecify.annotations.Nullable;
*///?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Right-click a block to cover it in frost. Uses one bag per block. */
public class FrostBagItem extends Item {

	public static final String DESCRIPTION_KEY = "item.unusual_furniture.bag_of_frost.description_0";

	public FrostBagItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Player player = context.getPlayer();
		if (player != null && (!player.mayBuild() || !level.mayInteract(player, pos))) {
			return InteractionResult.FAIL;
		}
		BlockState state = level.getBlockState(pos);
		if (!Frost.canFrost(state) || Frost.isFrosted(level, pos)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel && Frost.place(serverLevel, pos)) {
			VoxelShape shape = state.getShape(level, pos);
			double top = shape.isEmpty() ? 1.0 : shape.max(Direction.Axis.Y);
			serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
					pos.getX() + 0.5, pos.getY() + top + 0.05, pos.getZ() + 0.5,
					12, 0.3, 0.05, 0.3, 0.01);
			level.playSound(null, pos, SoundEvents.POWDER_SNOW_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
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
