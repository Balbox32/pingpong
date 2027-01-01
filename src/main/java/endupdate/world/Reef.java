package endupdate.world;

import endupdate.ModBlocks;
import endupdate.world.SculptFeature.Sculpt;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Coral that never needed water. */
final class Reef {
	private static final Block[] CORAL = {ModBlocks.ROSE_CORAL_BLOCK, ModBlocks.AZURE_CORAL_BLOCK, ModBlocks.CITRINE_CORAL_BLOCK};
	private static final Block[] FAN = {ModBlocks.ROSE_CORAL_FAN, ModBlocks.AZURE_CORAL_FAN, ModBlocks.CITRINE_CORAL_FAN};

	private Reef() {
	}

	static boolean coral(Sculpt s) {
		int c = s.random.nextInt(3);
		BlockState b = CORAL[c].defaultBlockState();
		BlockState tip = CORAL[(c + 1 + s.random.nextInt(2)) % 3].defaultBlockState();
		switch (s.random.nextInt(5)) {
			case 0 -> branch(s, new Vec3(0, -1, 0), new Vec3(s.range(-0.2, 0.2), 1, s.range(-0.2, 0.2)), s.range(5, 9), s.range(1.0, 1.7), 3, b, tip);
			case 1 -> { // brain dome with a groove
				double r = s.range(2.4, 5.5);
				int n = Mth.ceil(r);
				double w = s.range(0, 6);
				for (int x = -n; x <= n; x++) {
					for (int y = -2; y <= n; y++) {
						for (int z = -n; z <= n; z++) {
							double d = Math.sqrt(x * x + y * y * 1.7 + z * z);
							double groove = Math.abs(Math.sin(Math.atan2(z, x) * 2.5 + y * 0.35 + w)) < 0.22 ? 0.9 : 0;
							if (d <= r - groove) {
								s.hard(x, y, z, groove > 0 ? tip : b);
							}
						}
					}
				}
			}
			case 2 -> { // stacked tables
				int tiers = s.pick(2, 4);
				double y = 0;
				double r = s.range(4, 6.5);
				Vec3 off = Vec3.ZERO;
				for (int t = 0; t < tiers; t++) {
					double rise = s.range(2, 4);
					for (double q = -1; q <= rise; q++) {
						s.ball(off.add(0, y + q, 0), 0.9, b);
					}
					y += rise;
					int n = Mth.ceil(r);
					double w = s.range(0, 6);
					for (int x = -n; x <= n; x++) {
						for (int z = -n; z <= n; z++) {
							double d = Math.sqrt(x * x + z * z) / (r * (1 + 0.12 * Math.sin(Math.atan2(z, x) * 5 + w)));
							if (d <= 1) {
								s.hard(off.x + x, y + (d > 0.8 ? 1 : 0), off.z + z, d > 0.8 ? tip : b);
							}
						}
					}
					off = off.add(s.flat(s.range(0, 6.3), r * 0.35));
					r *= 0.68;
				}
			}
			case 3 -> { // organ pipes
				int tubes = s.pick(5, 10);
				for (int t = 0; t < tubes; t++) {
					Vec3 p = s.flat(t * 2.4, Math.sqrt(t) * 1.7);
					int h = s.pick(3, 11) - (int) (Math.sqrt(t));
					for (int y = -2; y <= h; y++) {
						for (int k = 0; k < 5; k++) {
							double x = p.x + (k == 1 ? 1 : k == 2 ? -1 : 0);
							double z = p.z + (k == 3 ? 1 : k == 4 ? -1 : 0);
							if (k > 0 || y < h - 1) {
								s.hard(x, y, z, y >= h - 1 ? tip : b);
							}
						}
					}
				}
			}
			default -> { // upright sea fan
				double yaw = s.range(0, Math.PI);
				double r = s.range(5, 9);
				for (double a = -r; a <= r; a++) {
					for (int y = -1; y <= r * 1.5; y++) {
						double d = Math.sqrt(a * a + (y - r * 0.55) * (y - r * 0.55) * 0.8);
						double rib = Math.abs(Math.sin(Math.atan2(a, y + 2) * 9));
						if (d <= r && (rib < 0.55 || d > r - 1.2 || y < 2 && Math.abs(a) < 2)) {
							s.hard(Math.cos(yaw) * a, y, Math.sin(yaw) * a, d > r - 1.2 ? tip : b);
						}
					}
				}
			}
		}
		fans(s, 9, 22);
		return true;
	}

	private static void branch(Sculpt s, Vec3 p, Vec3 dir, double len, double r, int depth, BlockState b, BlockState tip) {
		Vec3 d = dir.normalize();
		for (double t = 0; t < len; t += 0.7) {
			p = p.add(d.scale(0.7));
			d = d.add(s.range(-0.09, 0.09), 0.03, s.range(-0.09, 0.09)).normalize();
			s.ball(p, Math.max(0.5, r * (1 - 0.3 * t / len)), depth == 0 && t > len - 1.5 ? tip : b);
		}
		if (depth > 0) {
			int n = s.pick(2, 3);
			double a = s.range(0, Math.PI * 2);
			for (int i = 0; i < n; i++) {
				Vec3 o = s.flat(a + i * Math.PI * 2 / n + s.range(-0.4, 0.4), 0.95);
				branch(s, p, d.add(o).add(0, 0.25, 0), len * s.range(0.55, 0.8), r * 0.7, depth - 1, b, tip);
			}
		}
	}

	private static void fans(Sculpt s, int range, int tries) {
		for (int i = 0; i < tries; i++) {
			int x = s.pick(-range, range);
			int z = s.pick(-range, range);
			for (int y = 16; y >= -4; y--) {
				BlockState below = s.get(x, y - 1, z);
				if (s.get(x, y, z).isAir() && !below.isAir()) {
					if (below.is(ModBlocks.PLANT_GROUND)) {
						s.soft(x, y, z, (s.f() < 0.25F ? ModBlocks.PEARL_ANEMONE : FAN[s.random.nextInt(3)]).defaultBlockState());
					}
					break;
				}
			}
		}
	}

	static boolean arch(Sculpt s) {
		double yaw = s.range(0, Math.PI);
		double r = s.range(8, 13);
		int c = s.random.nextInt(3);
		for (double a = -0.15; a <= Math.PI + 0.15; a += 0.045) {
			double x = Math.cos(a) * r;
			double y = Math.sin(a) * r * 1.05 - 2;
			double wob = Math.sin(a * 3 + yaw) * 1.3;
			double t = 1.25 + 0.55 * Math.abs(Math.cos(a * 2.5));
			int k = (c + (int) (a / Math.PI * 3)) % 3;
			s.ball(new Vec3(Math.cos(yaw) * x - Math.sin(yaw) * wob, y, Math.sin(yaw) * x + Math.cos(yaw) * wob), t, CORAL[Math.floorMod(k, 3)].defaultBlockState());
		}
		fans(s, 13, 46);
		return true;
	}

	static boolean vent(Sculpt s) {
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d <= 2.3) {
					s.hard(x, -1, z, (d < 1.2 ? ModBlocks.UPDRAFT_BLOOM : ModBlocks.PEARLSTONE).defaultBlockState());
					if (d >= 1.5 && s.f() < 0.6F) {
						s.soft(x, 0, z, ModBlocks.PEARL_ANEMONE.defaultBlockState());
					}
				}
			}
		}
		return true;
	}
}
