package endupdate.entity;

import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A lantern with tentacles. Land on the bell and it bounces you onward. */
public class DriftJelly extends PathfinderMob {
	private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(DriftJelly.class, EntityDataSerializers.INT);

	public DriftJelly(EntityType<? extends DriftJelly> type, Level level) {
		super(type, level);
		this.moveControl = new SkyCreature.GlideControl(this, 0.006, 1.5F);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder attributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new SkyCreature.DriftGoal(this, 10, 3, 14, 40));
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
	public void travel(Vec3 input) {
		this.travelFlying(input, 0.02F);
	}

	@Override
	public void tick() {
		super.tick();
		AABB top = this.getBoundingBox().setMinY(this.getY() + 0.6).inflate(0.25, 0.3, 0.25);
		for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, top, x -> !(x instanceof DriftJelly))) {
			if (e.getDeltaMovement().y < -0.08 && !e.isShiftKeyDown()) {
				Vec3 v = e.getDeltaMovement();
				e.setDeltaMovement(v.x * 1.2, 1.15, v.z * 1.2);
				e.resetFallDistance();
				this.setDeltaMovement(this.getDeltaMovement().add(0, -0.25, 0));
				this.playSound(ModSounds.JELLY, 1.0F, 1.0F);
			}
		}
		if (this.level().isClientSide() && this.random.nextInt(12) == 0) {
			this.level().addParticle(ModParticles.REEF_BUBBLE, this.getRandomX(0.8), this.getY() - 0.6, this.getRandomZ(0.8), 0, 0.01, 0);
		}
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
		return ModSounds.JELLY;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 320;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.JELLY;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.JELLY;
	}

	@Override
	protected float getSoundVolume() {
		return 0.5F;
	}
}
