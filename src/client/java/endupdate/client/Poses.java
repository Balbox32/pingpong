package endupdate.client;

import endupdate.entity.Astronomer;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** All of the animation in the mod. Angles are radians; positive xRot tips a part's front downward. */
final class Poses {
	private Poses() {
	}

	private static float sin(float v) {
		return Mth.sin(v);
	}

	private static float cos(float v) {
		return Mth.cos(v);
	}

	static void skyray(Function<String, ModelPart> p, GeoRenderer.State s) {
		float t = s.ageInTicks * (s.a > 0 ? 0.16F : 0.09F);
		float amp = s.a > 0 ? 0.34F : 0.2F;
		ModelPart body = p.apply("body");
		body.xRot += s.c * Mth.DEG_TO_RAD * 0.9F + sin(t) * 0.04F;
		body.zRot += Mth.clamp(s.b * 0.06F, -0.5F, 0.5F);
		body.y += cos(t) * 1.2F;
		for (int k = -1; k <= 1; k += 2) {
			String side = k > 0 ? "l" : "r";
			p.apply("wing1_" + side).zRot += k * (sin(t) * amp - 0.04F);
			p.apply("wing2_" + side).zRot += k * (sin(t - 0.75F) * amp * 1.25F);
			p.apply("wing3_" + side).zRot += k * (sin(t - 1.5F) * amp * 1.6F);
			p.apply("horn_" + side).yRot += k * sin(t * 0.7F) * 0.08F;
		}
		p.apply("tail1").yRot += sin(t * 0.6F) * 0.12F - s.b * 0.02F;
		p.apply("tail2").yRot += sin(t * 0.6F - 0.8F) * 0.2F - s.b * 0.03F;
		p.apply("tail3").yRot += sin(t * 0.6F - 1.6F) * 0.28F - s.b * 0.03F;
		p.apply("tail1").xRot += cos(t * 0.5F) * 0.08F;
		p.apply("tail2").xRot += cos(t * 0.5F - 0.7F) * 0.1F;
		p.apply("saddle").visible = s.flag;
	}

	static void jelly(Function<String, ModelPart> p, GeoRenderer.State s) {
		float t = s.ageInTicks * 0.11F;
		float squeeze = sin(t);
		ModelPart bell = p.apply("bell");
		bell.xScale = bell.zScale = 1 - squeeze * 0.07F;
		bell.yScale = 1 + squeeze * 0.09F;
		bell.y -= squeeze * 1.5F;
		bell.zRot += sin(t * 0.31F) * 0.1F;
		bell.xRot += cos(t * 0.27F) * 0.1F;
		ModelPart core = p.apply("core");
		core.yRot += t * 0.4F;
		core.xScale = core.yScale = core.zScale = 1 + 0.08F * sin(t * 2);
		for (int i = 0; i < 8; i++) {
			float a = i * Mth.PI / 4;
			float w = sin(t - 0.9F + i * 0.35F) * 0.16F + 0.14F + squeeze * 0.12F;
			p.apply("t" + i).xRot += cos(a) * w;
			p.apply("t" + i).zRot -= sin(a) * w;
			p.apply("t" + i + "b").xRot += sin(t * 1.1F - 1.6F + i) * 0.22F;
			p.apply("t" + i + "c").zRot += sin(t * 1.1F - 2.4F + i) * 0.28F;
		}
		for (int i = 0; i < 4; i++) {
			p.apply("arm" + i).xRot += sin(t - 1 + i) * 0.1F;
			p.apply("arm" + i + "b").xRot += sin(t - 1.9F + i) * 0.2F;
		}
	}

	static void lumoth(Function<String, ModelPart> p, GeoRenderer.State s) {
		float t = s.ageInTicks * 0.75F;
		p.apply("body").y += cos(t) * 0.7F;
		p.apply("body").xRot -= 0.25F;
		p.apply("abdomen").xRot += 0.3F + sin(s.ageInTicks * 0.1F) * 0.08F;
		for (int k = -1; k <= 1; k += 2) {
			String side = k > 0 ? "l" : "r";
			p.apply("wing_u_" + side).zRot -= k * (0.25F + sin(t) * 0.75F);
			p.apply("wing_l_" + side).zRot -= k * (0.1F + sin(t - 0.5F) * 0.6F);
			p.apply("ant_" + side).xRot += sin(s.ageInTicks * 0.13F + k) * 0.12F;
			for (int i = 0; i < 3; i++) {
				p.apply("leg" + i + "_" + side).xRot += 0.4F + sin(s.ageInTicks * 0.2F + i) * 0.1F;
			}
		}
	}

