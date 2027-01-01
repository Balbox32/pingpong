package endupdate.entity;

import endupdate.Fx;
import endupdate.ModEntities;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Pulls in everything nearby, grinds it, then lets go all at once. */
public class BlackHole extends Entity {
	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(BlackHole.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(BlackHole.class, EntityDataSerializers.INT);
	private LivingEntity owner;
	private float grind = 4.0F;
	private float nova = 16.0F;

	public BlackHole(EntityType<? extends BlackHole> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.noPhysics = true;
	}

	public static BlackHole open(ServerLevel level, LivingEntity owner, Vec3 at, float size, int life, float grind, float nova) {
		BlackHole h = new BlackHole(ModEntities.BLACK_HOLE, level);
		h.owner = owner;
		h.grind = grind;
		h.nova = nova;
		h.setPos(at);
		h.entityData.set(SIZE, size);
		h.entityData.set(LIFE, life);
		level.addFreshEntity(h);
		level.playSound(null, at.x, at.y, at.z, ModSounds.SINGULARITY, SoundSource.PLAYERS, 1.0F + size, size > 2 ? 0.7F : 1.1F);
		return h;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(SIZE, 1.0F);
		builder.define(LIFE, 60);
	}

	/** Visible radius: blooms open, breathes, then collapses to a point just before the nova. */
	public float radius(float time) {
		float size = this.entityData.get(SIZE);
		int life = this.entityData.get(LIFE);
		float open = Mth.clamp(time / 14.0F, 0, 1);
		open = 1 - (1 - open) * (1 - open) * (1 - open);
		float close = Mth.clamp((life - time) / 7.0F, 0, 1);
		return size * open * close * (1 + 0.04F * Mth.sin(time * 0.5F));
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double d) {
		return d < 200 * 200;
	}

	@Override
	public void tick() {
		super.tick();
		float size = this.entityData.get(SIZE);
		float r = this.radius(this.tickCount);
		Vec3 c = this.position();
		if (this.level() instanceof ServerLevel level) {
			boolean evil = this.owner instanceof Enemy;
			double reach = size * 6.5 + 3;
			DamageSource src = this.damageSources().indirectMagic(this, this.owner);
			for (Entity e : level.getEntities(this, new AABB(c, c).inflate(reach), x -> x.isAlive() && !(x instanceof BlackHole) && !x.isSpectator())) {
				if (Fx.friendly(this.owner, e) || evil && e instanceof Enemy || e instanceof Player p && p.getAbilities().flying) {
					continue;
				}
				Vec3 to = c.subtract(e.getBoundingBox().getCenter());
				double d = to.length();
				if (d > reach) {
					continue;
				}
				double weight = e instanceof LivingEntity l ? 1.0 - 0.75 * l.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) : 1.0;
				double pull = (0.05 + 0.2 * (1 - d / reach)) * weight * (evil ? 0.55 : 1.0);
				Vec3 swirl = new Vec3(-to.z, 0, to.x).normalize().scale(pull * 0.5);
				e.setDeltaMovement(e.getDeltaMovement().scale(0.93).add(to.normalize().scale(pull)).add(swirl));
				e.hurtMarked = true;
				e.resetFallDistance();
				if (e instanceof LivingEntity l && d < r + 1.6 && this.tickCount % 8 == 0) {
					l.invulnerableTime = 0;
					l.hurtServer(level, src, this.grind);
				}
			}
			if (this.tickCount >= this.entityData.get(LIFE)) {
				this.detonate(level, c, size, evil, src);
			}
		} else {
			int n = (int) (4 + size * 6);
			for (int i = 0; i < n; i++) {
				double a = this.random.nextDouble() * Math.PI * 2;
				double d = r * (1.8 + this.random.nextDouble() * 2.4) + 0.5;
				double x = Math.cos(a) * d;
				double z = Math.sin(a) * d;
				double s = 0.07;
				this.level().addParticle(ModParticles.ECLIPSE_EMBER, true, true, c.x + x, c.y + this.random.nextGaussian() * 0.15 * size, c.z + z, -x * s - z * 0.12, 0, -z * s + x * 0.12);
			}
		}
	}

	private void detonate(ServerLevel level, Vec3 c, float size, boolean evil, DamageSource src) {
		double reach = size * 4 + 2.5;
		Fx.area(level, c, reach, e -> !Fx.friendly(this.owner, e) && !(evil && e instanceof Enemy), e -> {
			e.invulnerableTime = 0;
			e.hurtServer(level, src, this.nova);
			Vec3 push = e.position().subtract(c).normalize().scale(0.9 + size * 0.2);
			e.push(push.x, 0.5, push.z);
			e.hurtMarked = true;
		});
		for (int k = 0; k < (size > 2 ? 4 : 2); k++) {
			Fx.ring(level, k % 2 == 0 ? ModParticles.ECLIPSE_EMBER : ModParticles.STAR_SPARK, c.add(0, k * 0.3, 0), 0.5 + k * 0.4, (int) (40 + size * 20), 0.6 + size * 0.22 - k * 0.1);
		}
		Fx.burst(level, ModParticles.ECLIPSE_EMBER, c, (int) (60 + size * 40), 0.5 + size * 0.1);
		level.sendParticles(size > 2 ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, true, false, c.x, c.y, c.z, 1, 0, 0, 0, 0);
		level.playSound(null, c.x, c.y, c.z, ModSounds.NOVA, SoundSource.PLAYERS, 1.5F + size, size > 2 ? 0.75F : 1.2F);
		this.discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
	}
}
