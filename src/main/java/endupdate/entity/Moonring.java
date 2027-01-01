package endupdate.entity;

import endupdate.Fx;
import endupdate.ModEntities;
import endupdate.ModParticles;
import endupdate.ModSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The thrown Moonring: cuts through everything, rings off walls, and always comes home. */
public class Moonring extends Projectile {
	private final Map<Integer, Integer> struck = new HashMap<>();
	private float damage = 11.0F;

	public Moonring(EntityType<? extends Moonring> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static void launch(ServerLevel level, Player owner, float damage) {
		Moonring m = new Moonring(ModEntities.MOONRING, level);
		m.setOwner(owner);
		m.damage = damage;
		m.setPos(owner.getEyePosition().add(owner.getLookAngle().scale(0.8)).add(0, -0.3, 0));
		m.setDeltaMovement(owner.getLookAngle().scale(1.45));
		level.addFreshEntity(m);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	public void tick() {
		super.tick();
		Vec3 v = this.getDeltaMovement();
		if (this.level() instanceof ServerLevel level) {
			Entity owner = this.getOwner();
			if (owner == null || !owner.isAlive() || this.tickCount > 120) {
				this.discard();
				return;
			}
			if (this.tickCount > 16) {
				Vec3 home = owner.getEyePosition().add(0, -0.4, 0).subtract(this.position());
				if (home.length() < 1.6) {
					this.playSound(ModSounds.RING_THROW, 0.7F, 1.6F);
					this.discard();
					return;
				}
				v = v.scale(0.82).add(home.normalize().scale(0.34));
			} else {
				BlockHitResult hit = level.clip(new ClipContext(this.position(), this.position().add(v), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
				if (hit.getType() != HitResult.Type.MISS) {
					Direction.Axis axis = hit.getDirection().getAxis();
					v = axis == Direction.Axis.X ? new Vec3(-v.x, v.y, v.z) : axis == Direction.Axis.Y ? new Vec3(v.x, -v.y, v.z) : new Vec3(v.x, v.y, -v.z);
					this.struck.clear();
					this.playSound(ModSounds.SHARD, 1.0F, 1.3F);
					Fx.burst(level, ModParticles.STAR_SPARK, hit.getLocation(), 8, 0.2);
				}
			}
			this.setDeltaMovement(v);
			this.hurtMarked = true;
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.9).expandTowards(v), x -> x.isAlive() && !Fx.friendly(owner, x))) {
				if (this.tickCount - this.struck.getOrDefault(e.getId(), -100) > 8) {
					this.struck.put(e.getId(), this.tickCount);
					e.invulnerableTime = 0;
					e.hurtServer(level, this.damageSources().thrown(this, owner), this.damage);
					Fx.burst(level, ModParticles.STAR_SPARK, e.getBoundingBox().getCenter(), 9, 0.25);
				}
			}
		} else {
			this.level().addParticle(ModParticles.STAR_SPARK, this.getX(), this.getY() + 0.1, this.getZ(), 0, 0, 0);
		}
		this.setPos(this.position().add(v));
	}
}
