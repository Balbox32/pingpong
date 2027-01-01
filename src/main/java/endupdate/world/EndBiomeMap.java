package endupdate.world;

import endupdate.EndUpdate;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/** A map of warped cells, each one a single biome, laid out from the world seed. */
public final class EndBiomeMap {
	private static final double CELL = 380.0;
	private static volatile long worldSeed;
	private final Holder<Biome>[] biomes;
	private final Set<Holder<Biome>> replaceable = new HashSet<>();
	private final long seed = worldSeed;

	@SuppressWarnings("unchecked")
	public EndBiomeMap(Set<Holder<Biome>> possible) {
		ResourceKey<?>[] order = {ModWorld.LUNEWOOD_GROVE, ModWorld.AMBER_STEPPE, ModWorld.PRISM_WASTES, ModWorld.INKFEN, ModWorld.ASTRAL_REEF};
		this.biomes = new Holder[order.length];
		for (Holder<Biome> h : possible) {
			for (int i = 0; i < order.length; i++) {
				if (h.unwrapKey().orElse(null) == order[i]) {
					this.biomes[i] = h;
				}
			}
			if (h.is(Biomes.END_HIGHLANDS) || h.is(Biomes.END_MIDLANDS) || h.is(Biomes.END_BARRENS) || h.unwrapKey().map(k -> k.identifier().getNamespace().equals(EndUpdate.ID)).orElse(false)) {
				this.replaceable.add(h);
			}
		}
	}

	/** Called before any level of a server is created. */
	public static void setSeed(long seed) {
		worldSeed = seed * 6364136223846793005L + 0x5EEDL;
	}

	public boolean current() {
		return this.seed == worldSeed;
	}

	private double hash(long a, long b, int salt) {
		long h = this.seed ^ a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ salt * 0x165667B19E3779F9L;
		h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
		h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
		return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53;
	}

	/** Our biome for this spot, or null to keep what is there. */
	public Holder<Biome> pick(int x, int z, Holder<Biome> now) {
		if (!this.replaceable.contains(now)) {
			return null;
		}
		double wx = x + 42 * Math.sin(z / 61.0 + this.seed % 97) + 17 * Math.sin((z + x * 0.6) / 23.0);
		double wz = z + 42 * Math.sin(x / 57.0 + this.seed % 89) + 17 * Math.sin((x - z * 0.7) / 21.0);
		int cx = Mth.floor(wx / CELL);
		int cz = Mth.floor(wz / CELL);
		double best = Double.MAX_VALUE;
		int bx = 0;
		int bz = 0;
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				double px = (cx + i + 0.15 + 0.7 * this.hash(cx + i, cz + j, 1)) * CELL - wx;
				double pz = (cz + j + 0.15 + 0.7 * this.hash(cx + i, cz + j, 2)) * CELL - wz;
				double d = px * px + pz * pz;
				if (d < best) {
					best = d;
					bx = cx + i;
					bz = cz + j;
				}
			}
		}
		// Neighbouring cells step through the list, so the same biome rarely sits next to itself.
		if (this.hash(bx, bz, 3) < 0.08) {
			return null;
		}
		int k = Math.floorMod(bx + 2 * bz + (int) (this.hash(bx >> 1, bz >> 1, 4) * 2), this.biomes.length);
		return this.biomes[k];
	}
}
