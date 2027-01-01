package endupdate;

import endupdate.item.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModItems {
	public static final List<Item> ITEMS = new ArrayList<>();
	public static final TagKey<Item> STELLARITE_REPAIR = TagKey.create(Registries.ITEM, EndUpdate.id("repairs_stellarite"));
	public static final ToolMaterial STELLARITE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2600, 11.0F, 5.0F, 18, STELLARITE_REPAIR);
	public static final ArmorMaterial STELLARITE_ARMOR = new ArmorMaterial(42, defense(), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.1F, STELLARITE_REPAIR, ResourceKey.create(EquipmentAssets.ROOT_ID, EndUpdate.id("stellarite")));

	// ------------------------------------------------------------ weapons
	public static final Item RIFTBLADE = reg("riftblade", RiftbladeItem::new, new Item.Properties().sword(STELLARITE, 4.0F, -2.2F).rarity(Rarity.EPIC).fireResistant());
	public static final Item STARCALLER = reg("starcaller", StarcallerItem::new, new Item.Properties().sword(STELLARITE, 1.0F, -2.4F).rarity(Rarity.EPIC).fireResistant());
	public static final Item MOONRING = reg("moonring", MoonringItem::new, new Item.Properties().sword(STELLARITE, 2.0F, -1.8F).rarity(Rarity.RARE).fireResistant());
	public static final Item GRAVITON_MAUL = reg("graviton_maul", GravitonMaulItem::new, new Item.Properties().sword(STELLARITE, 8.0F, -3.2F).rarity(Rarity.EPIC).fireResistant());
	public static final Item PRISM_BOW = reg("prism_bow", PrismBowItem::new, new Item.Properties().durability(1400).enchantable(18).repairable(STELLARITE_REPAIR).rarity(Rarity.RARE).fireResistant());
	public static final Item LAST_ECLIPSE = reg("last_eclipse", LastEclipseItem::new, new Item.Properties().sword(STELLARITE, 24.0F, -2.4F).component(DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE).rarity(Rarity.EPIC).fireResistant());

	// ------------------------------------------------------------ stellarite gear
	public static final Item STELLARITE_SWORD = reg("stellarite_sword", Item::new, new Item.Properties().sword(STELLARITE, 3.0F, -2.4F).fireResistant());
	public static final Item STELLARITE_SPEAR = reg("stellarite_spear", Item::new, new Item.Properties().spear(STELLARITE, 1.15F, 1.25F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F).fireResistant());
	public static final Item STELLARITE_PICKAXE = reg("stellarite_pickaxe", Item::new, new Item.Properties().pickaxe(STELLARITE, 1.0F, -2.8F).fireResistant());
	public static final Item STELLARITE_AXE = reg("stellarite_axe", p -> new AxeItem(STELLARITE, 5.0F, -3.0F, p), new Item.Properties().fireResistant());
	public static final Item STELLARITE_SHOVEL = reg("stellarite_shovel", p -> new ShovelItem(STELLARITE, 1.5F, -3.0F, p), new Item.Properties().fireResistant());
	public static final Item STELLARITE_HOE = reg("stellarite_hoe", p -> new HoeItem(STELLARITE, -5.0F, 0.0F, p), new Item.Properties().fireResistant());
	public static final Item STELLARITE_HELMET = reg("stellarite_helmet", LoreArmor::new, new Item.Properties().humanoidArmor(STELLARITE_ARMOR, ArmorType.HELMET).fireResistant());
	public static final Item STELLARITE_CHESTPLATE = reg("stellarite_chestplate", LoreArmor::new, new Item.Properties().humanoidArmor(STELLARITE_ARMOR, ArmorType.CHESTPLATE).fireResistant());
	public static final Item STELLARITE_LEGGINGS = reg("stellarite_leggings", LoreArmor::new, new Item.Properties().humanoidArmor(STELLARITE_ARMOR, ArmorType.LEGGINGS).fireResistant());
	public static final Item STELLARITE_BOOTS = reg("stellarite_boots", LoreArmor::new, new Item.Properties().humanoidArmor(STELLARITE_ARMOR, ArmorType.BOOTS).fireResistant());

	// ------------------------------------------------------------ materials and food
	public static final Item RAW_STELLARITE = simple("raw_stellarite");
	public static final Item STELLARITE_INGOT = simple("stellarite_ingot");
	public static final Item VOID_OPAL = reg("void_opal", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item SUNAMBER = reg("sunamber", LoreItem::new, new Item.Properties());
	public static final Item PRISM_SHARD = simple("prism_shard");
	public static final Item LUMOTH_DUST = simple("lumoth_dust");
	public static final Item GLOOM_FANG = simple("gloom_fang");
	public static final Item AMBERFRUIT = reg("amberfruit", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.0F).build()));
	public static final Item REEF_JELLY = reg("reef_jelly", LoreItem::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).alwaysEdible().build(),
			Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 900, 2))).onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0))).build()));
	public static final Item CELESTIAL_KEY = reg("celestial_key", LoreItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
	public static final Item ECLIPSE_CORE = reg("eclipse_core", LoreItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant());

	static {
		for (EntityType<?> t : ModEntities.MOBS) {
			@SuppressWarnings("unchecked")
			EntityType<? extends Mob> mob = (EntityType<? extends Mob>) t;
			reg(BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath() + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(mob));
		}
	}

	private ModItems() {
	}

	/** Armor that explains its full-set gift. */
	public static class LoreArmor extends LoreItem {
		public LoreArmor(Properties props) {
			super(props);
		}

		@Override
		public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, TooltipFlag flag) {
			out.accept(Component.translatable("item.endupdate.stellarite_armor.lore").withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
		}
	}

	private static Map<ArmorType, Integer> defense() {
		EnumMap<ArmorType, Integer> m = new EnumMap<>(ArmorType.class);
		m.put(ArmorType.HELMET, 4);
		m.put(ArmorType.CHESTPLATE, 9);
		m.put(ArmorType.LEGGINGS, 7);
		m.put(ArmorType.BOOTS, 4);
		m.put(ArmorType.BODY, 20);
		return m;
	}

	private static Item simple(String name) {
		return reg(name, Item::new, new Item.Properties());
	}

	private static Item reg(String name, Function<Item.Properties, Item> make, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, EndUpdate.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, make.apply(props.setId(key)));
		ITEMS.add(item);
		return item;
	}

	static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EndUpdate.id("main"), FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.endupdate"))
				.icon(() -> new ItemStack(LAST_ECLIPSE))
				.displayItems((ctx, out) -> {
					ITEMS.forEach(out::accept);
					ModBlocks.ITEMS.forEach(out::accept);
				})
				.build());
	}
}
