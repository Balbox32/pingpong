package endupdate.entity;

import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

/** Armor the astronomers left standing guard. Nobody told it they were gone. */
public class VoidSentinel extends Monster {
	private int boltCooldown = 60;

	public VoidSentinel(EntityType<? extends VoidSentinel> type, Level level) {
		super(type, level);
		this.xpReward = 20;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.ARMOR, 12.0).add(Attributes.ARMOR_TOUGHNESS, 4.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.FOLLOW_RANGE, 26.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 14.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Astronomer.class, VoidSentinel.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		LivingEntity target = this.getTarget();
		if (--this.boltCooldown <= 0 && target != null && target.isAlive() && this.hasLineOfSight(target)) {
			double d = this.distanceTo(target);
			if (d > 5 && d < 24) {
				this.boltCooldown = 70;
				this.swing(InteractionHand.MAIN_HAND);
				this.playSound(ModSounds.PRISM_SHOT, 1.0F, 0.7F);
				Vec3 from = this.getEyePosition();
				Vec3 dir = target.getBoundingBox().getCenter().subtract(from).normalize();
				for (int i = -2; i <= 2; i++) {
					StarBolt.shoot(level, this, from, dir.yRot(i * 0.1F).scale(0.95), 5.0F, 3, false);
				}
			}
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		this.playSound(ModSounds.RING_THROW, 1.0F, 0.7F);
		return super.doHurtTarget(level, target);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.onGround() && this.getDeltaMovement().y < 0) {
			this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.7, 1));
		}
		if (this.level().isClientSide() && this.random.nextInt(3) == 0) {
			this.level().addParticle(ModParticles.STAR_SPARK, this.getRandomX(0.6), this.getY() + 0.2, this.getRandomZ(0.6), 0, -0.02, 0);
		}
	}

	@Override
	public boolean causeFallDamage(double distance, float mult, DamageSource source) {
		return false;
	}

	/** The glowing ground out here would otherwise count as too bright for monsters. */
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.SENTINEL;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 220;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SENTINEL;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.SENTINEL;
	}
}
