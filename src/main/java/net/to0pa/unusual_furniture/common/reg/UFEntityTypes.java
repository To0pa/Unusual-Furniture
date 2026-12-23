package net.to0pa.unusual_furniture.common.reg;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.entity.PlushEntity;
import net.to0pa.unusual_furniture.common.entity.SeatEntity;
import net.to0pa.unusual_furniture.common.entity.TableItemEntity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class UFEntityTypes {

	private UFEntityTypes() {}

	public static final EntityType<SeatEntity> SEAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, UnusualFurniture.id("seat"),
			EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
					.sized(1, 1)
					//? if >=1.20.5 {
					.eyeHeight(0.5f)
					//?}
					.clientTrackingRange(10)
					// Since 26.1 nothing can ride an entity type that isn't saved: SeatEntity itself refuses to be saved there
					//? if <26.1 {
					.noSave()
					//?}
					.fireImmune()
					.noSummon()
					.build(buildKey("seat")));

	public static final EntityType<PlushEntity> PLUSH = Registry.register(BuiltInRegistries.ENTITY_TYPE, UnusualFurniture.id("plush"),
			EntityType.Builder.<PlushEntity>of(PlushEntity::new, MobCategory.MISC)
					.sized(0.75f, 0.75f)
					.clientTrackingRange(10)
					.updateInterval(Integer.MAX_VALUE)
					.fireImmune()
					.build(buildKey("plush")));

	public static final EntityType<TableItemEntity> TABLE_ITEM = Registry.register(BuiltInRegistries.ENTITY_TYPE, UnusualFurniture.id("table_item"),
			EntityType.Builder.<TableItemEntity>of(TableItemEntity::new, MobCategory.MISC)
					// 6 pixels wide: a bit smaller than the drawn item (8)
					.sized(0.375f, 0.0625f)
					.clientTrackingRange(10)
					.updateInterval(Integer.MAX_VALUE)
					.fireImmune()
					.noSummon()
					.build(buildKey("table_item")));

	//? if >=1.21.2 {
	/*private static ResourceKey<EntityType<?>> buildKey(String name) {
		return ResourceKey.create(Registries.ENTITY_TYPE, UnusualFurniture.id(name));
	}
	*///?} else {
	private static String buildKey(String name) {
		return name;
	}
	//?}

	public static void init() {
	}
}
