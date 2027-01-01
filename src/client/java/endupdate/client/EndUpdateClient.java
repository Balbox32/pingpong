package endupdate.client;

import endupdate.EndUpdate;
import endupdate.ModBlocks;
import endupdate.ModEntities;
import endupdate.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.Block;

public class EndUpdateClient implements ClientModInitializer {
	static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(EndUpdate.id(name), "main");
	}

	@Override
	public void onInitializeClient() {
		for (Block b : ModBlocks.CUTOUT) {
			BlockRenderLayerMap.putBlock(b, ChunkSectionLayer.CUTOUT);
		}
		for (Block b : new Block[] {ModBlocks.RUNE_VEILSTONE, ModBlocks.LUNE_LOG, ModBlocks.EMBER_LOG, ModBlocks.ASTRAL_ALTAR, ModBlocks.END_STELLARITE_ORE, ModBlocks.VEILSTONE_STELLARITE_ORE, ModBlocks.VOID_OPAL_ORE, ModBlocks.SUNAMBER_ORE}) {
			BlockRenderLayerMap.putBlock(b, ChunkSectionLayer.CUTOUT);
		}
		for (Block b : ModBlocks.TRANSLUCENT) {
			BlockRenderLayerMap.putBlock(b, ChunkSectionLayer.TRANSLUCENT);
		}

		EntityModelLayerRegistry.registerModelLayer(layer("skyray"), Geo::skyray);
		EntityModelLayerRegistry.registerModelLayer(layer("drift_jelly"), Geo::drift_jelly);
		EntityModelLayerRegistry.registerModelLayer(layer("lumoth"), Geo::lumoth);
		EntityModelLayerRegistry.registerModelLayer(layer("glimmerhart"), Geo::glimmerhart);
		EntityModelLayerRegistry.registerModelLayer(layer("shardling"), Geo::shardling);
		EntityModelLayerRegistry.registerModelLayer(layer("gloomstalker"), Geo::gloomstalker);
		EntityModelLayerRegistry.registerModelLayer(layer("void_sentinel"), Geo::void_sentinel);
		EntityModelLayerRegistry.registerModelLayer(layer("astronomer"), Geo::astronomer);
		EntityModelLayerRegistry.registerModelLayer(layer("falling_star"), Geo::falling_star);

		String[] jelly = {"_rose", "_azure", "_citrine"};
		String[] shard = {"_rose", "_azure", "_violet"};
		EntityRendererRegistry.register(ModEntities.SKYRAY, c -> new GeoRenderer<>(c, "skyray", 1.1F, 1.0F, null, Poses::skyray, (e, s, t) -> {
			s.flag = e.isTame();
			s.a = e.getDeltaMovement().length() > 0.12 ? 1 : 0;
			s.b = net.minecraft.util.Mth.wrapDegrees(e.getYRot() - e.yRotO);
			s.c = e.getXRot(t);
		}));
		EntityRendererRegistry.register(ModEntities.DRIFT_JELLY, c -> new GeoRenderer<>(c, "drift_jelly", 0.5F, 1.0F, jelly, Poses::jelly, (e, s, t) -> s.variant = e.getColor()));
		EntityRendererRegistry.register(ModEntities.LUMOTH, c -> new GeoRenderer<>(c, "lumoth", 0.3F, 0.9F, null, Poses::lumoth, (e, s, t) -> { }));
		EntityRendererRegistry.register(ModEntities.GLIMMERHART, c -> new GeoRenderer<>(c, "glimmerhart", 0.6F, 1.0F, null, Poses::hart, (e, s, t) -> { }));
		EntityRendererRegistry.register(ModEntities.SHARDLING, c -> new GeoRenderer<>(c, "shardling", 0.5F, 1.0F, shard, Poses::shardling, (e, s, t) -> {
			s.variant = e.getColor();
			s.a = e.getAttackAnim(t);
		}));
		EntityRendererRegistry.register(ModEntities.GLOOMSTALKER, c -> new GeoRenderer<>(c, "gloomstalker", 0.7F, 1.05F, null, Poses::stalker, (e, s, t) -> {
			s.a = e.getAttackAnim(t);
			s.flag = e.isAggressive();
		}));
		EntityRendererRegistry.register(ModEntities.VOID_SENTINEL, c -> new GeoRenderer<>(c, "void_sentinel", 0.5F, 1.0F, null, Poses::sentinel, (e, s, t) -> {
			s.a = e.getAttackAnim(t);
			s.flag = e.isAggressive();
		}));
		EntityRendererRegistry.register(ModEntities.ASTRONOMER, c -> new GeoRenderer<>(c, "astronomer", 1.2F, 1.0F, null, Poses::astronomer, (e, s, t) -> {
			s.variant = e.getAttack();
			s.a = net.minecraft.util.Mth.lerp(t, e.poseO, e.pose);
			s.b = net.minecraft.util.Mth.lerp(t, e.orbitO, e.orbit);
			s.c = net.minecraft.util.Mth.lerp(t, e.spinO, e.spin);
			s.d = e.deathTime > 0 ? (e.deathTime + t) / 90.0F : 0;
			s.deathTime = 0;
		}));
		EntityRendererRegistry.register(ModEntities.STAR_BOLT, EffectRenderers.Bolt::new);
		EntityRendererRegistry.register(ModEntities.FALLING_STAR, EffectRenderers.Star::new);
		EntityRendererRegistry.register(ModEntities.MOONRING, EffectRenderers.Ring::new);
		EntityRendererRegistry.register(ModEntities.BLACK_HOLE, EffectRenderers.Hole::new);

		particle(ModParticles.LUNE_PETAL, new GlowParticle.Style(70, 0.09F, 0.012F, 0.94F, 0.012F, 0.06F, false));
		particle(ModParticles.EMBER_LEAF, new GlowParticle.Style(80, 0.1F, 0.02F, 0.95F, 0.016F, 0.08F, false));
		particle(ModParticles.AMBER_MOTE, new GlowParticle.Style(90, 0.05F, -0.004F, 0.96F, 0.006F, 0, true));
		particle(ModParticles.PRISM_GLINT, new GlowParticle.Style(26, 0.09F, 0, 0.9F, 0.002F, 0, true));
		particle(ModParticles.INK_SPORE, new GlowParticle.Style(110, 0.05F, -0.006F, 0.96F, 0.005F, 0, true));
		particle(ModParticles.REEF_BUBBLE, new GlowParticle.Style(100, 0.08F, -0.012F, 0.95F, 0.006F, 0, false));
		particle(ModParticles.STAR_SPARK, new GlowParticle.Style(32, 0.11F, 0, 0.92F, 0.002F, 0, true));
		particle(ModParticles.RIFT, new GlowParticle.Style(24, 0.14F, 0, 0.88F, 0.003F, 0.15F, true));
		particle(ModParticles.ECLIPSE_EMBER, new GlowParticle.Style(28, 0.12F, 0, 0.95F, 0.002F, 0.05F, true));
		particle(ModParticles.UPDRAFT, new GlowParticle.Style(36, 0.1F, -0.02F, 0.97F, 0.004F, 0, true));
	}

	private static void particle(SimpleParticleType type, GlowParticle.Style style) {
		ParticleFactoryRegistry.getInstance().register(type, sprites -> new GlowParticle.Provider(sprites, style));
	}
}
