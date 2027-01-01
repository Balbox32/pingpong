package endupdate.entity;

import endupdate.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Flight shared by everything that lives in the air between the islands. */
public final class SkyCreature {
	private SkyCreature() {
	}

	public static boolean canSpawn(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return pos.getY() > level.getMinY() + 20 && level.getBlockState(pos).isAir();
	}

	public static boolean onEndGround(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(ModBlocks.END_GROUND);
	}

	public static boolean hostileOnEndGround(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		if (level.getDifficulty() == Difficulty.PEACEFUL || !onEndGround(type, level, reason, pos, random)) {
			return false;
		}
		// Everything out here glows, so light will not keep numbers down. Each hunting ground holds a few, not a horde.
		return reason != EntitySpawnReason.NATURAL || random.nextInt(8) == 0
				&& level.getLevel().getEntitiesOfClass(Mob.class, new AABB(pos).inflate(44, 30, 44), m -> m.getType() == type).size() < 3;
	}

	/** Slow, banking flight: accelerate toward a point and turn to face the way we drift. */
	public static class GlideControl extends MoveControl {
		private final double accel;
		private final float turn;
		private int blocked;

		public GlideControl(Mob mob, double accel, float turn) {
			super(mob);
			this.accel = accel;
			this.turn = turn;
		}

		@Override
		public void tick() {
			if (this.operation != Operation.MOVE_TO) {
				return;
			}
			Vec3 to = new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ());
			double d = to.length();
			this.blocked = this.mob.horizontalCollision || this.mob.verticalCollision ? this.blocked + 1 : 0;
			if (d < 1.5 || this.blocked > 15) {
				this.operation = Operation.WAIT;
				this.blocked = 0;
				return;
			}
			this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(to.scale(this.accel * this.speedModifier / d)));
			Vec3 v = this.mob.getDeltaMovement();
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			this.mob.setYRot(Mth.approachDegrees(this.mob.getYRot(), yaw, this.turn));
			this.mob.yBodyRot = this.mob.getYRot();
			this.mob.setYHeadRot(this.mob.getYRot());
			this.mob.setXRot((float) Mth.clamp(-Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG, -35.0, 35.0));
		}

		public void rest() {
			this.operation = Operation.WAIT;
		}
	}

	/** Picks the next point to drift to, staying a comfortable height above whatever is below. */
	public static class DriftGoal extends Goal {
		private final Mob mob;
		private final int range;
		private final int low;
		private final int high;
		private final int pause;

		public DriftGoal(Mob mob, int range, int low, int high, int pause) {
			this.mob = mob;
			this.range = range;
			this.low = low;
			this.high = high;
			this.pause = pause;
			this.setFlags(java.util.EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return !this.mob.isVehicle() && !this.mob.getMoveControl().hasWanted() && this.mob.getRandom().nextInt(this.pause) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		@Override
		public void start() {
			RandomSource r = this.mob.getRandom();
			for (int i = 0; i < 8; i++) {
				double x = this.mob.getX() + (r.nextDouble() * 2 - 1) * this.range;
				double z = this.mob.getZ() + (r.nextDouble() * 2 - 1) * this.range;
				BlockPos p = BlockPos.containing(x, 0, z);
				if (!this.mob.level().hasChunkAt(p)) {
					continue;
				}
				int ground = this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
				double y = ground <= this.mob.level().getMinY() + 5 ? this.mob.getY() + r.nextDouble() * 6 - 3 : ground + this.low + r.nextDouble() * (this.high - this.low);
				y = Mth.clamp(y, this.mob.getY() - 10, this.mob.getY() + 10);
				if (this.mob.level().getBlockState(BlockPos.containing(x, y, z)).isAir()) {
					this.mob.getMoveControl().setWantedPosition(x, y, z, 1.0);
					return;
				}
			}
		}
	}
}
