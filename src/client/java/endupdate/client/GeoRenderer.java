package endupdate.client;

import com.mojang.blaze3d.vertex.PoseStack;
import endupdate.EndUpdate;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

/** Renders every mob in the mod: a skin, a glow map on top, and a pose function. */
public class GeoRenderer<T extends Mob> extends MobRenderer<T, GeoRenderer.State, GeoRenderer.Shape> {
	public static class State extends LivingEntityRenderState {
		public int variant;
		public boolean flag;
		public float a;
		public float b;
		public float c;
		public float d;
	}

	@FunctionalInterface
	public interface Pose {
		void apply(Function<String, ModelPart> parts, State s);
	}

	@FunctionalInterface
	public interface Extract<T> {
		void apply(T entity, State s, float partial);
	}

	public static class Shape extends EntityModel<State> {
		private final Function<String, ModelPart> lookup;
		private final Pose pose;

		Shape(ModelPart root, Pose pose, Function<Identifier, net.minecraft.client.renderer.rendertype.RenderType> type) {
			super(root, type);
			this.lookup = root.createPartLookup();
			this.pose = pose;
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.pose.apply(this.lookup, s);
		}
	}

	private final Identifier[] skins;
	private final Identifier[] glows;
	private final Extract<T> extract;
	private final float size;

	public GeoRenderer(EntityRendererProvider.Context ctx, String name, float shadow, float size, String[] variants, Pose pose, Extract<T> extract) {
		super(ctx, new Shape(ctx.bakeLayer(EndUpdateClient.layer(name)), pose, switch (name) {
			case "drift_jelly" -> RenderTypes::entityTranslucentEmissive;
			case "astronomer" -> RenderTypes::entityCutout; // hides the inside of a moon when it sweeps past the camera
			default -> RenderTypes::entityCutoutNoCull;
		}), shadow);
		String[] v = variants == null ? new String[] {""} : variants;
		this.skins = new Identifier[v.length];
		this.glows = new Identifier[v.length];
		for (int i = 0; i < v.length; i++) {
			this.skins[i] = EndUpdate.id("textures/entity/" + name + v[i] + ".png");
			this.glows[i] = EndUpdate.id("textures/entity/" + name + v[i] + "_glow.png");
		}
		this.extract = extract;
		this.size = size;
		this.addLayer(new Glow(this));
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T entity, State s, float partial) {
		super.extractRenderState(entity, s, partial);
		this.extract.apply(entity, s, partial);
	}

	@Override
	public Identifier getTextureLocation(State s) {
		return this.skins[Math.floorMod(s.variant, this.skins.length)];
	}

	@Override
	protected void scale(State s, PoseStack pose) {
		pose.scale(this.size, this.size, this.size);
	}

	@Override
	protected AABB getBoundingBoxForCulling(T entity) {
		return super.getBoundingBoxForCulling(entity).inflate(2.5);
	}

	private class Glow extends RenderLayer<State, Shape> {
		Glow(RenderLayerParent<State, Shape> parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack pose, SubmitNodeCollector out, int light, State s, float yRot, float xRot) {
			if (s.isInvisible) {
				return;
			}
			out.order(1).submitModel(this.getParentModel(), s, pose, RenderTypes.eyes(GeoRenderer.this.glows[Math.floorMod(s.variant, GeoRenderer.this.glows.length)]), 15728880, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor, null);
		}
	}
}
