package endupdate.entity;

import endupdate.Fx;
import endupdate.ModEntities;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A star pulled out of the sky. Leaves the ground alone; leaves enemies less so. */
public class FallingStar extends Projectile {
	private float power = 14.0F;
	private int delay;

	public FallingStar(EntityType<? extends FallingStar> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	/** Drops a star onto a point, arriving after {@code delay} ticks of waiting plus the fall itself. */
	public static void call(ServerLevel level, LivingEntity owner, Vec3 target, double height, double speed, float power, int delay) {
		FallingStar s = new FallingStar(ModEntities.FALLING_STAR, level);
		s.setOwner(owner);
		double a = level.random.nextDouble() * Math.PI * 2;
		Vec3 from = target.add(Math.cos(a) * height * 0.35, height, Math.sin(a) * height * 0.35);
		s.setPos(from);
		s.setDeltaMovement(target.subtract(from).normalize().scale(speed));
		s.power = power;
		s.delay = delay;
		level.addFreshEntity(s);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double d) {
		return d < 160 * 160;
	}

	@Override
	public void tick() {
		if (this.level() instanceof ServerLevel && this.delay-- > 0) {
			this.tickCount = 0;
			return;
		}
		super.tick();
		Vec3 v = this.getDeltaMovement();
		if (this.level() instanceof ServerLevel level) {
			HitResult hit = this.tickCount < 2 ? null : ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
			if (hit != null && hit.getType() != HitResult.Type.MISS) {
				this.setPos(hit.getLocation());
				this.impact(level);
				return;
			}
			if (this.tickCount > 120 || this.getY() < level.getMinY() - 20) {
				this.discard();
				return;
			}
		} else {
			for (int i = 0; i < 7; i++) {
				double t = i / 7.0;
				this.level().addParticle(i % 3 == 0 ? ModParticles.RIFT : ModParticles.STAR_SPARK, true, true, this.getX() - v.x * t + this.random.nextGaussian() * 0.2, this.getY() + 0.4 - v.y * t + this.random.nextGaussian() * 0.2, this.getZ() - v.z * t + this.random.nextGaussian() * 0.2, -v.x * 0.05, 0.02, -v.z * 0.05);
			}
		}
		this.setPos(this.position().add(v));
	}

	private void impact(ServerLevel level) {
		Vec3 c = this.position();
		Entity owner = this.getOwner();
		boolean evil = owner instanceof Enemy;
		Fx.area(level, c, 4.5, e -> !Fx.friendly(owner, e) && !(evil && e instanceof Enemy), e -> {
			double f = 1.0 - 0.55 * Math.min(1, e.position().distanceTo(c) / 4.5);
			e.invulnerableTime = 0;
			e.hurtServer(level, this.damageSources().indirectMagic(this, owner), (float) (this.power * f));
			Vec3 push = e.position().subtract(c).normalize().scale(0.7 * f);
			e.push(push.x, 0.45 * f, push.z);
			e.hurtMarked = true;
		});
		level.sendParticles(ParticleTypes.END_ROD, true, false, c.x, c.y + 0.3, c.z, 30, 0.3, 0.3, 0.3, 0.28);
		Fx.burst(level, ModParticles.STAR_SPARK, c.add(0, 0.4, 0), 50, 0.45);
		Fx.ring(level, ModParticles.RIFT, c.add(0, 0.2, 0), 0.6, 36, 0.55);
		level.sendParticles(ParticleTypes.EXPLOSION, true, false, c.x, c.y + 0.5, c.z, 2, 0.6, 0.3, 0.6, 0);
		level.playSound(null, c.x, c.y, c.z, ModSounds.STAR_IMPACT, SoundSource.PLAYERS, 2.2F, 0.85F + this.random.nextFloat() * 0.3F);
		this.discard();
	}

	@Override
	protected boolean canHitEntity(Entity e) {
		return super.canHitEntity(e) && !Fx.friendly(this.getOwner(), e) && !(this.getOwner() instanceof Enemy && e instanceof Enemy);
	}
}
