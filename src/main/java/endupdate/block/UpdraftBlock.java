package endupdate.block;

import com.mojang.serialization.MapCodec;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Step on it and the wind under the islands throws you into the sky, then sets you down gently. */
public class UpdraftBlock extends Block {
	public static final MapCodec<UpdraftBlock> CODEC = simpleCodec(UpdraftBlock::new);

	public UpdraftBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!entity.isSuppressingBounce() && !entity.isShiftKeyDown()) {
			Vec3 v = entity.getDeltaMovement();
			entity.setDeltaMovement(v.x * 1.5, 2.1, v.z * 1.5);
			entity.resetFallDistance();
			if (!level.isClientSide()) {
				level.playSound(null, pos, ModSounds.UPDRAFT, SoundSource.BLOCKS, 1.2F, 0.9F + level.random.nextFloat() * 0.2F);
				if (entity instanceof LivingEntity living) {
					living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false, true));
				}
			}
		}
		super.stepOn(level, pos, state, entity);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		for (int i = 0; i < 3; i++) {
			level.addParticle(ModParticles.UPDRAFT, pos.getX() + random.nextDouble(), pos.getY() + 1.0 + random.nextDouble() * 2.0, pos.getZ() + random.nextDouble(), 0.0, 0.25 + random.nextDouble() * 0.2, 0.0);
		}
	}
}
