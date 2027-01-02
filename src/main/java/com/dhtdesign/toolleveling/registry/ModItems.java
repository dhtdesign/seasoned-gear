package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.oil.OilType;
import com.dhtdesign.toolleveling.oil.WeaponOilItem;
import com.dhtdesign.toolleveling.tools.potion.StackablePotions;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxUpgradeRecipe;
import com.dhtdesign.toolleveling.potion.ElixirUpgradeRecipe;
import com.dhtdesign.toolleveling.potion.PotionChargeRecipe;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouchItem;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouchRecipe;
import com.dhtdesign.toolleveling.repair.RepairKitChargeRecipe;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.repair.RepairKitUpgradeRecipe;
import com.dhtdesign.toolleveling.tome.MasteryTomeRecipe;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummyItem;
import com.dhtdesign.toolleveling.upgrade.UpgradeSmithingRecipe;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Our own items and recipe types.
 * Both registers must be added in the main class constructor:
 *   ModItems.ITEMS.register(modEventBus);
 *   ModItems.RECIPE_SERIALIZERS.register(modEventBus);
 */
public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ToolLeveling.MODID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ToolLeveling.MODID);

    /** toolleveling:repair_kit, one per slot. */
    public static final DeferredItem<RepairKitItem> REPAIR_KIT =
            ITEMS.registerItem("repair_kit", properties -> new RepairKitItem(properties, RepairKitItem.Tier.NORMAL), properties -> properties.stacksTo(1));

    /** toolleveling:crude_repair_kit, the cheap kit: 1,000 stored durability, manual repair only, no Curios slot. */
    public static final DeferredItem<RepairKitItem> CRUDE_REPAIR_KIT =
            ITEMS.registerItem("crude_repair_kit", properties -> new RepairKitItem(properties, RepairKitItem.Tier.CRUDE), properties -> properties.stacksTo(1));

    /** toolleveling:advanced_repair_kit, 25,000 stored durability, with settings for automatic repairs and its own window. */
    public static final DeferredItem<RepairKitItem> ADVANCED_REPAIR_KIT =
            ITEMS.registerItem("advanced_repair_kit", properties -> new RepairKitItem(properties, RepairKitItem.Tier.ADVANCED), properties -> properties.stacksTo(1));

    /** toolleveling:repair_kit_upgrade, a shaped recipe that keeps the stored durability, name and card (data/toolleveling/recipe/repair_kit.json and advanced_repair_kit.json). */
    public static final Supplier<RecipeSerializer<net.minecraft.world.item.crafting.ShapedRecipe>> BOLT_BASE =
            RECIPE_SERIALIZERS.register("bolt_base", () -> com.dhtdesign.toolleveling.fletching.BoltRecipe.SERIALIZER);

    public static final Supplier<RecipeSerializer<net.minecraft.world.item.crafting.ShapelessRecipe>> BOLT_CONVERSION =
            RECIPE_SERIALIZERS.register("bolt_conversion", () -> com.dhtdesign.toolleveling.fletching.BoltConversion.SERIALIZER);

    public static final Supplier<RecipeSerializer<ShapedRecipe>> REPAIR_KIT_UPGRADE =
            RECIPE_SERIALIZERS.register("repair_kit_upgrade", () -> RepairKitUpgradeRecipe.SERIALIZER);

    /** toolleveling:repair_kit_charge, the "kit + ingots/gems" crafting recipe (data/toolleveling/recipe/repair_kit_charge.json). */
    public static final Supplier<RecipeSerializer<RepairKitChargeRecipe>> REPAIR_KIT_CHARGE =
            RECIPE_SERIALIZERS.register("repair_kit_charge", () -> RepairKitChargeRecipe.SERIALIZER);

    /** toolleveling:quiver, a bundle for arrows only that bows shoot from. It stores its arrows the way a bundle does. */
    public static final DeferredItem<QuiverItem> QUIVER =
            ITEMS.registerItem("quiver", QuiverItem::new, properties -> properties.stacksTo(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY));

    /** Flight rockets, separate from the Quiver's combat ammunition. */
    public static final DeferredItem<RocketPouchItem> ROCKET_POUCH =
            ITEMS.registerItem("rocket_pouch", RocketPouchItem::new, properties -> properties.stacksTo(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY));
    public static final Supplier<RecipeSerializer<ShapedRecipe>> ROCKET_POUCH_RECIPE =
            RECIPE_SERIALIZERS.register("rocket_pouch", () -> RocketPouchRecipe.SERIALIZER);

    public static final DeferredItem<SpecialBoltItem> SNIPER_BOLT =
            ITEMS.registerItem("sniper_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.SNIPER), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> ARMOR_PIERCING_BOLT =
            ITEMS.registerItem("armor_piercing_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.ARMOR_PIERCING), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> INCENDIARY_BOLT =
            ITEMS.registerItem("incendiary_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.INCENDIARY), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> EXPLOSIVE_BOLT =
            ITEMS.registerItem("explosive_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.EXPLOSIVE), properties -> properties.stacksTo(64));

    public static final DeferredItem<SpecialBoltItem> HIGH_EXPLOSIVE_BOLT =
            ITEMS.registerItem("high_explosive_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.HIGH_EXPLOSIVE), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> FRAGMENTATION_BOLT =
            ITEMS.registerItem("fragmentation_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.FRAGMENTATION), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> HOLLOW_POINT_BOLT =
            ITEMS.registerItem("hollow_point_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.HOLLOW_POINT), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> CRYOGENIC_BOLT =
            ITEMS.registerItem("cryogenic_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.CRYOGENIC), properties -> properties.stacksTo(64));
    public static final DeferredItem<SpecialBoltItem> SHOCK_BOLT =
            ITEMS.registerItem("shock_bolt", properties -> new SpecialBoltItem(properties, SpecialBoltItem.Kind.SHOCK), properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> REINFORCED_STORAGE_UPGRADE = ITEMS.registerSimpleItem("reinforced_storage_upgrade");
    public static final DeferredItem<Item> RESTOCKING_UPGRADE = ITEMS.registerSimpleItem("restocking_upgrade");

    /** Separate oil items are intentionally not drinkable potion items. */
    public static final DeferredItem<Item> BASE_WEAPON_OIL = ITEMS.registerSimpleItem("base_weapon_oil", properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CLEANING_CLOTH = ITEMS.registerItem("cleaning_cloth", properties -> new WeaponOilItem(properties, null), properties -> properties.stacksTo(64));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_VENOM_OIL =
            ITEMS.registerItem("concentrated_venom_oil", properties -> new WeaponOilItem(properties, OilType.VENOM, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> VENOM_OIL =
            ITEMS.registerItem("venom_oil", properties -> new WeaponOilItem(properties, OilType.VENOM), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_FROSTBITE_OIL =
            ITEMS.registerItem("concentrated_frostbite_oil", properties -> new WeaponOilItem(properties, OilType.FROSTBITE, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> FROSTBITE_OIL =
            ITEMS.registerItem("frostbite_oil", properties -> new WeaponOilItem(properties, OilType.FROSTBITE), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_PARALYTIC_OIL =
            ITEMS.registerItem("concentrated_paralytic_oil", properties -> new WeaponOilItem(properties, OilType.PARALYTIC, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> PARALYTIC_OIL =
            ITEMS.registerItem("paralytic_oil", properties -> new WeaponOilItem(properties, OilType.PARALYTIC), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_HEMORRHAGE_OIL =
            ITEMS.registerItem("concentrated_hemorrhage_oil", properties -> new WeaponOilItem(properties, OilType.HEMORRHAGE, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> HEMORRHAGE_OIL =
            ITEMS.registerItem("hemorrhage_oil", properties -> new WeaponOilItem(properties, OilType.HEMORRHAGE), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_DISRUPTION_OIL =
            ITEMS.registerItem("concentrated_disruption_oil", properties -> new WeaponOilItem(properties, OilType.DISRUPTION, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> DISRUPTION_OIL =
            ITEMS.registerItem("disruption_oil", properties -> new WeaponOilItem(properties, OilType.DISRUPTION), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_WEAKENING_OIL =
            ITEMS.registerItem("concentrated_weakening_oil", properties -> new WeaponOilItem(properties, OilType.WEAKENING, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> WEAKENING_OIL =
            ITEMS.registerItem("weakening_oil", properties -> new WeaponOilItem(properties, OilType.WEAKENING), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_NULLIFICATION_OIL =
            ITEMS.registerItem("concentrated_nullification_oil", properties -> new WeaponOilItem(properties, OilType.NULLIFICATION, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> NULLIFICATION_OIL =
            ITEMS.registerItem("nullification_oil", properties -> new WeaponOilItem(properties, OilType.NULLIFICATION), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_WITHERING_OIL =
            ITEMS.registerItem("concentrated_withering_oil", properties -> new WeaponOilItem(properties, OilType.WITHERING, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> WITHERING_OIL =
            ITEMS.registerItem("withering_oil", properties -> new WeaponOilItem(properties, OilType.WITHERING), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> CONCENTRATED_BRITTLENESS_OIL =
            ITEMS.registerItem("concentrated_brittleness_oil", properties -> new WeaponOilItem(properties, OilType.BRITTLENESS, true), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));
    public static final DeferredItem<WeaponOilItem> BRITTLENESS_OIL =
            ITEMS.registerItem("brittleness_oil", properties -> new WeaponOilItem(properties, OilType.BRITTLENESS), properties -> properties.stacksTo(StackablePotions.MAX_BOTTLE_STACK));

    /** toolleveling:lunch_box, carries 3 stacks of food you can eat straight from it. */
    public static final DeferredItem<LunchBoxItem> LUNCH_BOX =
            ITEMS.registerItem("lunch_box", properties -> new LunchBoxItem(properties, false), properties -> properties.stacksTo(1));

    /** toolleveling:advanced_lunch_box, carries 9 stacks and can feed you by itself. */
    public static final DeferredItem<LunchBoxItem> ADVANCED_LUNCH_BOX =
            ITEMS.registerItem("advanced_lunch_box", properties -> new LunchBoxItem(properties, true), properties -> properties.stacksTo(1));

    /** toolleveling:lunch_box_upgrade, a shaped recipe that keeps the food and settings (data/toolleveling/recipe/advanced_lunch_box.json). */
    public static final Supplier<RecipeSerializer<ShapedRecipe>> LUNCH_BOX_UPGRADE =
            RECIPE_SERIALIZERS.register("lunch_box_upgrade", () -> LunchBoxUpgradeRecipe.SERIALIZER);

    /** toolleveling:tool_belt, carries 8 tools and swaps them with the tool you are holding. It doesn't burn, like netherite. */
    public static final DeferredItem<ToolBeltItem> TOOL_BELT =
            ITEMS.registerItem("tool_belt", ToolBeltItem::new, properties -> properties.stacksTo(1).fireResistant());

    /** toolleveling:utility_toolkit, opens crafting tables, anvils and other workstations without placing them. */
    public static final DeferredItem<UtilityToolkitItem> UTILITY_TOOLKIT =
            ITEMS.registerItem("utility_toolkit", UtilityToolkitItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));

    /** toolleveling:potion_vial, holds 8 drinks of one potion. */
    public static final DeferredItem<PotionFlaskItem> POTION_VIAL =
            ITEMS.registerItem("potion_vial", properties -> new PotionFlaskItem(properties, false), properties -> properties.stacksTo(1)
                    .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK));

    /** toolleveling:elixir, holds 16 drinks of one potion, and timed effects last 50% longer (PotionFlaskItem updates that from the config). */
    public static final DeferredItem<PotionFlaskItem> ELIXIR =
            ITEMS.registerItem("elixir", properties -> new PotionFlaskItem(properties, true), properties -> properties.stacksTo(1)
                    .component(DataComponents.POTION_DURATION_SCALE, 1.5F)
                    .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK));

    /** toolleveling:potion_charge, the "vial or elixir + potions" crafting recipe (data/toolleveling/recipe/potion_charge.json). */
    public static final Supplier<RecipeSerializer<PotionChargeRecipe>> POTION_CHARGE =
            RECIPE_SERIALIZERS.register("potion_charge", () -> PotionChargeRecipe.SERIALIZER);

    /** toolleveling:elixir_upgrade, a shaped recipe that keeps the vial's potion and charges (data/toolleveling/recipe/elixir.json). */
    public static final Supplier<RecipeSerializer<ShapedRecipe>> ELIXIR_UPGRADE =
            RECIPE_SERIALIZERS.register("elixir_upgrade", () -> ElixirUpgradeRecipe.SERIALIZER);

    /** toolleveling:upgrade_template, the smithing template that puts any upgrade card on a tool or armor piece. */
    public static final DeferredItem<SmithingTemplateItem> UPGRADE_TEMPLATE =
            ITEMS.registerItem("upgrade_template", properties -> new SmithingTemplateItem(
                    Component.translatable("item.toolleveling.upgrade_template.applies_to"),
                    Component.translatable("item.toolleveling.upgrade_template.ingredients"),
                    Component.translatable("item.toolleveling.upgrade_template.base_slot_description"),
                    Component.translatable("item.toolleveling.upgrade_template.additions_slot_description"),
                    // Faded pictures shown in the empty smithing slots (vanilla sprites)
                    List.of(Identifier.withDefaultNamespace("container/slot/pickaxe"),
                            Identifier.withDefaultNamespace("container/slot/chestplate")),
                    List.of(Identifier.withDefaultNamespace("container/slot/redstone_dust")),
                    properties));

    /** toolleveling:training_dummy, a target that counts your damage. Crafted, or bought from a Gearsmith (trainingdummy/TrainingDummy). */
    public static final DeferredItem<TrainingDummyItem> TRAINING_DUMMY =
            ITEMS.registerItem("training_dummy", TrainingDummyItem::new, properties -> properties.stacksTo(16));

    /** toolleveling:card_station, places the block that takes upgrade cards off gear (ModBlocks, cardstation/CardStationMenu). */
    public static final DeferredItem<BlockItem> CARD_STATION = ITEMS.registerSimpleBlockItem(ModBlocks.CARD_STATION);

    /** toolleveling:area_mining_card, adds 3x3 mining to a pickaxe in the smithing table. */
    public static final DeferredItem<Item> AREA_MINING_CARD =
            ITEMS.registerSimpleItem("area_mining_card", properties -> properties.stacksTo(16));

    /** toolleveling:area_mining_5x5_card, adds 5x5 mining to a diamond or netherite tool, and keeps 3x3 mining as a choice. */
    public static final DeferredItem<Item> AREA_MINING_5X5_CARD =
            ITEMS.registerSimpleItem("area_mining_5x5_card", properties -> properties.stacksTo(16));

    /** toolleveling:flight_card, adds elytra flight to a diamond or netherite chestplate in the smithing table. */
    public static final DeferredItem<Item> FLIGHT_CARD =
            ITEMS.registerSimpleItem("flight_card", properties -> properties.stacksTo(16));

    /** toolleveling:skybound_core, only used to craft the Creative Flight Card. */
    public static final DeferredItem<Item> SKYBOUND_CORE =
            ITEMS.registerSimpleItem("skybound_core", properties -> properties.stacksTo(16).rarity(Rarity.EPIC));

    /** toolleveling:creative_flight_card, adds creative flight to a chestplate that already has the Elytra Flight card. */
    public static final DeferredItem<Item> CREATIVE_FLIGHT_CARD =
            ITEMS.registerSimpleItem("creative_flight_card", properties -> properties.stacksTo(16).rarity(Rarity.EPIC));

    /** toolleveling:crash_guard_card, less damage from crashing while gliding (any helmet). */
    public static final DeferredItem<Item> CRASH_GUARD_CARD =
            ITEMS.registerSimpleItem("crash_guard_card", properties -> properties.stacksTo(16));

    /** toolleveling:advanced_crash_guard_card, the stronger one. Not craftable, only found in End City chests. */
    public static final DeferredItem<Item> ADVANCED_CRASH_GUARD_CARD =
            ITEMS.registerSimpleItem("advanced_crash_guard_card", properties -> properties.stacksTo(16).rarity(Rarity.RARE));

    /** toolleveling:ocean_card, longer breath, normal mining and faster swimming underwater (any helmet). */
    public static final DeferredItem<Item> OCEAN_CARD =
            ITEMS.registerSimpleItem("ocean_card", properties -> properties.stacksTo(16));

    /** toolleveling:divers_lens, an upgrade card that removes the fog underwater (any helmet). */
    public static final DeferredItem<Item> DIVERS_LENS =
            ITEMS.registerSimpleItem("divers_lens", properties -> properties.stacksTo(16));

    /** toolleveling:magnet_card, makes drops of blocks and mobs fly to you, and collects the loot of ranged kills at once (any tool, bow, crossbow or trident). */
    public static final DeferredItem<Item> MAGNET_CARD =
            ITEMS.registerSimpleItem("magnet_card", properties -> properties.stacksTo(16));

    public static final DeferredItem<Item> UNRAVELING_CARD =
            ITEMS.registerSimpleItem("unraveling_card", properties -> properties.stacksTo(16));
    public static final Supplier<RecipeSerializer<UnravelingRecipe>> UNRAVELING =
            RECIPE_SERIALIZERS.register("unraveling", () -> UnravelingRecipe.SERIALIZER);

    /** toolleveling:torch_card, lets a pickaxe place torches with right-click at the cost of durability. */
    public static final DeferredItem<Item> TORCH_CARD =
            ITEMS.registerSimpleItem("torch_card", properties -> properties.stacksTo(16));

    /** toolleveling:auto_smelt_card, smelts the drops of a pickaxe or shovel. Not craftable, only found in bastion chests. */
    public static final DeferredItem<Item> AUTO_SMELT_CARD =
            ITEMS.registerSimpleItem("auto_smelt_card", properties -> properties.stacksTo(16).rarity(Rarity.RARE));

    /** toolleveling:void_filter_card, destroys the drops you select (any tool). Not craftable, only found in stronghold and End City chests. */
    public static final DeferredItem<Item> VOID_FILTER_CARD =
            ITEMS.registerSimpleItem("void_filter_card", properties -> properties.stacksTo(16).rarity(Rarity.RARE));

    public static final DeferredItem<Item> MAGMA_WALKER_CARD =
            ITEMS.registerSimpleItem("magma_walker_card", properties -> properties.stacksTo(16));
    public static final DeferredItem<Item> MASTERY_CRYSTAL =
            ITEMS.registerSimpleItem("mastery_crystal", properties -> properties.stacksTo(64).rarity(Rarity.UNCOMMON));

    /** toolleveling:step_assist_card, lets boots walk straight up full blocks (any boots). */
    public static final DeferredItem<Item> STEP_ASSIST_CARD =
            ITEMS.registerSimpleItem("step_assist_card", properties -> properties.stacksTo(16));

    /** toolleveling:sniper_card, straight arrows and a spyglass zoom for crossbows. Crafted, or found in Ancient City chests. */
    public static final DeferredItem<Item> SNIPER_CARD =
            ITEMS.registerSimpleItem("sniper_card", properties -> properties.stacksTo(16).rarity(Rarity.EPIC));

    /** toolleveling:soulbound_card, keeps the item with you when you die (any gear or Curios item). Crafted, or found in Ancient City chests. */
    public static final DeferredItem<Item> SOULBOUND_CARD =
            ITEMS.registerSimpleItem("soulbound_card", properties -> properties.stacksTo(16).rarity(Rarity.EPIC));

    public static final DeferredItem<Item> MASTERY_FRAGMENT =
            ITEMS.registerSimpleItem("mastery_fragment", properties -> properties.stacksTo(64).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> BLANK_MASTERY_TOME =
            ITEMS.registerSimpleItem("blank_mastery_tome", properties -> properties.stacksTo(16));

    /** toolleveling:mastery_tome, gives a leveling item levels in the smithing table. It glows like an enchanted item. */
    public static final DeferredItem<Item> MASTERY_TOME =
            ITEMS.registerSimpleItem("mastery_tome", properties -> properties.stacksTo(16).rarity(Rarity.RARE)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    /** toolleveling:ancient_tome, one item for every enchantment: which one is stored on the stack. Found by brushing (tome/AncientTome). */
    public static final DeferredItem<Item> ANCIENT_TOME =
            ITEMS.registerSimpleItem("ancient_tome", properties -> properties.stacksTo(1).rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    /** toolleveling:mastery_tome_smithing, the smithing recipe: leveling item + Mastery Tome (data/toolleveling/recipe/mastery_tome_smithing.json). */
    public static final Supplier<RecipeSerializer<MasteryTomeRecipe>> MASTERY_TOME_SMITHING =
            RECIPE_SERIALIZERS.register("mastery_tome_smithing", () -> MasteryTomeRecipe.SERIALIZER);

    /** toolleveling:upgrade_smithing, the universal smithing recipe: template + item + card (data/toolleveling/recipe/card_upgrade.json). */
    public static final Supplier<RecipeSerializer<UpgradeSmithingRecipe>> UPGRADE_SMITHING =
            RECIPE_SERIALIZERS.register("upgrade_smithing", () -> UpgradeSmithingRecipe.SERIALIZER);
}
