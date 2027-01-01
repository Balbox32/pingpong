package endupdate.world;

import endupdate.ModBlocks;
import endupdate.world.SculptFeature.Sculpt;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Leaning crystal spires. */
final class Crystals {
	private static final Block[] PRISM = {ModBlocks.AZURE_PRISM, ModBlocks.VIOLET_PRISM, ModBlocks.ROSE_PRISM};
	private static final Block[] PRISM_CLUSTER = {ModBlocks.AZURE_CLUSTER, ModBlocks.VIOLET_CLUSTER, ModBlocks.ROSE_CLUSTER};

	private Crystals() {
	}

	/** One faceted spike. {@code tone} picks the block for a height fraction. */
	private static void spike(Sculpt s, Vec3 from, Vec3 dir, double len, double r, java.util.function.DoubleFunction<BlockState> tone, java.util.function.DoubleFunction<Block> cluster) {
		Vec3 d = dir.normalize();
		Vec3 u = d.cross(Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
		Vec3 v = d.cross(u);
		double twist = s.range(0, Math.PI);
		int n = Mth.ceil(r + len) + 1;
		int ry = Mth.ceil(len) + 2;
		int rx = Mth.ceil(Math.max(Math.abs(d.x), Math.abs(d.z)) * len + r) + 1;
		for (int y = -5; y <= ry; y++) {
			for (int x = -rx; x <= rx; x++) {
				for (int z = -rx; z <= rx; z++) {
					Vec3 q = new Vec3(x, y, z);
					double t = q.dot(d);
					if (t < -5 || t > len) {
						continue;
					}
					double a = q.dot(u);
					double b = q.dot(v);
					double ang = Math.atan2(b, a) + twist;
					double facet = Math.cos(Math.PI / 6) / Math.cos(Math.floorMod((long) (ang * 1000), 1047L) / 1000.0 - Math.PI / 6);
					double k = t / len;
					double rr = r * facet * (k < 0.62 ? 1.0 - k * 0.18 : (1 - k) / 0.38 * 0.89);
					double dist = Math.sqrt(a * a + b * b);
					if (dist <= rr + 0.12) {
						s.hard(from.x + x, from.y + y, from.z + z, tone.apply(Mth.clamp(k + s.range(-0.07, 0.07), 0, 1)));
					}
				}
			}
		}
		for (int i = 0; i < len * r * 0.8; i++) {
			double k = s.range(0, 0.85);
			double ang = s.range(0, Math.PI * 2);
			Vec3 q = from.add(d.scale(k * len)).add(u.scale(Math.cos(ang) * (r + 1))).add(v.scale(Math.sin(ang) * (r + 1)));
			s.cluster(q.x, q.y, q.z, cluster.apply(k));
		}
	}

	static boolean amberSpire(Sculpt s) {
		int n = s.pick(3, 6);
		double a = s.range(0, Math.PI * 2);
		for (int i = 0; i < n; i++) {
			double b = a + i * Math.PI * 2 / n + s.range(-0.4, 0.4);
			double len = i == 0 ? s.range(9, 17) : s.range(4, 8);
			double lean = i == 0 ? s.range(0, 0.25) : s.range(0.35, 0.8);
			Vec3 dir = new Vec3(Math.cos(b) * lean, 1, Math.sin(b) * lean);
			spike(s, i == 0 ? Vec3.ZERO : s.flat(b, s.range(1.5, 2.8)), dir, len, i == 0 ? s.range(1.5, 2.3) : s.range(0.9, 1.4),
					k -> (k < 0.12 && s.f() < 0.5F ? ModBlocks.SUNAMBER_ORE : ModBlocks.AMBER_CRYSTAL).defaultBlockState(), k -> ModBlocks.AMBER_CLUSTER);
		}
		return true;
	}

	static boolean prismSpire(Sculpt s) {
		return prism(s, s.range(9, 18), s.range(1.6, 2.4), s.pick(2, 4));
	}

	static boolean greatPrismSpire(Sculpt s) {
		return prism(s, s.range(28, 44), s.range(3.6, 5.0), s.pick(5, 8));
	}

	private static boolean prism(Sculpt s, double main, double r, int side) {
		int shift = s.random.nextInt(3);
		double a = s.range(0, Math.PI * 2);
		for (int i = 0; i <= side; i++) {
			double b = a + i * 2.1 + s.range(-0.3, 0.3);
			double f = i == 0 ? 1 : s.range(0.25, 0.6);
			double lean = i == 0 ? s.range(0, 0.16) : s.range(0.25, 0.7);
			int k0 = shift + (i % 3 == 2 ? 1 : 0);
			spike(s, i == 0 ? Vec3.ZERO : s.flat(b, r * s.range(0.9, 1.6)), new Vec3(Math.cos(b) * lean, 1, Math.sin(b) * lean), main * f, Math.max(0.9, r * (i == 0 ? 1 : s.range(0.35, 0.6))),
					k -> PRISM[(k0 + (int) Math.min(2, k * 3)) % 3].defaultBlockState(), k -> PRISM_CLUSTER[(k0 + (int) Math.min(2, k * 3)) % 3]);
		}
		return true;
	}

	/** Loose clusters growing out of the ground, colored for the biome they are in. */
	static boolean scatter(Sculpt s) {
		boolean amber = s.get(0, -1, 0).is(ModBlocks.AMBER_TURF);
		for (int i = 0; i < 14; i++) {
			int x = s.pick(-4, 4);
			int z = s.pick(-4, 4);
			for (int y = 3; y >= -3; y--) {
				if (s.get(x, y, z).isAir() && !s.get(x, y - 1, z).isAir()) {
					s.cluster(x, y, z, amber ? ModBlocks.AMBER_CLUSTER : PRISM_CLUSTER[s.random.nextInt(3)]);
					break;
				}
			}
		}
		return true;
	}
}
