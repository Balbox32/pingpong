package endupdate.entity;

import endupdate.ModItems;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A manta of the upper air. Feed it sunamber until it trusts you, then fly. */
public class Skyray extends TamableAnimal {
	public Skyray(EntityType<? extends Skyray> type, Level level) {
		super(type, level);
		this.moveControl = new SkyCreature.GlideControl(this, 0.018, 4.0F);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder attributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 50.0).add(Attributes.ARMOR, 4.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(3, new SkyCreature.DriftGoal(this, 28, 6, 22, 15));
	}

	@Override
	public void travel(Vec3 input) {
		this.travelFlying(input, this.getControllingPassenger() != null ? 0.11F : 0.02F);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			double s = this.getDeltaMovement().horizontalDistance();
			if (this.random.nextFloat() < 0.15F + s) {
				double side = this.random.nextBoolean() ? 2.3 : -2.3;
				float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
				this.level().addParticle(ModParticles.STAR_SPARK, this.getX() + Mth.cos(yaw) * side, this.getY() + 0.5, this.getZ() + Mth.sin(yaw) * side, 0, -0.01, 0);
			}
		} else {
			// Call a tamed ray: it comes to an owner who holds sunamber.
			if (this.tickCount % 20 == 0 && !this.isVehicle() && this.isTame() && this.getOwner() instanceof Player p && p.distanceToSqr(this) < 48 * 48 && this.isFood(p.getMainHandItem())) {
				this.getMoveControl().setWantedPosition(p.getX(), p.getY() + 1.5, p.getZ(), 1.8);
			} else if (this.tickCount % 20 == 0 && !this.isVehicle() && !this.isTame()) {
				Player p = this.level().getNearestPlayer(this, 14);
				if (p != null && this.isFood(p.getMainHandItem())) {
					this.getMoveControl().setWantedPosition(p.getX(), p.getY() + 1.2, p.getZ(), 1.3);
				}
			}
		}
	}

	// ------------------------------------------------------------ riding
	@Override
	public LivingEntity getControllingPassenger() {
		return this.isTame() && this.getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger();
	}

	@Override
	protected void tickRidden(Player player, Vec3 input) {
		super.tickRidden(player, input);
		this.setRot(Mth.approachDegrees(this.getYRot(), player.getYRot(), 9.0F), Mth.approachDegrees(this.getXRot(), player.getXRot() * 0.6F, 5.0F));
		this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
		player.resetFallDistance();
	}

	@Override
	protected Vec3 getRiddenInput(Player player, Vec3 input) {
		float forward = player.zza;
		float up = 0;
		float ahead = 0;
		if (forward != 0) {
			float pitch = player.getXRot() * Mth.DEG_TO_RAD;
			ahead = Mth.cos(pitch);
			up = -Mth.sin(pitch);
			if (forward < 0) {
				ahead *= -0.4F;
				up *= -0.4F;
			}
		}
		if (player.isJumping()) {
			up += 0.6F;
		}
		return new Vec3(player.xxa * 0.5, up, ahead);
	}

	@Override
	protected float getRiddenSpeed(Player player) {
		return 0.3F;
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (passenger instanceof Player p && !this.level().isClientSide()) {
			p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, true));
		}
	}

	@Override
	public boolean isFlyingVehicle() {
		return !this.isInWater();
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.isFood(stack) && (!this.isTame() || this.getHealth() < this.getMaxHealth())) {
			if (this.level() instanceof ServerLevel level) {
				stack.consume(1, player);
				this.heal(8.0F);
				this.playSound(ModSounds.SKYRAY_SONG, 1.0F, 1.3F);
				if (!this.isTame()) {
					if (this.random.nextInt(3) == 0) {
						this.tame(player);
						this.setPersistenceRequired();
						level.broadcastEntityEvent(this, (byte) 7);
						player.displayClientMessage(Component.translatable("message.endupdate.ray_tamed"), true);
					} else {
						level.broadcastEntityEvent(this, (byte) 6);
					}
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isTame() && !this.isVehicle() && !player.isSecondaryUseActive()) {
			if (!this.level().isClientSide()) {
				player.startRiding(this);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModItems.SUNAMBER);
	}

	@Override
	public boolean canFallInLove() {
		return false;
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
		return null;
	}

	@Override
	public boolean causeFallDamage(double distance, float mult, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean ground, BlockState state, BlockPos pos) {
	}

	@Override
	public boolean removeWhenFarAway(double d) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.SKYRAY_SONG;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SOFT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.SKYRAY_SONG;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
