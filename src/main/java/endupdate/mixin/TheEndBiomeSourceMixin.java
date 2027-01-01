package endupdate.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import endupdate.world.EndBiomeMap;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Lays our biomes out in broad regions, so an island feels like one place instead of a patchwork. */
@Mixin(TheEndBiomeSource.class)
public class TheEndBiomeSourceMixin {
	@Unique
	private volatile EndBiomeMap endupdate$map;

	@WrapMethod(method = "getNoiseBiome")
	private Holder<Biome> endupdate$regions(int x, int y, int z, Climate.Sampler sampler, Operation<Holder<Biome>> original) {
		Holder<Biome> now = original.call(x, y, z, sampler);
		EndBiomeMap map = this.endupdate$map;
		if (map == null || !map.current()) {
			this.endupdate$map = map = new EndBiomeMap(((BiomeSource) (Object) this).possibleBiomes());
		}
		Holder<Biome> ours = map.pick(x << 2, z << 2, now);
		return ours != null ? ours : now;
	}
}
