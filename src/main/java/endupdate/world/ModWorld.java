package endupdate.world;

import com.mojang.serialization.MapCodec;
import endupdate.EndUpdate;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModWorld {
	public static final ResourceKey<Biome> LUNEWOOD_GROVE = biome("lunewood_grove");
	public static final ResourceKey<Biome> AMBER_STEPPE = biome("amber_steppe");
	public static final ResourceKey<Biome> PRISM_WASTES = biome("prism_wastes");
	public static final ResourceKey<Biome> INKFEN = biome("inkfen");
	public static final ResourceKey<Biome> ASTRAL_REEF = biome("astral_reef");

	public static final StructureType<SiteStructure> SITE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, EndUpdate.id("site"), () -> SiteStructure.CODEC);
	public static final StructurePieceType SITE_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, EndUpdate.id("site"), (StructurePieceType.StructureTemplateType) SiteStructure.Piece::new);

	private ModWorld() {
	}

	private static ResourceKey<Biome> biome(String name) {
		return ResourceKey.create(Registries.BIOME, EndUpdate.id(name));
	}

	private static void feature(String name, SculptFeature.Maker maker) {
		Registry.register(BuiltInRegistries.FEATURE, EndUpdate.id(name), new SculptFeature(maker));
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> EndBiomeMap.setSeed(server.getWorldData().worldGenOptions().seed()));
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, EndUpdate.id("outer"), OuterMask.CODEC.codec());
		feature("lune_tree", Flora::luneTree);
		feature("great_lune_tree", Flora::greatLuneTree);
		feature("ember_tree", Flora::emberTree);
		feature("gloom_mushroom", Flora::gloomMushroom);
		feature("great_gloom_mushroom", Flora::greatGloomMushroom);
		feature("amber_spire", Crystals::amberSpire);
		feature("prism_spire", Crystals::prismSpire);
		feature("great_prism_spire", Crystals::greatPrismSpire);
		feature("crystal_scatter", Crystals::scatter);
		feature("coral", Reef::coral);
		feature("coral_arch", Reef::arch);
		feature("updraft_vent", Reef::vent);
		for (ResourceKey<Biome> b : new ResourceKey[] {LUNEWOOD_GROVE, AMBER_STEPPE, PRISM_WASTES, INKFEN, ASTRAL_REEF}) {
			TheEndBiomes.addHighlandsBiome(b, 1.1);
			TheEndBiomes.addMidlandsBiome(b, b, 1000.0);
			TheEndBiomes.addBarrensBiome(b, b, 1000.0);
		}
	}
}
