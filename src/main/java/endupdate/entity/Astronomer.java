package endupdate.entity;

import endupdate.Fx;
import endupdate.ModEntities;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The Last Astronomer. Kept three moons in orbit for company, and will throw every one of them at you.
 *
 * <p>Three acts: it studies you, it calls for help, and then it puts out the sun.
 */
public class Astronomer extends Monster {
	public static final int IDLE = 0;
	public static final int VOLLEY = 1;
	public static final int STARFALL = 2;
	public static final int ORBIT = 3;
	public static final int GRAVITY = 4;
	public static final int ARRIVE = 5;

	private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Astronomer.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Astronomer.class, EntityDataSerializers.INT);

	private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.endupdate.astronomer"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_6);
	private BlockPos home;
	private int attackTick;
	private int cooldown = 50;
	private int last;
	private int musicTick;
	private double orbitAngle;

	/** Client side: how far the current pose has blended in, and the smoothed moon orbit. */
	public float pose;
	public float poseO;
	public float orbit;
	public float orbitO;
	public float spin;
	public float spinO;

	public Astronomer(EntityType<? extends Astronomer> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.xpReward = 400;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 420.0).add(Attributes.ARMOR, 10.0).add(Attributes.ARMOR_TOUGHNESS, 6.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0);
	}

	@Override
	protected void registerGoals() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, VoidSentinel.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ATTACK, IDLE);
		builder.define(ACT, 1);
	}

	public int getAttack() {
		return this.entityData.get(ATTACK);
	}

	public int getAct() {
		return this.entityData.get(ACT);
	}

	public void beginArrival(BlockPos altar) {
		this.home = altar;
		this.snapTo(altar.getX() + 0.5, altar.getY() + 2.0, altar.getZ() + 0.5, 0, 0);
		this.start(ARRIVE);
		this.setHealth(this.getMaxHealth());
	}

	private void start(int attack) {
		this.entityData.set(ATTACK, attack);
		this.attackTick = 0;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Act", this.getAct());
		if (this.home != null) {
			out.store("Home", BlockPos.CODEC, this.home);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		this.entityData.set(ACT, in.getIntOr("Act", 1));
		this.home = in.read("Home", BlockPos.CODEC).orElse(null);
	}

	// ------------------------------------------------------------ client poses
	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			int a = this.getAttack();
			this.poseO = this.pose;
			this.pose = Mth.approach(this.pose, a == IDLE ? 0 : 1, 0.12F);
			this.orbitO = this.orbit;
			this.orbit = Mth.lerp(0.15F, this.orbit, a == ORBIT ? 1.9F : a == ARRIVE ? 0.4F : 1.0F);
			this.spinO = this.spin;
			this.spin += a == ORBIT ? 0.42F : 0.035F + 0.02F * this.getAct();
			for (int i = 0; i < 2 + this.getAct(); i++) {
				this.level().addParticle(this.getAct() == 3 ? ModParticles.ECLIPSE_EMBER : ModParticles.STAR_SPARK, this.getRandomX(1.2), this.getY() + this.random.nextDouble() * 1.2, this.getRandomZ(1.2), 0, -0.05, 0);
			}
		}
	}

	@Override
	public void travel(Vec3 input) {
		this.travelFlying(input, 0.02F);
	}

	// ------------------------------------------------------------ the fight
	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.home == null) {
			this.home = this.blockPosition();
		}
		this.bar.setProgress(this.getHealth() / this.getMaxHealth());
		if (this.musicTick-- <= 0) {
			this.musicTick = 20 * 54;
			level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.BOSS_THEME, SoundSource.RECORDS, 5.0F, 1.0F);
		}
		int attack = this.getAttack();
		this.attackTick++;
		if (attack == ARRIVE) {
			this.setDeltaMovement(0, 0.055, 0);
			Fx.ring(level, ModParticles.STAR_SPARK, this.position().add(0, 0.5, 0), 3.0 - this.attackTick * 0.03, 10, -0.05);
			if (this.attackTick > 70) {
				Fx.ring(level, ModParticles.RIFT, this.position().add(0, 2, 0), 1, 70, 0.9);
				level.playSound(null, this.blockPosition(), ModSounds.NOVA, SoundSource.HOSTILE, 3.0F, 1.2F);
				this.start(IDLE);
			}
			return;
		}
		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive() || target.distanceToSqr(Vec3.atCenterOf(this.home)) > 70 * 70) {
			this.drift(Vec3.atBottomCenterOf(this.home).add(0, 6, 0), 0.03);
			if (attack != IDLE) {
				this.start(IDLE);
			}
			if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
				this.heal(4.0F);
			}
			return;
		}
		this.face(target);
		this.changeAct(level);
		switch (attack) {
			case VOLLEY -> this.volley(level, target);
			case STARFALL -> this.starfall(level, target);
			case ORBIT -> this.orbitSlam(level, target);
			case GRAVITY -> this.gravity(level, target);
			default -> {
				this.orbitAngle += 0.02;
				double r = 9.0;
				Vec3 want = target.position().add(Math.cos(this.orbitAngle) * r, 3.2 + Math.sin(this.tickCount * 0.05), Math.sin(this.orbitAngle) * r);
				this.drift(want, 0.045);
				if (--this.cooldown <= 0) {
					int next;
					do {
						next = 1 + this.random.nextInt(4);
					} while (next == this.last);
					this.last = next;
					this.start(next);
					this.playSound(ModSounds.ASTRONOMER_VOICE, 2.5F, 0.85F + this.random.nextFloat() * 0.3F);
				}
			}
		}
	}

	private void changeAct(ServerLevel level) {
		float h = this.getHealth() / this.getMaxHealth();
		int act = h > 0.66F ? 1 : h > 0.33F ? 2 : 3;
		if (act <= this.getAct()) {
			return;
		}
		this.entityData.set(ACT, act);
		this.start(IDLE);
		this.cooldown = 40;
		level.playSound(null, this.blockPosition(), ModSounds.ASTRONOMER_DEATH, SoundSource.HOSTILE, 3.0F, 1.4F);
		for (int i = 0; i < 3; i++) {
			Fx.ring(level, act == 3 ? ModParticles.ECLIPSE_EMBER : ModParticles.STAR_SPARK, this.position().add(0, 1 + i, 0), 1.5, 50, 0.7 - i * 0.12);
		}
		Fx.area(level, this.position(), 7, e -> e instanceof Player, e -> {
			Vec3 p = e.position().subtract(this.position()).normalize();
			e.push(p.x * 1.3, 0.5, p.z * 1.3);
			e.hurtMarked = true;
		});
		if (act == 2) {
			this.bar.setColor(BossEvent.BossBarColor.PINK);
		} else {
			this.bar.setColor(BossEvent.BossBarColor.YELLOW);
			this.bar.setDarkenScreen(true);
		}
		for (int i = 0; i < 2; i++) {
			VoidSentinel s = ModEntities.VOID_SENTINEL.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (s != null) {
				double a = i * Math.PI + this.random.nextDouble();
				Vec3 p = Vec3.atBottomCenterOf(this.home).add(Math.cos(a) * 6, 1.5, Math.sin(a) * 6);
				s.snapTo(p.x, p.y, p.z, 0, 0);
				s.setTarget(this.getTarget());
				level.addFreshEntity(s);
				Fx.burst(level, ModParticles.RIFT, p.add(0, 1, 0), 40, 0.2);
			}
		}
	}

	private float rage() {
		return this.getAct() == 3 ? 0.6F : this.getAct() == 2 ? 0.8F : 1.0F;
	}

	private void finish(int rest) {
		this.start(IDLE);
		this.cooldown = (int) (rest * this.rage());
	}

	private void volley(ServerLevel level, LivingEntity target) {
		this.drift(this.position(), 0.01);
		int every = this.getAct() == 3 ? 7 : 11;
		if (this.attackTick >= 18 && (this.attackTick - 18) % every == 0) {
			this.playSound(ModSounds.PRISM_SHOT, 2.0F, 0.6F + this.attackTick * 0.005F);
			Vec3 from = this.position().add(0, 3.0, 0);
			Vec3 dir = target.getBoundingBox().getCenter().subtract(from).normalize();
			int wings = 2 + this.getAct();
			for (int i = -wings; i <= wings; i++) {
				StarBolt.shoot(level, this, from, dir.yRot(i * 0.17F).scale(0.8), 6.0F, Math.floorMod(i, 3), i == 0);
			}
		}
		if (this.attackTick > 62) {
			this.finish(45);
		}
	}

	private void starfall(ServerLevel level, LivingEntity target) {
		this.drift(target.position().add(0, 8, 0), 0.02);
		int count = 6 + this.getAct() * 4;
		if (this.attackTick > 15 && this.attackTick % 4 == 0 && this.attackTick / 4 - 3 <= count) {
			boolean aimed = this.attackTick % 12 == 0;
			double a = this.random.nextDouble() * Math.PI * 2;
			double r = aimed ? 0 : 2 + this.random.nextDouble() * 9;
			Vec3 p = target.position().add(target.getKnownMovement().multiply(8, 0, 8)).add(Math.cos(a) * r, 0, Math.sin(a) * r);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(p.x), Mth.floor(p.z));
			double ground = y < this.home.getY() - 8 || y > target.getY() + 6 ? target.getY() : y;
			Vec3 at = new Vec3(p.x, ground, p.z);
			Fx.ring(level, ModParticles.RIFT, at.add(0, 0.15, 0), 2.6, 22, -0.06);
			level.playSound(null, at.x, at.y, at.z, ModSounds.STAR_CALL, SoundSource.HOSTILE, 1.0F, 1.1F + this.random.nextFloat() * 0.3F);
			FallingStar.call(level, this, at, 30, 1.25, 13.0F, 4);
		}
		if (this.attackTick > 20 + count * 4) {
			this.finish(50);
		}
	}

	private void orbitSlam(ServerLevel level, LivingEntity target) {
		if (this.attackTick < 20) {
			this.drift(this.position(), 0.01);
		} else {
			this.drift(target.position().add(0, 0.6, 0), 0.05 + 0.012 * this.getAct());
			double reach = 5.6;
			Fx.area(level, this.position().add(0, 2, 0), reach, e -> !(e instanceof Monster) && e.isAlive(), e -> {
				if (this.attackTick % 10 == 0) {
					e.hurtServer(level, this.damageSources().mobAttack(this), 9.0F);
					Vec3 p = e.position().subtract(this.position()).normalize();
					e.push(p.x * 0.8, 0.35, p.z * 0.8);
					e.hurtMarked = true;
				}
			});
			if (this.attackTick % 6 == 0) {
				this.playSound(ModSounds.RING_THROW, 1.6F, 0.6F);
				Fx.ring(level, ModParticles.STAR_SPARK, this.position().add(0, 2, 0), 4.6, 24, 0.05);
			}
		}
		if (this.attackTick > 100) {
			this.finish(55);
		}
	}

	private void gravity(ServerLevel level, LivingEntity target) {
		this.drift(target.position().add(0, 7, 0), 0.02);
		if (this.attackTick == 22) {
			Vec3 at = target.position().add(target.getKnownMovement().multiply(10, 0, 10)).add(0, 2.4, 0);
			BlackHole.open(level, this, at, this.getAct() == 3 ? 1.9F : 1.3F, 85, 4.0F, 14.0F);
		}
		if (this.getAct() >= 2 && this.attackTick > 40 && this.attackTick % 14 == 0) {
			Vec3 from = this.position().add(0, 3.0, 0);
			StarBolt.shoot(level, this, from, target.getEyePosition().subtract(from).normalize().scale(0.7), 6.0F, 1, true);
			this.playSound(ModSounds.PRISM_SHOT, 1.6F, 0.9F);
		}
		if (this.attackTick > 105) {
			this.finish(40);
		}
	}

	private void drift(Vec3 to, double accel) {
		Vec3 d = to.subtract(this.position());
		double l = d.length();
		if (l > 0.4) {
			this.setDeltaMovement(this.getDeltaMovement().add(d.scale(Math.min(accel, l * 0.02) / l)));
		}
	}

	private void face(LivingEntity t) {
		float yaw = (float) (Mth.atan2(t.getZ() - this.getZ(), t.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
		this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 7.0F));
		this.yBodyRot = this.getYRot();
		this.setYHeadRot(this.getYRot());
		this.getLookControl().setLookAt(t, 20.0F, 30.0F);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.getAttack() == ARRIVE && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		// No single blow may skip an act, so even the Last Eclipse has to be swung more than once.
		float cap = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : Math.min(amount, this.getMaxHealth() * 0.12F);
		return super.hurtServer(level, source, cap);
	}

	// ------------------------------------------------------------ the end of the end
	@Override
	protected void tickDeath() {
		this.deathTime++;
		this.setDeltaMovement(0, 0.03, 0);
		this.setPos(this.getX(), this.getY() + 0.03, this.getZ());
		if (this.level() instanceof ServerLevel level) {
			Vec3 c = this.position().add(0, 2.4, 0);
			if (this.deathTime == 1) {
				level.playSound(null, this.blockPosition(), ModSounds.ASTRONOMER_DEATH, SoundSource.HOSTILE, 4.0F, 0.8F);
			}
			if (this.deathTime % 8 == 0) {
				Fx.ring(level, this.deathTime % 16 == 0 ? ModParticles.ECLIPSE_EMBER : ModParticles.STAR_SPARK, c, 6.0 - this.deathTime * 0.05, 40, -0.25);
			}
			if (this.deathTime >= 90) {
				Fx.burst(level, ModParticles.STAR_SPARK, c, 260, 0.9);
				Fx.burst(level, ModParticles.ECLIPSE_EMBER, c, 160, 0.7);
				for (int i = 0; i < 4; i++) {
					Fx.ring(level, ModParticles.RIFT, c.add(0, i * 0.6 - 1, 0), 0.5, 80, 1.3 - i * 0.2);
				}
				level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, false, c.x, c.y, c.z, 2, 1, 1, 1, 0);
				level.playSound(null, this.blockPosition(), ModSounds.NOVA, SoundSource.HOSTILE, 5.0F, 0.7F);
				this.remove(RemovalReason.KILLED);
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer p) {
		super.startSeenByPlayer(p);
		this.bar.addPlayer(p);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer p) {
		super.stopSeenByPlayer(p);
		this.bar.removePlayer(p);
	}

	@Override
	public boolean removeWhenFarAway(double d) {
		return false;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	public boolean canUsePortal(boolean b) {
		return false;
	}

	@Override
	public boolean causeFallDamage(double distance, float mult, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean ground, BlockState state, BlockPos pos) {
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.ASTRONOMER_VOICE;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 260;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.ASTRONOMER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.ASTRONOMER_HURT;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}
}
