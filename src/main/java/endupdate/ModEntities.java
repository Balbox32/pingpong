package endupdate;

import endupdate.entity.*;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
	public static final EntityType<Skyray> SKYRAY = reg("skyray", EntityType.Builder.of(Skyray::new, MobCategory.CREATURE).sized(2.6F, 0.9F).eyeHeight(0.5F).passengerAttachments(0.95F).clientTrackingRange(12));
	public static final EntityType<DriftJelly> DRIFT_JELLY = reg("drift_jelly", EntityType.Builder.of(DriftJelly::new, MobCategory.AMBIENT).sized(1.2F, 1.0F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<Lumoth> LUMOTH = reg("lumoth", EntityType.Builder.of(Lumoth::new, MobCategory.AMBIENT).sized(0.8F, 0.7F).eyeHeight(0.4F).clientTrackingRange(8));
	public static final EntityType<Glimmerhart> GLIMMERHART = reg("glimmerhart", EntityType.Builder.of(Glimmerhart::new, MobCategory.CREATURE).sized(1.0F, 1.7F).eyeHeight(1.6F).clientTrackingRange(10));
	public static final EntityType<Shardling> SHARDLING = reg("shardling", EntityType.Builder.of(Shardling::new, MobCategory.MONSTER).sized(0.95F, 1.0F).eyeHeight(0.5F).clientTrackingRange(8));
	public static final EntityType<Gloomstalker> GLOOMSTALKER = reg("gloomstalker", EntityType.Builder.of(Gloomstalker::new, MobCategory.MONSTER).sized(1.0F, 1.2F).eyeHeight(1.0F).clientTrackingRange(8));
	public static final EntityType<VoidSentinel> VOID_SENTINEL = reg("void_sentinel", EntityType.Builder.of(VoidSentinel::new, MobCategory.MONSTER).sized(0.9F, 2.4F).eyeHeight(2.0F).fireImmune().clientTrackingRange(10));
	public static final EntityType<Astronomer> ASTRONOMER = reg("astronomer", EntityType.Builder.of(Astronomer::new, MobCategory.MONSTER).sized(1.9F, 4.6F).eyeHeight(3.9F).fireImmune().clientTrackingRange(16));

	public static final EntityType<StarBolt> STAR_BOLT = reg("star_bolt", EntityType.Builder.<StarBolt>of(StarBolt::new, MobCategory.MISC).noLootTable().sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(2));
	public static final EntityType<FallingStar> FALLING_STAR = reg("falling_star", EntityType.Builder.<FallingStar>of(FallingStar::new, MobCategory.MISC).noLootTable().sized(0.9F, 0.9F).fireImmune().clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Moonring> MOONRING = reg("moonring", EntityType.Builder.<Moonring>of(Moonring::new, MobCategory.MISC).noLootTable().sized(0.9F, 0.3F).clientTrackingRange(8).updateInterval(1));
	public static final EntityType<BlackHole> BLACK_HOLE = reg("black_hole", EntityType.Builder.<BlackHole>of(BlackHole::new, MobCategory.MISC).noLootTable().noSave().sized(1.0F, 1.0F).fireImmune().clientTrackingRange(16));

	/** Mobs with a spawn egg, in tab order. */
	public static final List<EntityType<?>> MOBS = new ArrayList<>(List.of(SKYRAY, DRIFT_JELLY, LUMOTH, GLIMMERHART, SHARDLING, GLOOMSTALKER, VOID_SENTINEL, ASTRONOMER));

	private static <T extends Entity> EntityType<T> reg(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, EndUpdate.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(SKYRAY, Skyray.attributes());
		FabricDefaultAttributeRegistry.register(DRIFT_JELLY, DriftJelly.attributes());
		FabricDefaultAttributeRegistry.register(LUMOTH, Lumoth.attributes());
		FabricDefaultAttributeRegistry.register(GLIMMERHART, Glimmerhart.attributes());
		FabricDefaultAttributeRegistry.register(SHARDLING, Shardling.attributes());
		FabricDefaultAttributeRegistry.register(GLOOMSTALKER, Gloomstalker.attributes());
		FabricDefaultAttributeRegistry.register(VOID_SENTINEL, VoidSentinel.attributes());
		FabricDefaultAttributeRegistry.register(ASTRONOMER, Astronomer.attributes());
		SpawnPlacements.register(SKYRAY, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, SkyCreature::canSpawn);
		SpawnPlacements.register(DRIFT_JELLY, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, SkyCreature::canSpawn);
		SpawnPlacements.register(LUMOTH, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyCreature::canSpawn);
		SpawnPlacements.register(GLIMMERHART, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyCreature::onEndGround);
		SpawnPlacements.register(SHARDLING, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyCreature::hostileOnEndGround);
		SpawnPlacements.register(GLOOMSTALKER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyCreature::hostileOnEndGround);
		SpawnPlacements.register(VOID_SENTINEL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyCreature::hostileOnEndGround);
	}
}
