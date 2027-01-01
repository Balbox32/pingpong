package endupdate.entity;

import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

/** Hunts the Inkfen. Each bite steals a little of your sight. */
public class Gloomstalker extends Monster {
	public Gloomstalker(EntityType<? extends Gloomstalker> type, Level level) {
		super(type, level);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36.0).add(Attributes.ARMOR, 2.0).add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.FOLLOW_RANGE, 28.0).add(Attributes.SAFE_FALL_DISTANCE, 14.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.5F));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.65));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
			this.playSound(ModSounds.STALKER, 1.0F, 1.5F);
		}
		return hit;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(4) == 0) {
			this.level().addParticle(ModParticles.INK_SPORE, this.getRandomX(0.7), this.getY() + 1.2, this.getRandomZ(0.7), 0, 0.02, 0);
		}
	}

	/** The glowing ground out here would otherwise count as too bright for monsters. */
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.STALKER;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 180;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.STALKER;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.STALKER;
	}
}