	private static void quad(Function<String, ModelPart> p, GeoRenderer.State s, float swing) {
		float w = s.walkAnimationPos * 0.6F;
		float v = Math.min(1, s.walkAnimationSpeed);
		float[] phase = {0, Mth.PI, Mth.PI + 0.5F, 0.5F};
		String[] leg = {"leg_fl", "leg_fr", "leg_bl", "leg_br"};
		for (int i = 0; i < 4; i++) {
			float a = w + phase[i];
			p.apply(leg[i]).xRot += cos(a) * swing * v;
			p.apply(leg[i] + "2").xRot += Math.max(0, -sin(a)) * swing * 1.1F * v * (i < 2 ? -0.7F : 0.9F);
		}
	}

	static void hart(Function<String, ModelPart> p, GeoRenderer.State s) {
		quad(p, s, 0.95F);
		float v = Math.min(1, s.walkAnimationSpeed);
		p.apply("body").y += Math.abs(sin(s.walkAnimationPos * 0.6F)) * -1.4F * v;
		p.apply("neck").xRot += sin(s.ageInTicks * 0.05F) * 0.04F + v * 0.15F;
		p.apply("head").xRot += s.xRot * Mth.DEG_TO_RAD * 0.8F;
		p.apply("neck").yRot += s.yRot * Mth.DEG_TO_RAD * 0.35F;
		p.apply("head").yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
		p.apply("tail").zRot += sin(s.ageInTicks * 0.3F) * 0.2F;
		float flick = Math.max(0, sin(s.ageInTicks * 0.07F) - 0.9F) * 6;
		p.apply("ear_l").zRot += flick * 0.5F;
		p.apply("ear_r").zRot -= Math.max(0, cos(s.ageInTicks * 0.06F) - 0.9F) * 3;
	}

	static void shardling(Function<String, ModelPart> p, GeoRenderer.State s) {
		float w = s.walkAnimationPos * 1.5F;
		float v = Math.min(1, s.walkAnimationSpeed * 1.5F);
		ModelPart body = p.apply("body");
		body.y += sin(s.ageInTicks * 0.12F) * 0.5F - s.a * 4;
		body.xRot -= sin(s.a * Mth.PI) * 0.5F;
		body.zRot += sin(w) * 0.06F * v;
		body.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
		for (int i = 0; i < 3; i++) {
			for (int k = -1; k <= 1; k += 2) {
				ModelPart leg = p.apply("leg" + i + "_" + (k > 0 ? "l" : "r"));
				float a = w + i * 2.1F + (k > 0 ? Mth.PI : 0);
				leg.yRot += sin(a) * 0.45F * v;
				leg.zRot -= k * Math.max(0, cos(a)) * 0.5F * v;
			}
		}
		for (int i = 0; i < 6; i++) {
			ModelPart sp = p.apply("sp" + i);
			sp.yScale = 1 + 0.05F * sin(s.ageInTicks * 0.15F + i) + s.a * 0.25F;
		}
	}

	static void stalker(Function<String, ModelPart> p, GeoRenderer.State s) {
		quad(p, s, 1.0F);
		float t = s.ageInTicks;
		float v = Math.min(1, s.walkAnimationSpeed);
		p.apply("body").xRot += (s.flag ? 0.06F : 0) + sin(s.walkAnimationPos * 0.6F) * 0.05F * v;
		p.apply("chest").yRot += sin(s.walkAnimationPos * 0.6F) * 0.07F * v;
		p.apply("neck").xRot += s.flag ? 0.25F : sin(t * 0.06F) * 0.05F;
		p.apply("head").xRot += s.xRot * Mth.DEG_TO_RAD - (s.flag ? 0.25F : 0);
		p.apply("head").yRot += s.yRot * Mth.DEG_TO_RAD * 0.8F;
		p.apply("jaw").xRot += (s.flag ? 0.25F : 0.03F * sin(t * 0.1F)) + sin(s.a * Mth.PI) * 0.6F;
		p.apply("tail1").yRot += sin(t * 0.09F) * 0.3F;
		p.apply("tail2").yRot += sin(t * 0.09F - 0.9F) * 0.45F;
		p.apply("tail3").yRot += sin(t * 0.09F - 1.8F) * 0.4F;
		for (int i = 0; i < 4; i++) {
			p.apply("cap" + i).yScale = 1 + 0.07F * sin(t * 0.1F + i);
		}
	}

