package net.to0pa.unusual_furniture.fabric.datagen;

//? fabric {
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

//? if <26.1 {
import net.minecraft.data.models.blockstates.Condition;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
//?} else {
/*import com.mojang.math.Quadrant;

import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
*///?}

/**
 * The block state generators of every version behind the same methods. Models and rotations are separate types since
 * 26.1: {@link #models} pick a model, {@link #rotations} only turn the picked one.
 */
final class BlockStates {

	private BlockStates() {
	}

	//? if <26.1 {
	static ResourceLocation texture(ResourceLocation id) {
		return id;
	}

	static Variant model(ResourceLocation id) {
		return Variant.variant().with(VariantProperties.MODEL, id);
	}

	/** Also writes the rotation when it is 0. */
	static Variant turnedY(Variant model, int degrees) {
		return model.with(VariantProperties.Y_ROT, rotation(degrees));
	}

	static Variant noTurn() {
		return Variant.variant();
	}

	static Variant turnX(int degrees) {
		return Variant.variant().with(VariantProperties.X_ROT, rotation(degrees));
	}

	static Variant turnY(int degrees) {
		return turnedY(Variant.variant(), degrees);
	}

	static Variant turnXY(int xDegrees, int yDegrees) {
		return turnedY(turnX(xDegrees), yDegrees);
	}

	private static VariantProperties.Rotation rotation(int degrees) {
		return switch (degrees % 360) {
			case 90 -> VariantProperties.Rotation.R90;
			case 180 -> VariantProperties.Rotation.R180;
			case 270 -> VariantProperties.Rotation.R270;
			default -> VariantProperties.Rotation.R0;
		};
	}

	static <T extends Comparable<T>> PropertyDispatch.C1<T> models(Property<T> property) {
		return PropertyDispatch.property(property);
	}

	static <T extends Comparable<T>, U extends Comparable<U>> PropertyDispatch.C2<T, U> models(Property<T> first, Property<U> second) {
		return PropertyDispatch.properties(first, second);
	}

	static <T extends Comparable<T>, U extends Comparable<U>, V extends Comparable<V>> PropertyDispatch.C3<T, U, V> models(Property<T> first, Property<U> second, Property<V> third) {
		return PropertyDispatch.properties(first, second, third);
	}

	static PropertyDispatch models(BooleanProperty property, ResourceLocation onTrue, ResourceLocation onFalse) {
		return BlockModelGenerators.createBooleanModelDispatch(property, onTrue, onFalse);
	}

	static <T extends Comparable<T>> PropertyDispatch.C1<T> rotations(Property<T> property) {
		return PropertyDispatch.property(property);
	}

	static PropertyDispatch horizontalFacing() {
		return BlockModelGenerators.createHorizontalFacingDispatch();
	}

	static PropertyDispatch facing() {
		return BlockModelGenerators.createFacingDispatch();
	}

	static Condition.TerminalCondition condition() {
		return Condition.condition();
	}

	static void accept(BlockModelGenerators generators, Block block, ResourceLocation model) {
		generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, model(model)));
	}

	static void accept(BlockModelGenerators generators, Block block, ResourceLocation model, PropertyDispatch rotations) {
		generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, model(model)).with(rotations));
	}

	static void accept(BlockModelGenerators generators, Block block, PropertyDispatch models) {
		generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(models));
	}

	static void accept(BlockModelGenerators generators, Block block, PropertyDispatch models, PropertyDispatch rotations) {
		generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(models).with(rotations));
	}
	//?} else {
	/*static Material texture(ResourceLocation id) {
		return new Material(id);
	}

	static MultiVariant model(ResourceLocation id) {
		return BlockModelGenerators.plainVariant(id);
	}

	static MultiVariant turnedY(MultiVariant model, int degrees) {
		return model.with(turnY(degrees));
	}

	static VariantMutator noTurn() {
		return BlockModelGenerators.NOP;
	}

	static VariantMutator turnX(int degrees) {
		return VariantMutator.X_ROT.withValue(rotation(degrees));
	}

	static VariantMutator turnY(int degrees) {
		return VariantMutator.Y_ROT.withValue(rotation(degrees));
	}

	static VariantMutator turnXY(int xDegrees, int yDegrees) {
		return turnX(xDegrees).then(turnY(yDegrees));
	}

	private static Quadrant rotation(int degrees) {
		return switch (degrees % 360) {
			case 90 -> Quadrant.R90;
			case 180 -> Quadrant.R180;
			case 270 -> Quadrant.R270;
			default -> Quadrant.R0;
		};
	}

	static <T extends Comparable<T>> PropertyDispatch.C1<MultiVariant, T> models(Property<T> property) {
		return PropertyDispatch.initial(property);
	}

	static <T extends Comparable<T>, U extends Comparable<U>> PropertyDispatch.C2<MultiVariant, T, U> models(Property<T> first, Property<U> second) {
		return PropertyDispatch.initial(first, second);
	}

	static <T extends Comparable<T>, U extends Comparable<U>, V extends Comparable<V>> PropertyDispatch.C3<MultiVariant, T, U, V> models(Property<T> first, Property<U> second, Property<V> third) {
		return PropertyDispatch.initial(first, second, third);
	}

	static PropertyDispatch<MultiVariant> models(BooleanProperty property, ResourceLocation onTrue, ResourceLocation onFalse) {
		return BlockModelGenerators.createBooleanModelDispatch(property, model(onTrue), model(onFalse));
	}

	static <T extends Comparable<T>> PropertyDispatch.C1<VariantMutator, T> rotations(Property<T> property) {
		return PropertyDispatch.modify(property);
	}

	static PropertyDispatch<VariantMutator> horizontalFacing() {
		return rotations(BlockStateProperties.HORIZONTAL_FACING)
				.select(Direction.NORTH, noTurn())
				.select(Direction.EAST, turnY(90))
				.select(Direction.SOUTH, turnY(180))
				.select(Direction.WEST, turnY(270));
	}

	static PropertyDispatch<VariantMutator> facing() {
		return rotations(BlockStateProperties.FACING)
				.select(Direction.DOWN, turnX(90))
				.select(Direction.UP, turnX(270))
				.select(Direction.NORTH, noTurn())
				.select(Direction.EAST, turnY(90))
				.select(Direction.SOUTH, turnY(180))
				.select(Direction.WEST, turnY(270));
	}

	static ConditionBuilder condition() {
		return BlockModelGenerators.condition();
	}

	static void accept(BlockModelGenerators generators, Block block, ResourceLocation model) {
		generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, model(model)));
	}

	static void accept(BlockModelGenerators generators, Block block, ResourceLocation model, PropertyDispatch<VariantMutator> rotations) {
		generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, model(model)).with(rotations));
	}

	static void accept(BlockModelGenerators generators, Block block, PropertyDispatch<MultiVariant> models) {
		generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(models));
	}

	static void accept(BlockModelGenerators generators, Block block, PropertyDispatch<MultiVariant> models, PropertyDispatch<VariantMutator> rotations) {
		generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(models).with(rotations));
	}
	*///?}
}
//?}
