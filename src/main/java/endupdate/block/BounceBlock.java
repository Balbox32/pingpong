package endupdate.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Gloomcap flesh: springy, and it never hurts to land on. */
public class BounceBlock extends Block {
	public static final MapCodec<BounceBlock> CODEC = simpleCodec(BounceBlock::new);

	public BounceBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
		if (entity.isSuppressingBounce()) {
			super.fallOn(level, state, pos, entity, distance * 0.3);
		}
	}

	@Override
	public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
		Vec3 v = entity.getDeltaMovement();
		if (entity.isSuppressingBounce() || v.y > -0.2) {
			super.updateEntityMovementAfterFallOn(level, entity);
		} else {
			entity.setDeltaMovement(v.x, -v.y * (entity instanceof LivingEntity ? 0.95 : 0.7), v.z);
		}
	}
}
