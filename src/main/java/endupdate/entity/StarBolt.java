package endupdate.entity;

import endupdate.Fx;
import endupdate.ModEntities;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A splinter of colored light. Used by sentinels, shardlings, the boss and the Prism Bow. */
public class StarBolt extends Projectile {
	private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(StarBolt.class, EntityDataSerializers.INT);
	private float damage = 5.0F;
	private boolean homing;
	private LivingEntity prey;

	public StarBolt(EntityType<? extends StarBolt> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static StarBolt shoot(ServerLevel level, LivingEntity owner, Vec3 from, Vec3 velocity, float damage, int color, boolean homing) {
		StarBolt b = new StarBolt(ModEntities.STAR_BOLT, level);
		b.setOwner(owner);
		b.setPos(from);
		b.setDeltaMovement(velocity);
		b.damage = damage;
		b.homing = homing;
		b.entityData.set(COLOR, color);
		b.updateRotation();
		level.addFreshEntity(b);
		return b;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(COLOR, 0);
	}

	public int getColor() {
		return this.entityData.get(COLOR);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			if (this.tickCount > 100) {
				this.discard();
				return;
			}
			if (this.homing && this.tickCount > 2) {
				this.steer();
			}
		}
		HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
		Vec3 v = this.getDeltaMovement();
		if (hit.getType() != HitResult.Type.MISS) {
			this.setPos(hit.getLocation());
			this.hitTargetOrDeflectSelf(hit);
			if (this.isRemoved()) {
				return;
			}
		} else {
			this.setPos(this.position().add(v));
		}
		this.updateRotation();
		if (this.level().isClientSide()) {
			for (int i = 0; i < 2; i++) {
				this.level().addParticle(ModParticles.PRISM_GLINT, this.getX() - v.x * i * 0.5, this.getY() + 0.2 - v.y * i * 0.5, this.getZ() - v.z * i * 0.5, 0, 0, 0);
			}
		}
	}

	private void steer() {
		if (this.prey == null || !this.prey.isAlive()) {
			double best = 20 * 20;
			Vec3 dir = this.getDeltaMovement().normalize();
			for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(20), x -> x.isAlive() && !Fx.friendly(this.getOwner(), x) && (x instanceof Enemy || this.getOwner() instanceof Enemy && x instanceof Player))) {
				Vec3 to = e.getBoundingBox().getCenter().subtract(this.position());
				if (to.normalize().dot(dir) > 0.35 && to.lengthSqr() < best) {
					best = to.lengthSqr();
					this.prey = e;
				}
			}
		}
		if (this.prey != null) {
			double speed = this.getDeltaMovement().length();
			Vec3 want = this.prey.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(speed);
			this.setDeltaMovement(this.getDeltaMovement().lerp(want, 0.28).normalize().scale(speed));
			this.hurtMarked = true;
		}
	}

	@Override
	protected boolean canHitEntity(Entity e) {
		return super.canHitEntity(e) && !Fx.friendly(this.getOwner(), e) && !(this.getOwner() instanceof Enemy && e instanceof Enemy);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		if (this.level() instanceof ServerLevel level) {
			Entity owner = this.getOwner();
			hit.getEntity().invulnerableTime = 0;
			hit.getEntity().hurtServer(level, this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), this.damage);
			this.pop(level);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);
		if (this.level() instanceof ServerLevel level) {
			this.pop(level);
		}
	}

	private void pop(ServerLevel level) {
		Fx.burst(level, ModParticles.PRISM_GLINT, this.position(), 10, 0.15);
		this.playSound(ModSounds.SHARD, 0.5F, 1.6F);
		this.discard();
	}
}
