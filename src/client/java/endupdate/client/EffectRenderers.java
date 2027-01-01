package endupdate.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import endupdate.EndUpdate;
import endupdate.ModItems;
import endupdate.entity.BlackHole;
import endupdate.entity.FallingStar;
import endupdate.entity.Moonring;
import endupdate.entity.StarBolt;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Light, stars and black holes. */
final class EffectRenderers {
	private static final Identifier GLOW = EndUpdate.id("textures/entity/halo_glow.png");
	private static final Identifier DISK = EndUpdate.id("textures/entity/accretion.png");
	private static final Identifier BLACK = EndUpdate.id("textures/entity/void_black.png");
	private static final Identifier STAR = EndUpdate.id("textures/entity/falling_star.png");
	private static final int FULL = 15728880;
	private static final int[] COLORS = {0xFFFF7D98, 0xFF5BBCF7, 0xFFAE76FF, 0xFF96E6FF};

	private EffectRenderers() {
	}

	private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color) {
		out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL).setNormal(pose, 0, 1, 0);
	}

	/** A square in the XY plane, visible from both sides. */
	private static void square(VertexConsumer out, PoseStack.Pose pose, float w, float h, int color) {
		vertex(out, pose, -w, -h, 0, 0, 1, color);
		vertex(out, pose, w, -h, 0, 1, 1, color);
		vertex(out, pose, w, h, 0, 1, 0, color);
		vertex(out, pose, -w, h, 0, 0, 0, color);
		vertex(out, pose, -w, h, 0, 0, 0, color);
		vertex(out, pose, w, h, 0, 1, 0, color);
		vertex(out, pose, w, -h, 0, 1, 1, color);
		vertex(out, pose, -w, -h, 0, 0, 1, color);
	}

	public static class State extends EntityRenderState {
		int color;
		float yaw;
		float pitch;
		float size;
		float time;
		final ItemStackRenderState item = new ItemStackRenderState();
	}

	private static void aim(State s, Vec3 v) {
		s.yaw = (float) Mth.atan2(v.x, v.z);
		s.pitch = (float) Mth.atan2(v.y, v.horizontalDistance());
	}

	static class Bolt extends EntityRenderer<StarBolt, State> {
		Bolt(EntityRendererProvider.Context ctx) {
			super(ctx);
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(StarBolt e, State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.color = COLORS[Math.floorMod(e.getColor(), 4)];
			aim(s, e.getDeltaMovement());
		}

		@Override
		public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
			pose.pushPose();
			pose.translate(0, 0.2F, 0);
			pose.pushPose();
			pose.mulPose(Axis.YP.rotation(s.yaw - Mth.HALF_PI));
			pose.mulPose(Axis.ZP.rotation(s.pitch));
			for (int i = 0; i < 2; i++) {
				pose.mulPose(Axis.XP.rotation(Mth.HALF_PI));
				out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> {
					square(vc, p, 1.1F, 0.22F, s.color);
					square(vc, p, 0.7F, 0.09F, -1);
				});
			}
			pose.popPose();
			pose.mulPose(cam.orientation);
			out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> square(vc, p, 0.45F, 0.45F, s.color));
			pose.popPose();
			super.submit(s, pose, out, cam);
		}
	}

	static class Star extends EntityRenderer<FallingStar, State> {
		private final ModelPart model;

		Star(EntityRendererProvider.Context ctx) {
			super(ctx);
			this.model = ctx.bakeLayer(EndUpdateClient.layer("falling_star"));
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(FallingStar e, State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.time = e.tickCount + partial;
			aim(s, e.getDeltaMovement());
		}

		@Override
		public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
			pose.pushPose();
			pose.translate(0, 0.45F, 0);
			pose.pushPose();
			pose.mulPose(Axis.YP.rotation(s.yaw - Mth.HALF_PI));
			pose.mulPose(Axis.ZP.rotation(s.pitch));
			pose.translate(-3.2F, 0, 0);
			for (int i = 0; i < 2; i++) {
				pose.mulPose(Axis.XP.rotation(Mth.HALF_PI));
				out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> {
					square(vc, p, 4.6F, 0.9F, 0xFF3F8FE8);
					square(vc, p, 3.6F, 0.4F, 0xFFC8F4FF);
				});
			}
			pose.popPose();
			pose.pushPose();
			pose.mulPose(Axis.YP.rotation(s.time * 0.5F));
			pose.mulPose(Axis.XP.rotation(s.time * 0.35F));
			out.submitModelPart(this.model, pose, RenderTypes.entityCutoutNoCull(STAR), FULL, OverlayTexture.NO_OVERLAY, null);
			pose.popPose();
			pose.mulPose(cam.orientation);
			out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> square(vc, p, 2.2F, 2.2F, 0xFF7FD4FF));
			pose.popPose();
			super.submit(s, pose, out, cam);
		}
	}

	static class Ring extends EntityRenderer<Moonring, State> {
		private final ItemModelResolver items;

		Ring(EntityRendererProvider.Context ctx) {
			super(ctx);
			this.items = ctx.getItemModelResolver();
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(Moonring e, State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.time = e.tickCount + partial;
			this.items.updateForNonLiving(s.item, new ItemStack(ModItems.MOONRING), ItemDisplayContext.NONE, e);
		}

		@Override
		public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
			pose.pushPose();
			pose.translate(0, 0.15F, 0);
			pose.pushPose();
			pose.mulPose(Axis.ZP.rotation(0.25F));
			pose.mulPose(Axis.YP.rotation(-s.time * 1.1F));
			pose.mulPose(Axis.XP.rotation(Mth.HALF_PI));
			pose.scale(1.35F, 1.35F, 1.35F);
			s.item.submit(pose, out, FULL, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.popPose();
			pose.mulPose(Axis.ZP.rotation(0.25F));
			pose.mulPose(Axis.XP.rotation(Mth.HALF_PI));
			out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> square(vc, p, 1.2F, 1.2F, 0xFF2F8DE4));
			pose.popPose();
			super.submit(s, pose, out, cam);
		}
	}

	static class Hole extends EntityRenderer<BlackHole, State> {
		Hole(EntityRendererProvider.Context ctx) {
			super(ctx);
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(BlackHole e, State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.time = e.tickCount + partial;
			s.size = e.radius(s.time);
		}

		@Override
		protected boolean affectedByCulling(BlackHole e) {
			return false;
		}

		@Override
		public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState cam) {
			float r = Math.max(0.02F, s.size);
			pose.pushPose();
			pose.scale(r, r, r);
			out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(BLACK), (p, vc) -> sphere(vc, p));
			// the disk, seen edge-on
			pose.pushPose();
			pose.mulPose(Axis.ZP.rotation(0.28F));
			pose.mulPose(Axis.XP.rotation(Mth.HALF_PI + 0.1F));
			pose.pushPose();
			pose.mulPose(Axis.ZP.rotation(s.time * 0.21F));
			out.submitCustomGeometry(pose, RenderTypes.eyes(DISK), (p, vc) -> square(vc, p, 3.3F, 3.3F, -1));
			pose.popPose();
			pose.translate(0, 0, 0.03F);
			pose.mulPose(Axis.ZP.rotation(s.time * 0.13F));
			out.submitCustomGeometry(pose, RenderTypes.eyes(DISK), (p, vc) -> square(vc, p, 4.3F, 4.3F, 0xFF9A5A78));
			pose.popPose();
			// light bent over the top, always facing the viewer
			pose.pushPose();
			pose.mulPose(cam.orientation);
			pose.mulPose(Axis.ZP.rotation(-s.time * 0.17F));
			out.submitCustomGeometry(pose, RenderTypes.eyes(DISK), (p, vc) -> square(vc, p, 2.75F, 2.75F, 0xFFFFE2B8));
			pose.popPose();
			pose.mulPose(cam.orientation);
			out.submitCustomGeometry(pose, RenderTypes.eyes(GLOW), (p, vc) -> square(vc, p, 4.8F, 4.8F, 0xFF6A2A18));
			pose.popPose();
			super.submit(s, pose, out, cam);
		}

		private static void sphere(VertexConsumer vc, PoseStack.Pose p) {
			int rows = 12;
			int cols = 20;
			for (int i = 0; i < rows; i++) {
				float a0 = Mth.PI * i / rows;
				float a1 = Mth.PI * (i + 1) / rows;
				for (int j = 0; j < cols; j++) {
					float b0 = Mth.TWO_PI * j / cols;
					float b1 = Mth.TWO_PI * (j + 1) / cols;
					point(vc, p, a0, b0);
					point(vc, p, a1, b0);
					point(vc, p, a1, b1);
					point(vc, p, a0, b1);
				}
			}
		}

		private static void point(VertexConsumer vc, PoseStack.Pose p, float a, float b) {
			vertex(vc, p, Mth.sin(a) * Mth.cos(b), Mth.cos(a), Mth.sin(a) * Mth.sin(b), 0.5F, 0.5F, 0xFF000000);
		}
	}
}
