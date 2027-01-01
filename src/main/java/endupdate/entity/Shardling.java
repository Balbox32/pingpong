package endupdate.entity;

import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A crystal outcrop with legs and a temper. Shoots light from range, skitters in close. */
public class Shardling extends Monster {
	private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Shardling.class, EntityDataSerializers.INT);
	private int shootCooldown = 40;

	public Shardling(EntityType<? extends Shardling> type, Level level) {
		super(type, level);
		this.xpReward = 7;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.ARMOR, 8.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(COLOR, 0);
	}

	public int getColor() {
		return this.entityData.get(COLOR);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data) {
		this.entityData.set(COLOR, this.random.nextInt(3));
		return super.finalizeSpawn(level, difficulty, reason, data);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Color", this.getColor());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		this.entityData.set(COLOR, in.getIntOr("Color", 0));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		LivingEntity target = this.getTarget();
		if (--this.shootCooldown <= 0 && target != null && target.isAlive() && this.hasLineOfSight(target)) {
			double d = this.distanceTo(target);
			if (d > 4.5 && d < 18) {
				this.shootCooldown = 55 + this.random.nextInt(30);
				this.playSound(ModSounds.PRISM_SHOT, 0.9F, 1.3F);
				Vec3 from = this.position().add(0, 1.3, 0);
				Vec3 dir = target.getEyePosition().subtract(from).normalize();
				for (int i = -1; i <= 1; i++) {
					StarBolt.shoot(level, this, from, dir.yRot(i * 0.16F).scale(0.75), 4.0F, this.getColor(), false);
				}
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(6) == 0) {
			this.level().addParticle(ModParticles.PRISM_GLINT, this.getRandomX(0.7), this.getRandomY() + 0.4, this.getRandomZ(0.7), 0, 0.01, 0);
		}
	}

	/** The glowing ground out here would otherwise count as too bright for monsters. */
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.SHARD;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SHARD;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.SHARD;
	}
}
