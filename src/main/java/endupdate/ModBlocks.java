package endupdate;

import endupdate.block.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	/** Every block item in creative-tab order. */
	public static final List<Item> ITEMS = new ArrayList<>();
	/** Blocks whose textures have holes, and blocks you can see through. Read by the client. */
	public static final List<Block> CUTOUT = new ArrayList<>();
	public static final List<Block> TRANSLUCENT = new ArrayList<>();
	public static final Map<String, Block> ALL = new LinkedHashMap<>();

	public static final TagKey<Block> PLANT_GROUND = TagKey.create(Registries.BLOCK, EndUpdate.id("plant_ground"));
	public static final TagKey<Block> END_GROUND = TagKey.create(Registries.BLOCK, EndUpdate.id("end_ground"));

	// ------------------------------------------------------------ stone
	public static final Block VEILSTONE = stone("veilstone", MapColor.COLOR_PURPLE, SoundType.DEEPSLATE);
	public static final Block POLISHED_VEILSTONE = stone("polished_veilstone", MapColor.COLOR_PURPLE, SoundType.POLISHED_DEEPSLATE);
	public static final Block VEILSTONE_BRICKS = stone("veilstone_bricks", MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_BRICKS);
	public static final Block CHISELED_VEILSTONE = stone("chiseled_veilstone", MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_BRICKS);
	public static final Block RUNE_VEILSTONE = reg("rune_veilstone", Block::new, rock(MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_BRICKS).lightLevel(s -> 9));
	public static final Block VEILSTONE_BRICK_STAIRS = stairs("veilstone_brick_stairs", VEILSTONE_BRICKS);
	public static final Block VEILSTONE_BRICK_SLAB = slab("veilstone_brick_slab", VEILSTONE_BRICKS);
	public static final Block VEILSTONE_BRICK_WALL = wall("veilstone_brick_wall", VEILSTONE_BRICKS);
	public static final Block STARMARBLE = stone("starmarble", MapColor.QUARTZ, SoundType.CALCITE);
	public static final Block POLISHED_STARMARBLE = stone("polished_starmarble", MapColor.QUARTZ, SoundType.CALCITE);
	public static final Block STARMARBLE_BRICKS = stone("starmarble_bricks", MapColor.QUARTZ, SoundType.CALCITE);
	public static final Block GILDED_STARMARBLE = stone("gilded_starmarble", MapColor.QUARTZ, SoundType.CALCITE);
	public static final Block STARMARBLE_PILLAR = reg("starmarble_pillar", RotatedPillarBlock::new, rock(MapColor.QUARTZ, SoundType.CALCITE));
	public static final Block STARMARBLE_BRICK_STAIRS = stairs("starmarble_brick_stairs", STARMARBLE_BRICKS);
	public static final Block STARMARBLE_BRICK_SLAB = slab("starmarble_brick_slab", STARMARBLE_BRICKS);
	public static final Block STARMARBLE_BRICK_WALL = wall("starmarble_brick_wall", STARMARBLE_BRICKS);
	public static final Block HONEYSTONE = stone("honeystone", MapColor.COLOR_BROWN, SoundType.DRIPSTONE_BLOCK);
	public static final Block GLASSLITH = stone("glasslith", MapColor.COLOR_MAGENTA, SoundType.CALCITE);
	public static final Block INKSTONE = stone("inkstone", MapColor.COLOR_BLACK, SoundType.DEEPSLATE);
	public static final Block PEARLSTONE = stone("pearlstone", MapColor.TERRACOTTA_WHITE, SoundType.BONE_BLOCK);
	public static final Block PEARLSTONE_BRICKS = stone("pearlstone_bricks", MapColor.TERRACOTTA_WHITE, SoundType.BONE_BLOCK);
	public static final Block PEARLSAND = reg("pearlsand", Block::new, Properties.of().mapColor(MapColor.SAND).strength(0.7F).sound(SoundType.SAND));

	// ------------------------------------------------------------ living ground
	public static final Block MOONMOSS = reg("moonmoss", Block::new, turf(MapColor.WARPED_NYLIUM, SoundType.NYLIUM));
	public static final Block AMBER_TURF = reg("amber_turf", Block::new, turf(MapColor.COLOR_ORANGE, SoundType.GRASS));
	public static final Block INK_TURF = reg("ink_turf", Block::new, turf(MapColor.COLOR_BLACK, SoundType.NYLIUM));

	// ------------------------------------------------------------ wood
	public static final Block LUNE_LOG = log("lune_log", MapColor.QUARTZ, 4);
	public static final Block LUNE_PLANKS = planks("lune_planks", MapColor.QUARTZ);
	public static final Block LUNE_STAIRS = stairs("lune_stairs", LUNE_PLANKS);
	public static final Block LUNE_SLAB = slab("lune_slab", LUNE_PLANKS);
	public static final Block LUNE_FENCE = reg("lune_fence", FenceBlock::new, copy(LUNE_PLANKS));
	public static final Block LUNE_FENCE_GATE = reg("lune_fence_gate", p -> new FenceGateBlock(WoodType.CHERRY, p), copy(LUNE_PLANKS).forceSolidOn());
	public static final Block LUNE_DOOR = door("lune_door", LUNE_PLANKS);
	public static final Block LUNE_TRAPDOOR = trapdoor("lune_trapdoor", LUNE_PLANKS);
	public static final Block LUNE_LEAVES = leaves("lune_leaves", MapColor.COLOR_CYAN, ModParticles.LUNE_PETAL, 7);
	public static final Block LUNE_VINE = hanging("lune_vine", 6);
	public static final Block LUNE_SAPLING = sapling("lune_sapling", "lune_tree");
	public static final Block EMBER_LOG = log("ember_log", MapColor.TERRACOTTA_RED, 4);
	public static final Block EMBER_PLANKS = planks("ember_planks", MapColor.COLOR_ORANGE);
	public static final Block EMBER_STAIRS = stairs("ember_stairs", EMBER_PLANKS);
	public static final Block EMBER_SLAB = slab("ember_slab", EMBER_PLANKS);
	public static final Block EMBER_FENCE = reg("ember_fence", FenceBlock::new, copy(EMBER_PLANKS));
	public static final Block EMBER_FENCE_GATE = reg("ember_fence_gate", p -> new FenceGateBlock(WoodType.CHERRY, p), copy(EMBER_PLANKS).forceSolidOn());
	public static final Block EMBER_DOOR = door("ember_door", EMBER_PLANKS);
	public static final Block EMBER_TRAPDOOR = trapdoor("ember_trapdoor", EMBER_PLANKS);
	public static final Block EMBER_LEAVES = leaves("ember_leaves", MapColor.COLOR_ORANGE, ModParticles.EMBER_LEAF, 5);
	public static final Block EMBER_SAPLING = sapling("ember_sapling", "ember_tree");
	public static final Block GLOOM_STEM = log("gloom_stem", MapColor.COLOR_BLUE, 0);
	public static final Block GLOOM_PLANKS = planks("gloom_planks", MapColor.COLOR_CYAN);
	public static final Block GLOOM_STAIRS = stairs("gloom_stairs", GLOOM_PLANKS);
	public static final Block GLOOM_SLAB = slab("gloom_slab", GLOOM_PLANKS);
	public static final Block GLOOM_FENCE = reg("gloom_fence", FenceBlock::new, copy(GLOOM_PLANKS));
	public static final Block GLOOM_FENCE_GATE = reg("gloom_fence_gate", p -> new FenceGateBlock(WoodType.CHERRY, p), copy(GLOOM_PLANKS).forceSolidOn());
	public static final Block GLOOM_DOOR = door("gloom_door", GLOOM_PLANKS);
	public static final Block GLOOM_TRAPDOOR = trapdoor("gloom_trapdoor", GLOOM_PLANKS);
	public static final Block GLOOMCAP = reg("gloomcap", BounceBlock::new, glow(MapColor.COLOR_LIGHT_GREEN, SoundType.FUNGUS, 11, 0.5F));
	public static final Block GLOOMCAP_GILLS = reg("gloomcap_gills", Block::new, glow(MapColor.COLOR_LIGHT_GREEN, SoundType.FUNGUS, 13, 0.5F));
	public static final Block GLOOM_TENDRIL = hanging("gloom_tendril", 9);

	// ------------------------------------------------------------ plants
	public static final Block LUNEGRASS = plant("lunegrass", 0);
	public static final Block STARBELL = plant("starbell", 10);
	public static final Block AMBER_GRASS = plant("amber_grass", 0);
	public static final Block SUNSPIKE = plant("sunspike", 8);
	public static final Block AMBER_REEDS = tallPlant("amber_reeds");
	public static final Block INK_ROOTS = plant("ink_roots", 3);
	public static final Block INKSHROOM = plant("inkshroom", 9);
	public static final Block VOIDLILY = plant("voidlily", 7);
	public static final Block PEARL_ANEMONE = plant("pearl_anemone", 5);
	public static final Block UPDRAFT_BLOOM = reg("updraft_bloom", UpdraftBlock::new, glow(MapColor.COLOR_LIGHT_BLUE, SoundType.WART_BLOCK, 12, 0.6F));

	// ------------------------------------------------------------ coral
	public static final Block ROSE_CORAL_BLOCK = reg("rose_coral_block", Block::new, glow(MapColor.COLOR_PINK, SoundType.CORAL_BLOCK, 6, 1.2F));
	public static final Block AZURE_CORAL_BLOCK = reg("azure_coral_block", Block::new, glow(MapColor.COLOR_LIGHT_BLUE, SoundType.CORAL_BLOCK, 6, 1.2F));
	public static final Block CITRINE_CORAL_BLOCK = reg("citrine_coral_block", Block::new, glow(MapColor.COLOR_YELLOW, SoundType.CORAL_BLOCK, 6, 1.2F));
	public static final Block ROSE_CORAL_FAN = plant("rose_coral_fan", 6);
	public static final Block AZURE_CORAL_FAN = plant("azure_coral_fan", 6);
	public static final Block CITRINE_CORAL_FAN = plant("citrine_coral_fan", 6);

	// ------------------------------------------------------------ crystal
	public static final Block ROSE_PRISM = crystal("rose_prism", MapColor.COLOR_PINK);
	public static final Block AZURE_PRISM = crystal("azure_prism", MapColor.COLOR_LIGHT_BLUE);
	public static final Block VIOLET_PRISM = crystal("violet_prism", MapColor.COLOR_PURPLE);
	public static final Block AMBER_CRYSTAL = crystal("amber_crystal", MapColor.COLOR_ORANGE);
	public static final Block ROSE_CLUSTER = cluster("rose_cluster", MapColor.COLOR_PINK);
	public static final Block AZURE_CLUSTER = cluster("azure_cluster", MapColor.COLOR_LIGHT_BLUE);
	public static final Block VIOLET_CLUSTER = cluster("violet_cluster", MapColor.COLOR_PURPLE);
	public static final Block AMBER_CLUSTER = cluster("amber_cluster", MapColor.COLOR_ORANGE);

	// ------------------------------------------------------------ ore
	public static final Block END_STELLARITE_ORE = ore("end_stellarite_ore", MapColor.SAND, 6);
	public static final Block VEILSTONE_STELLARITE_ORE = ore("veilstone_stellarite_ore", MapColor.COLOR_PURPLE, 6);
	public static final Block VOID_OPAL_ORE = ore("void_opal_ore", MapColor.COLOR_PURPLE, 7);
	public static final Block SUNAMBER_ORE = ore("sunamber_ore", MapColor.COLOR_BROWN, 7);
	public static final Block STELLARITE_BLOCK = reg("stellarite_block", Block::new, metal(MapColor.DIAMOND, 8));
	public static final Block VOID_OPAL_BLOCK = reg("void_opal_block", Block::new, metal(MapColor.COLOR_MAGENTA, 5));
	public static final Block SUNAMBER_BLOCK = reg("sunamber_block", Block::new, metal(MapColor.COLOR_ORANGE, 15));

	// ------------------------------------------------------------ made by the astronomers
	public static final Block STARGLASS = trans(reg("starglass", ClearBlock::new, Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, t) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false)));
	public static final Block STAR_LANTERN = reg("star_lantern", Block::new, glow(MapColor.COLOR_LIGHT_BLUE, SoundType.LANTERN, 15, 1.0F));
	public static final Block BEACON_LENS = reg("beacon_lens", Block::new, glow(MapColor.COLOR_PINK, SoundType.GLASS, 15, 1.0F));
	public static final Block ASTRAL_ALTAR = reg("astral_altar", AltarBlock::new, Properties.of().mapColor(MapColor.QUARTZ).strength(50.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.LODESTONE).lightLevel(s -> 12));

	private ModBlocks() {
	}

	static void init() {
	}

	// ============================================================ helpers
	public static Block reg(String name, Function<Properties, Block> make, Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, EndUpdate.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, make.apply(props.setId(key)));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, EndUpdate.id(name));
		Item.Properties ip = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();
		Item item = name.endsWith("_door") || name.equals("amber_reeds")
				? new net.minecraft.world.item.DoubleHighBlockItem(block, ip) : new BlockItem(block, ip);
		ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
		ALL.put(name, block);
		return block;
	}

	private static Block cut(Block b) {
		CUTOUT.add(b);
		return b;
	}

	private static Block trans(Block b) {
		TRANSLUCENT.add(b);
		return b;
	}

	private static Properties copy(Block b) {
		return Properties.ofFullCopy(b);
	}

	private static Properties rock(MapColor c, SoundType s) {
		return Properties.of().mapColor(c).strength(2.5F, 7.0F).requiresCorrectToolForDrops().sound(s);
	}

	private static Properties turf(MapColor c, SoundType s) {
		return Properties.of().mapColor(c).strength(1.4F, 6.0F).requiresCorrectToolForDrops().sound(s);
	}

	private static Properties glow(MapColor c, SoundType s, int light, float hard) {
		return Properties.of().mapColor(c).strength(hard).sound(s).lightLevel(x -> light).emissiveRendering((st, l, p) -> true);
	}

	private static Properties metal(MapColor c, int light) {
		return Properties.of().mapColor(c).strength(5.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(x -> light).emissiveRendering((st, l, p) -> true);
	}

	private static Block stone(String n, MapColor c, SoundType s) {
		return reg(n, Block::new, rock(c, s));
	}

	private static Block stairs(String n, Block base) {
		return reg(n, p -> new StairBlock(base.defaultBlockState(), p), copy(base));
	}

	private static Block slab(String n, Block base) {
		return reg(n, SlabBlock::new, copy(base));
	}

	private static Block wall(String n, Block base) {
		return reg(n, WallBlock::new, copy(base).forceSolidOn());
	}

	private static Block log(String n, MapColor c, int light) {
		return reg(n, RotatedPillarBlock::new, Properties.of().mapColor(c).strength(2.0F).sound(SoundType.CHERRY_WOOD).lightLevel(s -> light));
	}

	private static Block planks(String n, MapColor c) {
		return reg(n, Block::new, Properties.of().mapColor(c).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD));
	}

	private static Block door(String n, Block base) {
		return cut(reg(n, p -> new DoorBlock(BlockSetType.CHERRY, p), copy(base).strength(3.0F).noOcclusion().pushReaction(PushReaction.DESTROY)));
	}

	private static Block trapdoor(String n, Block base) {
		return cut(reg(n, p -> new TrapDoorBlock(BlockSetType.CHERRY, p), copy(base).strength(3.0F).noOcclusion().isValidSpawn((s, l, q, t) -> false)));
	}

	private static Block leaves(String n, MapColor c, SimpleParticleType leaf, int light) {
		return cut(reg(n, p -> new UntintedParticleLeavesBlock(0.03F, leaf, p), Properties.of().mapColor(c).strength(0.2F).randomTicks().sound(SoundType.AZALEA_LEAVES).noOcclusion().lightLevel(s -> light)
				.isValidSpawn((s, l, p, t) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, p) -> false)));
	}

	private static Properties plantProps(int light) {
		Properties p = Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.ROOTS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).lightLevel(s -> light);
		return light > 0 ? p.emissiveRendering((s, l, q) -> true) : p;
	}

	private static Block plant(String n, int light) {
		Properties p = plantProps(light);
		return cut(reg(n, EndPlantBlock::new, light == 0 ? p.replaceable() : p));
	}

	private static Block tallPlant(String n) {
		return cut(reg(n, EndTallPlantBlock::new, plantProps(0)));
	}

	private static Block sapling(String n, String feature) {
		TreeGrower grower = new TreeGrower("endupdate_" + feature, Optional.empty(), Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, EndUpdate.id(feature))), Optional.empty());
		return cut(reg(n, p -> new EndSaplingBlock(grower, p), Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING).pushReaction(PushReaction.DESTROY)));
	}

	private static Block hanging(String n, int light) {
		return cut(reg(n, HangingPlantBlock::new, Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY).lightLevel(s -> light).emissiveRendering((s, l, p) -> true)));
	}

	private static Block crystal(String n, MapColor c) {
		return trans(reg(n, ClearBlock::new, glow(c, SoundType.AMETHYST, 10, 1.5F).requiresCorrectToolForDrops().noOcclusion().isValidSpawn((s, l, p, t) -> false)));
	}

	private static Block cluster(String n, MapColor c) {
		return cut(reg(n, p -> new AmethystClusterBlock(11.0F, 12.0F, p), glow(c, SoundType.AMETHYST_CLUSTER, 9, 1.5F).noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY)));
	}

	private static Block ore(String n, MapColor c, int light) {
		return reg(n, p -> new DropExperienceBlock(UniformInt.of(4, 9), p), Properties.of().mapColor(c).strength(5.0F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(s -> light));
	}
}
