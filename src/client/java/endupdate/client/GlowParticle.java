package endupdate.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** One self-lit particle with a handful of dials, so every effect in the mod shares the same soft light. */
public class GlowParticle extends SingleQuadParticle {
	/** lifetime in ticks, size, gravity, drag, sideways wander, spin, whether it shrinks as it dies */
	public record Style(int life, float size, float gravity, float drag, float wander, float spin, boolean shrink) {
	}

	private final Style style;
	private final float phase;
	private final float turn;

	GlowParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, Style style, RandomSource random) {
		super(level, x, y, z, sprites.get(random));
		this.style = style;
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.lifetime = (int) (style.life * (0.7F + random.nextFloat() * 0.6F));
		this.quadSize = style.size * (0.65F + random.nextFloat() * 0.8F);
		this.gravity = style.gravity;
		this.friction = style.drag;
		this.hasPhysics = false;
		this.phase = random.nextFloat() * 6.28F;
		this.turn = (random.nextFloat() - 0.5F) * 2 * style.spin;
		this.roll = this.oRoll = style.spin > 0 ? random.nextFloat() * 6.28F : 0;
		this.alpha = 0;
	}

	@Override
	public void tick() {
		super.tick();
		this.oRoll = this.roll;
		this.roll += this.turn;
		this.xd += Mth.sin(this.phase + this.age * 0.11F) * this.style.wander * 0.3F;
		this.zd += Mth.cos(this.phase * 1.7F + this.age * 0.09F) * this.style.wander * 0.3F;
		float t = this.age / (float) this.lifetime;
		this.alpha = Mth.clamp(Math.min(t * 8, (1 - t) * 3), 0, 1);
	}

	@Override
	public float getQuadSize(float partial) {
		float t = Mth.clamp((this.age + partial) / this.lifetime, 0, 1);
		float twinkle = 1 + 0.18F * Mth.sin(this.phase + (this.age + partial) * 0.5F);
		return this.quadSize * twinkle * (this.style.shrink ? 1 - t * t * 0.8F : 1);
	}

	@Override
	protected int getLightColor(float partial) {
		return 15728880;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public record Provider(SpriteSet sprites, Style style) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz, RandomSource random) {
			return new GlowParticle(level, x, y, z, vx, vy, vz, this.sprites, this.style, random);
		}
	}
}
