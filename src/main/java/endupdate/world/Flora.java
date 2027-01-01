package endupdate.world;

import endupdate.ModBlocks;
import endupdate.block.HangingPlantBlock;
import endupdate.world.SculptFeature.Sculpt;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Trees and giant mushrooms. */
final class Flora {
	private Flora() {
	}

	private static BlockState leaf(Block b) {
		return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
	}

	private static BlockState log(Block b, Vec3 dir) {
		Direction.Axis a = Math.abs(dir.y) > 0.6 ? Direction.Axis.Y : Math.abs(dir.x) > Math.abs(dir.z) ? Direction.Axis.X : Direction.Axis.Z;
		return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, a);
	}

	private static void strand(Sculpt s, double x, double y, double z, int length, Block b) {
		for (int i = 0; i < length; i++) {
			boolean tip = i == length - 1 || !s.get(x, y - i - 1, z).isAir();
			if (!s.get(x, y - i, z).isAir() || !s.soft(x, y - i, z, b.defaultBlockState().setValue(HangingPlantBlock.TIP, tip)) || tip) {
				return;
			}
		}
	}

	// ------------------------------------------------------------ lunewood: bowed trunk, umbrella of light, glowing curtains
	static boolean luneTree(Sculpt s) {
		int h = s.pick(10, 17);
		double a = s.range(0, Math.PI * 2);
		Vec3 p = Vec3.ZERO;
		double bend = s.range(0.12, 0.34);
		for (int i = -2; i <= h; i++) {
			double t = Math.max(0, i) / (double) h;
			Vec3 lean = s.flat(a, Math.sin(t * Math.PI) * bend * h * 0.45 + t * bend * 3);
			p = new Vec3(lean.x, i, lean.z);
			s.hard(p.x, p.y, p.z, log(ModBlocks.LUNE_LOG, new Vec3(0, 1, 0)));
			if (i < 2) {
				for (int k = 0; k < 4; k++) {
					if (i < 1 || s.f() < 0.4F) {
						Vec3 q = s.flat(k * Math.PI / 2, 1);
						s.hard(q.x, i, q.z, log(ModBlocks.LUNE_LOG, new Vec3(0, 1, 0)));
					}
				}
			}
		}
		if (h > 12) {
			double b = a + Math.PI + s.range(-0.8, 0.8);
			Vec3 from = new Vec3(s.flat(a, bend * h * 0.45).x, h * 0.6, s.flat(a, bend * h * 0.45).z);
			Vec3 end = branch(s, from, b, 4, 2.5, ModBlocks.LUNE_LOG);
			umbrella(s, end, s.range(2.6, 3.4), ModBlocks.LUNE_LEAVES, ModBlocks.LUNE_VINE, 4);
		}
		umbrella(s, p, s.range(4.2, 5.8), ModBlocks.LUNE_LEAVES, ModBlocks.LUNE_VINE, 7);
		return true;
	}

	private static Vec3 branch(Sculpt s, Vec3 from, double angle, double out, double up, Block wood) {
		Vec3 p = from;
		int n = (int) Math.ceil(out * 1.6);
		for (int i = 1; i <= n; i++) {
			double t = i / (double) n;
			p = from.add(s.flat(angle, out * t)).add(0, up * t * t, 0);
			s.hard(p.x, p.y, p.z, log(wood, new Vec3(Math.cos(angle), t > 0.75 ? 1 : 0.2, Math.sin(angle))));
		}
		return p;
	}

	private static void umbrella(Sculpt s, Vec3 c, double r, Block leaves, Block vine, int curtain) {
		int n = Mth.ceil(r);
		double ry = r * 0.5;
		double w1 = s.range(0, 6);
		BlockState leaf = leaf(leaves);
		for (int x = -n; x <= n; x++) {
			for (int z = -n; z <= n; z++) {
				double ang = Math.atan2(z, x);
				double rr = r * (1 + 0.09 * Math.sin(ang * 5 + w1));
				double d = Math.sqrt(x * x + z * z) / rr;
				if (d > 1) {
					continue;
				}
				double top = ry * Math.sqrt(1 - d * d);
				double low = top - 1.7 - (d > 0.75 ? 1.2 : 0);
				for (int y = (int) Math.floor(low); y <= top + 0.5; y++) {
					if (d < 0.93 || s.f() < 0.75F) {
						s.soft(c.x + x, c.y + y, c.z + z, leaf);
					}
				}
				float chance = d > 0.7 ? 0.5F : 0.1F;
				if (s.f() < chance) {
					strand(s, c.x + x, c.y + Math.floor(low) - 1, c.z + z, s.pick(1, d > 0.7 ? curtain : 3), vine);
				}
			}
		}
	}

	static boolean greatLuneTree(Sculpt s) {
		int h = s.pick(24, 32);
		double a = s.range(0, Math.PI * 2);
		double bend = s.range(1.5, 3.5);
		for (int k = 0; k < 7; k++) { // buttress roots
			double b = k * Math.PI * 2 / 7 + s.range(-0.3, 0.3);
			double len = s.range(4, 7);
			for (double t = 0; t <= 1; t += 0.08) {
				Vec3 q = s.flat(b + t * 0.35, 1.5 + len * t);
				double y = 4.5 * (1 - t) * (1 - t) - 1;
				for (double yy = y; yy > y - 3; yy--) {
					s.hard(q.x, yy, q.z, log(ModBlocks.LUNE_LOG, new Vec3(0, 1, 0)));
				}
			}
		}
		Vec3 p = Vec3.ZERO;
		for (int i = -3; i <= h; i++) {
			double t = Math.max(0, i) / (double) h;
			Vec3 lean = s.flat(a, Math.sin(t * Math.PI * 1.1) * bend);
			p = new Vec3(lean.x, i, lean.z);
			double r = Mth.lerp(t, 2.6, 1.1) + (i < 3 ? 0.5 : 0);
			int n = Mth.ceil(r);
			for (int x = -n; x <= n; x++) {
				for (int z = -n; z <= n; z++) {
					if (x * x + z * z <= r * r) {
						s.hard(p.x + x, i, p.z + z, log(ModBlocks.LUNE_LOG, new Vec3(0, 1, 0)));
					}
				}
			}
			if (i > h * 0.45 && i < h - 3 && i % 4 == 0) {
				double b = i * 2.4 + s.range(-0.3, 0.3);
				double out = s.range(6, 8.5) * (1.1 - t * 0.5);
				Vec3 end = branch(s, p, b, out, s.range(2, 4), ModBlocks.LUNE_LOG);
				umbrella(s, end, s.range(3.6, 4.8), ModBlocks.LUNE_LEAVES, ModBlocks.LUNE_VINE, 9);
			}
		}
		umbrella(s, p, s.range(8.0, 9.5), ModBlocks.LUNE_LEAVES, ModBlocks.LUNE_VINE, 12);
		umbrella(s, p.add(0, 3, 0), 5.0, ModBlocks.LUNE_LEAVES, ModBlocks.LUNE_VINE, 1);
		return true;
	}

	// ------------------------------------------------------------ emberbark: twisted, flat-topped, all sunset
	static boolean emberTree(Sculpt s) {
		int arms = s.pick(2, 4);
		double a = s.range(0, Math.PI * 2);
		int base = s.pick(3, 5);
		for (int i = -2; i <= base; i++) {
			Vec3 q = s.flat(a, i * 0.25);
			s.hard(q.x, i, q.z, log(ModBlocks.EMBER_LOG, new Vec3(0, 1, 0)));
			if (i < 1) {
				s.hard(q.x + 1, i, q.z, log(ModBlocks.EMBER_LOG, new Vec3(0, 1, 0)));
				s.hard(q.x, i, q.z + 1, log(ModBlocks.EMBER_LOG, new Vec3(0, 1, 0)));
			}
		}
		Vec3 fork = s.flat(a, base * 0.25).add(0, base, 0);
		for (int k = 0; k < arms; k++) {
			double b = a + k * Math.PI * 2 / arms + s.range(-0.5, 0.5);
			double out = s.range(3, 5.5);
			Vec3 end = branch(s, fork, b, out, s.range(3, 7), ModBlocks.EMBER_LOG);
			disc(s, end.add(0, 1, 0), s.range(3.2, 5.2));
			if (s.f() < 0.6F) {
				disc(s, end.add(0, 2, 0), s.range(1.8, 2.8));
			}
		}
		return true;
	}

	private static void disc(Sculpt s, Vec3 c, double r) {
		int n = Mth.ceil(r);
		double w = s.range(0, 6);
		BlockState leaf = leaf(ModBlocks.EMBER_LEAVES);
		for (int x = -n; x <= n; x++) {
			for (int z = -n; z <= n; z++) {
				double d = Math.sqrt(x * x + z * z) / (r * (1 + 0.13 * Math.sin(Math.atan2(z, x) * 4 + w)));
				if (d <= 1) {
					s.soft(c.x + x, c.y, c.z + z, leaf);
					if (d > 0.78 && s.f() < 0.55F) {
						s.soft(c.x + x, c.y - 1, c.z + z, leaf);
					}
				}
			}
		}
	}

	// ------------------------------------------------------------ gloomcaps
	static boolean gloomMushroom(Sculpt s) {
		return mushroom(s, s.pick(6, 13), s.range(3.2, 5.6), 0.9);
	}

	static boolean greatGloomMushroom(Sculpt s) {
		return mushroom(s, s.pick(17, 27), s.range(8.5, 11.5), 1.9);
	}

	private static boolean mushroom(Sculpt s, int h, double r, double thick) {
		double a = s.range(0, Math.PI * 2);
		double bend = h * s.range(0.06, 0.2);
		BlockState stem = log(ModBlocks.GLOOM_STEM, new Vec3(0, 1, 0));
		Vec3 p = Vec3.ZERO;
		for (int i = -3; i <= h; i++) {
			double t = Math.max(0, i) / (double) h;
			Vec3 q = s.flat(a, bend * (t * t * 1.6 - Math.sin(t * Math.PI) * 0.5));
			p = new Vec3(q.x, i, q.z);
			double rr = thick * (1.0 - 0.35 * Math.sin(t * Math.PI)) + (i < 1 ? 0.7 : 0);
			int n = Mth.ceil(rr);
			for (int x = -n; x <= n; x++) {
				for (int z = -n; z <= n; z++) {
					if (x * x + z * z <= rr * rr) {
						s.hard(p.x + x, i, p.z + z, stem);
					}
				}
			}
			if (i > 3 && i < h - 4 && s.f() < (thick > 1 ? 0.22F : 0.08F)) { // shelf fungus on the stem
				double b = s.range(0, Math.PI * 2);
				Vec3 c = p.add(s.flat(b, thick + 1.2));
				for (int x = -2; x <= 2; x++) {
					for (int z = -2; z <= 2; z++) {
						if (x * x + z * z <= 4) {
							s.soft(c.x + x, c.y, c.z + z, (x * x + z * z < 2 ? ModBlocks.GLOOMCAP_GILLS : ModBlocks.GLOOMCAP).defaultBlockState());
						}
					}
				}
			}
		}
		int n = Mth.ceil(r);
		double dome = r * 0.62;
		double w = s.range(0, 6);
		for (int x = -n; x <= n; x++) {
			for (int z = -n; z <= n; z++) {
				double d = Math.sqrt(x * x + z * z) / (r * (1 + 0.05 * Math.sin(Math.atan2(z, x) * 6 + w)));
				if (d > 1) {
					continue;
				}
				double top = dome * (1 - d * d) - (d > 0.85 ? 1 : 0);
				double low = Math.min(top, Math.max(-1.0, top - 1.8));
				for (int y = (int) Math.floor(low); y <= top; y++) {
					s.soft(p.x + x, p.y + y, p.z + z, ModBlocks.GLOOMCAP.defaultBlockState());
				}
				if (d < 0.86) {
					double gy = Math.floor(low) - 1;
					s.soft(p.x + x, p.y + gy, p.z + z, ModBlocks.GLOOMCAP_GILLS.defaultBlockState());
					if (s.f() < (d > 0.55 ? 0.16F : 0.06F)) {
						strand(s, p.x + x, p.y + gy - 1, p.z + z, s.pick(2, (int) Math.max(3, h * 0.55)), ModBlocks.GLOOM_TENDRIL);
					}
				} else if (s.f() < 0.25F) {
					strand(s, p.x + x, p.y + Math.floor(low) - 1, p.z + z, s.pick(1, 4), ModBlocks.GLOOM_TENDRIL);
				}
			}
		}
		return true;
	}
}
