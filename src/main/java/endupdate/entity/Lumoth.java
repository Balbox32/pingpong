package endupdate.entity;

import endupdate.ModBlocks;
import endupdate.ModItems;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Moon-winged moth. Offer it a starbell and it shakes glowing dust from its wings. */
public class Lumoth extends PathfinderMob {
	private int dustCooldown;

	public Lumoth(EntityType<? extends Lumoth> type, Level level) {
		super(type, level);
		this.moveControl = new SkyCreature.GlideControl(this, 0.03, 12.0F);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder attributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new SkyCreature.DriftGoal(this, 9, 2, 9, 8));
	}

	@Override
	public void travel(Vec3 input) {
		this.travelFlying(input, 0.02F);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			if (this.random.nextInt(4) == 0) {
				this.level().addParticle(ModParticles.LUNE_PETAL, this.getRandomX(1.0), this.getY() + 0.2, this.getRandomZ(1.0), 0, -0.01, 0);
			}
			return;
		}
		if (this.dustCooldown > 0) {
			this.dustCooldown--;
		}
		if (this.tickCount % 15 == 0) {
			Player p = this.level().getNearestPlayer(this, 12);
			if (p != null && p.getMainHandItem().is(ModBlocks.STARBELL.asItem())) {
				this.getMoveControl().setWantedPosition(p.getX() + this.random.nextGaussian(), p.getEyeY() + 0.4, p.getZ() + this.random.nextGaussian(), 1.2);
			}
		}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(ModBlocks.STARBELL.asItem()) && this.dustCooldown == 0) {
			if (this.level() instanceof ServerLevel level) {
				stack.consume(1, player);
				this.dustCooldown = 600;
				this.spawnAtLocation(level, new ItemStack(ModItems.LUMOTH_DUST, 1 + this.random.nextInt(3)));
				level.sendParticles(ModParticles.STAR_SPARK, this.getX(), this.getY() + 0.4, this.getZ(), 25, 0.4, 0.3, 0.4, 0.05);
				this.playSound(ModSounds.LUMOTH, 1.0F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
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
		return ModSounds.LUMOTH;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SOFT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.LUMOTH;
	}

	@Override
	protected float getSoundVolume() {
		return 0.45F;
	}
}