	static void sentinel(Function<String, ModelPart> p, GeoRenderer.State s) {
		float t = s.ageInTicks * 0.08F;
		float v = Math.min(1, s.walkAnimationSpeed);
		ModelPart body = p.apply("body");
		body.y += sin(t) * 1.4F - 1;
		body.xRot += v * 0.18F;
		p.apply("head").xRot += s.xRot * Mth.DEG_TO_RAD - v * 0.15F;
		p.apply("head").yRot += s.yRot * Mth.DEG_TO_RAD;
		p.apply("head").y += sin(t - 0.6F) * 0.5F;
		p.apply("ring").zRot += s.ageInTicks * 0.025F;
		p.apply("ring").z += 1 + sin(t) * 0.5F;
		for (int i = 0; i < 4; i++) {
			p.apply("cl" + i).xRot += 0.12F + sin(t * 1.4F + i * 1.5F) * 0.07F + (i == 2 ? v * 0.5F : 0) - (i == 0 ? v * 0.1F : 0);
		}
		p.apply("paul_l").y += sin(t - 0.9F) * 0.6F;
		p.apply("paul_r").y += sin(t - 1.2F) * 0.6F;
		float hit = sin(Mth.sqrt(s.a) * Mth.PI);
		p.apply("arm_r").xRot += (s.flag ? -1.1F : -0.25F) + sin(t) * 0.05F - hit * 1.5F;
		p.apply("arm_r").yRot += hit * 0.9F;
		p.apply("fore_r").xRot -= s.flag ? 0.3F : 0.45F;
		p.apply("glaive").xRot -= s.flag ? 0.2F : 0.85F;
		p.apply("arm_l").xRot += -0.15F - sin(t) * 0.06F - (s.flag ? 0.5F : 0);
		p.apply("arm_l").zRot -= 0.1F;
		p.apply("fore_l").xRot -= 0.3F;
	}

	static void astronomer(Function<String, ModelPart> p, GeoRenderer.State s) {
		float t = s.ageInTicks * 0.06F;
		ModelPart body = p.apply("body");
		body.y += sin(t) * 2.2F;
		body.xRot += s.d * 0.5F;
		p.apply("head").xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F + sin(t * 0.8F) * 0.04F - s.d * 0.9F;
		p.apply("head").yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD;
		float a = s.a;
		for (int i = 0; i < 4; i++) {
			p.apply("robe" + i).xRot += sin(t * 1.3F - i * 0.7F) * 0.05F;
			p.apply("robe" + i).zRot += cos(t - i * 0.6F) * 0.04F;
		}
		for (int i = 0; i < 6; i++) {
			p.apply("tat" + i).xRot += 0.15F + sin(t * 1.6F + i) * 0.12F;
		}
		for (int k = -1; k <= 1; k += 2) {
			String side = k > 0 ? "l" : "r";
			ModelPart up = p.apply("arm0_" + side);
			ModelPart upb = p.apply("arm0_" + side + "b");
			ModelPart lo = p.apply("arm1_" + side);
			ModelPart lob = p.apply("arm1_" + side + "b");
			up.zRot -= k * sin(t) * 0.05F;
			lo.xRot -= 0.5F + sin(t + k) * 0.05F;
			lob.xRot -= 0.5F;
			lob.zRot += k * 0.5F;
			switch (s.variant) {
				case Astronomer.VOLLEY -> {
					up.xRot -= a * (1.5F + 0.12F * sin(s.ageInTicks * 0.9F + k));
					up.zRot += k * a * 0.3F;
					upb.xRot += a * 0.4F;
				}
				case Astronomer.STARFALL, Astronomer.ARRIVE -> {
					up.zRot -= k * a * 1.9F;
					upb.xRot += a * 0.3F;
					lo.zRot -= k * a * 1.0F;
				}
				case Astronomer.ORBIT -> {
					up.zRot -= k * a * 1.05F;
					upb.xRot += a * 0.6F;
					lo.zRot -= k * a * 1.2F;
					lo.xRot += a * 0.5F;
				}
				case Astronomer.GRAVITY -> {
					up.xRot -= a * 1.2F;
					up.yRot -= k * a * 0.5F;
					lo.xRot -= a * 0.5F;
				}
				default -> {
				}
			}
		}
		float fall = s.d;
		p.apply("halo").zRot += s.c * 0.35F;
		p.apply("halo2").zRot -= s.c * 0.6F;
		p.apply("halo2").xRot += sin(t * 0.5F) * 0.25F;
		p.apply("halo").xRot += fall * 1.2F;
		p.apply("halo").y += fall * 20;
		float shrink = 1 - fall;
		for (int i = 0; i < 3; i++) {
			ModelPart m = p.apply("moon" + i);
			ModelPart b = p.apply("mb" + i);
			m.yRot += s.c * (1.0F - i * 0.12F) + i * 2.094F;
			m.xRot += 0;
			m.y += (i - 1) * 9 + sin(t * 1.4F + i * 2) * 3 + 6;
			b.z *= s.b * (0.75F + 0.25F * shrink);
			b.yRot += s.ageInTicks * 0.05F;
			b.xRot += s.ageInTicks * 0.03F;
			b.xScale = b.yScale = b.zScale = Math.max(0.01F, shrink) * (s.variant == Astronomer.ORBIT ? 1 + a * 0.5F : 1);
		}
	}
}
