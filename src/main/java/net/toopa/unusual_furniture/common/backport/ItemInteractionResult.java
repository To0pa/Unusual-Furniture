package net.toopa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import net.minecraft.world.InteractionResult;

// Backport of the 1.20.5 result of using an item on a block. See LegacyBlockUse for how blocks dispatch to it.
public enum ItemInteractionResult {
	SUCCESS,
	CONSUME,
	CONSUME_PARTIAL,
	PASS_TO_DEFAULT_BLOCK_INTERACTION,
	SKIP_DEFAULT_BLOCK_INTERACTION,
	FAIL;

	public boolean consumesAction() {
		return result().consumesAction();
	}

	public static ItemInteractionResult sidedSuccess(boolean isClientSide) {
		return isClientSide ? SUCCESS : CONSUME;
	}

	public InteractionResult result() {
		return switch (this) {
			case SUCCESS -> InteractionResult.SUCCESS;
			case CONSUME -> InteractionResult.CONSUME;
			case CONSUME_PARTIAL -> InteractionResult.CONSUME_PARTIAL;
			case PASS_TO_DEFAULT_BLOCK_INTERACTION, SKIP_DEFAULT_BLOCK_INTERACTION -> InteractionResult.PASS;
			case FAIL -> InteractionResult.FAIL;
		};
	}
}
*///?}
