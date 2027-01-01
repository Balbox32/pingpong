package endupdate;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
	public static final SimpleParticleType LUNE_PETAL = reg("lune_petal");
	public static final SimpleParticleType EMBER_LEAF = reg("ember_leaf");
	public static final SimpleParticleType AMBER_MOTE = reg("amber_mote");
	public static final SimpleParticleType PRISM_GLINT = reg("prism_glint");
	public static final SimpleParticleType INK_SPORE = reg("ink_spore");
	public static final SimpleParticleType REEF_BUBBLE = reg("reef_bubble");
	public static final SimpleParticleType STAR_SPARK = reg("star_spark");
	public static final SimpleParticleType RIFT = reg("rift");
	public static final SimpleParticleType ECLIPSE_EMBER = reg("eclipse_ember");
	public static final SimpleParticleType UPDRAFT = reg("updraft");

	private static SimpleParticleType reg(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, EndUpdate.id(name), FabricParticleTypes.simple(true));
	}

	static void init() {
	}
}
