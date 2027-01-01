package endupdate.world;

import endupdate.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;

/** A feature that is sculpted by a small program instead of a config file. */
public class SculptFeature extends Feature<NoneFeatureConfiguration> {
	@FunctionalInterface
	public interface Maker {
		boolean make(Sculpt s);
	}

	private final Maker maker;

	public SculptFeature(Maker maker) {
		super(NoneFeatureConfiguration.CODEC);
		this.maker = maker;
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		Sculpt s = new Sculpt(ctx.level(), ctx.origin(), ctx.random());
		return s.grounded() && this.maker.make(s);
	}

	/** Brush set. Coordinates are relative to the block above the ground. */
	public static final class Sculpt {
		public final WorldGenLevel level;
		public final BlockPos origin;
		public final RandomSource random;
		private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		Sculpt(WorldGenLevel level, BlockPos origin, RandomSource random) {
			this.level = level;
			this.origin = origin;
			this.random = random;
		}

		boolean grounded() {
			return this.level.getBlockState(this.origin.below()).is(ModBlocks.END_GROUND);
		}

		private boolean at(double x, double y, double z) {
			this.cursor.set(this.origin.getX() + Mth.floor(x + 0.5), this.origin.getY() + Mth.floor(y + 0.5), this.origin.getZ() + Mth.floor(z + 0.5));
			return Math.abs((this.cursor.getX() >> 4) - (this.origin.getX() >> 4)) <= 1 && Math.abs((this.cursor.getZ() >> 4) - (this.origin.getZ() >> 4)) <= 1
					&& this.cursor.getY() > this.level.getMinY() && this.cursor.getY() < this.level.getMaxY() - 1;
		}

		public BlockState get(double x, double y, double z) {
			return this.at(x, y, z) ? this.level.getBlockState(this.cursor) : net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState();
		}

		/** Places into air and plants only. */
		public boolean soft(double x, double y, double z, BlockState state) {
			if (!this.at(x, y, z)) {
				return false;
			}
			BlockState old = this.level.getBlockState(this.cursor);
			if (!old.isAir() && !old.canBeReplaced() && old.getCollisionShape(this.level, this.cursor) != net.minecraft.world.phys.shapes.Shapes.empty()) {
				return false;
			}
			this.level.setBlock(this.cursor, state, 2);
			return true;
		}

		/** Places through leaves, plants and loose ground as well. */
		public boolean hard(double x, double y, double z, BlockState state) {
			if (!this.at(x, y, z)) {
				return false;
			}
			BlockState old = this.level.getBlockState(this.cursor);
			if (old.isAir() || old.getBlock() instanceof LeavesBlock || old.canBeReplaced() || old.is(ModBlocks.END_GROUND) || old.getCollisionShape(this.level, this.cursor).isEmpty()) {
				this.level.setBlock(this.cursor, state, 2);
				return true;
			}
			return false;
		}

		public void ball(Vec3 c, double r, BlockState state) {
			int n = Mth.ceil(r);
			for (int x = -n; x <= n; x++) {
				for (int y = -n; y <= n; y++) {
					for (int z = -n; z <= n; z++) {
						if (x * x + y * y + z * z <= r * r + 0.3) {
							this.hard(c.x + x, c.y + y, c.z + z, state);
						}
					}
				}
			}
		}

		/** Puts a crystal cluster on any free face around a point. */
		public void cluster(double x, double y, double z, Block cluster) {
			if (!this.at(x, y, z) || !this.level.getBlockState(this.cursor).isAir()) {
				return;
			}
			BlockPos p = this.cursor.immutable();
			for (Direction d : Direction.values()) {
				BlockPos q = p.relative(d.getOpposite());
				if (this.level.getBlockState(q).isFaceSturdy(this.level, q, d)) {
					this.level.setBlock(p, cluster.defaultBlockState().setValue(AmethystClusterBlock.FACING, d), 2);
					return;
				}
			}
		}

		public float f() {
			return this.random.nextFloat();
		}

		public double range(double a, double b) {
			return a + this.random.nextDouble() * (b - a);
		}

		public int pick(int a, int b) {
			return a + this.random.nextInt(b - a + 1);
		}

		public Vec3 flat(double angle, double r) {
			return new Vec3(Math.cos(angle) * r, 0, Math.sin(angle) * r);
		}
	}
}
