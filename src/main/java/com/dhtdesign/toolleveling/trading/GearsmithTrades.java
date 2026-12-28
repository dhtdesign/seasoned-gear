package com.dhtdesign.toolleveling.trading;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModVillagers;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * What a Gearsmith (registry/ModVillagers) sells. The only thing it buys is amethyst shards. Most prices are in config/ToolConfig (section gearsmith),
 * the others are written out in addOffers and the methods below it.
 *
 * mixin/VillagerMixin calls addOffers when a Gearsmith gets its first trades and each time it reaches a new level.
 * The game saves the offers with the villager, so later config changes only count for new Gearsmiths and new levels.
 */
public class GearsmithTrades {

    /** How much a price moves with demand and with the player's reputation, the same as most of Minecraft's trades. */
    private static final float PRICE_MOVES = 0.05F;

    /** A card, and its switch in the config. Cards that are switched off are not sold. */
    private record TradedCard(Supplier<? extends Item> item, ModConfigSpec.BooleanValue enabled) {
    }

    /** A Journeyman sells one of these. */
    private static final List<TradedCard> JOURNEYMAN_CARDS = List.of(
            new TradedCard(ModItems.TORCH_CARD, ToolConfig.TORCH_ENABLED),
            new TradedCard(ModItems.STEP_ASSIST_CARD, ToolConfig.STEP_ASSIST_ENABLED));

    /** An Expert sells one of these. */
    private static final List<TradedCard> EXPERT_CARDS = List.of(
            new TradedCard(ModItems.MAGNET_CARD, ToolConfig.MAGNET_ENABLED),
            new TradedCard(ModItems.AREA_MINING_CARD, ToolConfig.AREA_MINING_ENABLED));

    /** A Novice sells one of these. */
    private static final List<Supplier<? extends Item>> STARTER_ITEMS = List.of(
            ModItems.CRUDE_REPAIR_KIT, ModItems.TOOL_BELT, ModItems.UTILITY_TOOLKIT, ModItems.QUIVER, ModItems.LUNCH_BOX); // LUNCH_BOX = the Lunch Bag

    /** Adds the trades of the level this villager has just reached. Does nothing for other professions. */
    public static void addOffers(Villager villager, ServerLevel level, MerchantOffers offers) {
        if (!villager.getVillagerData().profession().is(ModVillagers.GEARSMITH.getId())) return;
        RandomSource random = villager.getRandom();

        // The last two numbers of each trade: how often before the villager has to restock, and the villager's own XP per trade.
        switch (villager.getVillagerData().level()) {
            case 1 -> { // Novice
                int copper = between(ToolConfig.GEARSMITH_STARTER_COPPER_MIN.get(), ToolConfig.GEARSMITH_STARTER_COPPER_MAX.get(), random);
                // 5 XP: two of these bring the villager to Apprentice, because nobody needs a stack of Tool Belts.
                sell(offers, cost(Items.COPPER_INGOT, copper), Optional.empty(), new ItemStack(STARTER_ITEMS.get(random.nextInt(STARTER_ITEMS.size())).get()), 2, 5);
                sellRawMetal(offers, random);
                // Every Gearsmith has this one.
                sell(offers, cost(Items.EMERALD, ToolConfig.GEARSMITH_DUMMY_PRICE.get()), Optional.empty(), new ItemStack(ModItems.TRAINING_DUMMY.get()), 4, 2);
            }
            case 2 -> { // Apprentice
                sell(offers, cost(Items.COPPER_INGOT, ToolConfig.GEARSMITH_TEMPLATE_COPPER.get()), Optional.empty(), new ItemStack(ModItems.UPGRADE_TEMPLATE.get()), 6, 10);
                tradeRareMaterial(offers, random);
            }
            case 3 -> sellCard(offers, JOURNEYMAN_CARDS, cost(Items.SLIME_BALL, 10), random, 20);
            case 4 -> sellCard(offers, EXPERT_CARDS, cost(Items.DIAMOND, 1), random, 30);
            case 5 -> { // Master
                sell(offers, cost(Items.EMERALD, ToolConfig.GEARSMITH_GEAR_PRICE.get()), Optional.empty(), leveledGear(random), 1, 30);
                // Looking for a structure takes the server a moment, so not when the map isn't for sale.
                Optional<ItemCost> mapPrice = cost(Items.EMERALD, ToolConfig.GEARSMITH_MAP_PRICE.get());
                if (mapPrice.isPresent()) sell(offers, mapPrice, cost(Items.COMPASS, 1), treasureMap(level, villager.blockPosition(), random), 1, 30);
                // The only way to get a blank tome: it has no crafting recipe.
                if (ToolConfig.MASTERY_TOME_ENABLED.get()) sell(offers, cost(Items.ECHO_SHARD, 1), Optional.empty(), new ItemStack(ModItems.BLANK_MASTERY_TOME.get()), 3, 30);
            }
            default -> { }
        }
    }

    // ---------------- Selling ----------------

    /** A random number from lowest to highest. If the config has them the wrong way round, always the highest. */
    private static int between(int lowest, int highest, RandomSource random) {
        return random.nextIntBetweenInclusive(Math.min(lowest, highest), highest);
    }

    /** What the player pays: this many of an item. Empty when the config says 0, which means: no such trade. */
    private static Optional<ItemCost> cost(ItemLike item, int count) {
        return count > 0 ? Optional.of(new ItemCost(item, count)) : Optional.empty();
    }

    /**
     * The player gives one or two kinds of items and gets something for them. A trade has room for no more than two.
     * uses = how often before the villager has to restock.
     */
    private static void sell(MerchantOffers offers, Optional<ItemCost> price, Optional<ItemCost> extra, ItemStack item, int uses, int xp) {
        if (price.isEmpty() || item.isEmpty()) return;
        offers.add(new MerchantOffer(price.get(), extra, item, uses, xp, PRICE_MOVES));
    }

    /** A Novice's second trade: raw copper or raw iron. */
    private static void sellRawMetal(MerchantOffers offers, RandomSource random) {
        if (random.nextBoolean()) {
            sell(offers, cost(Items.EMERALD, 4), Optional.empty(), new ItemStack(Items.RAW_COPPER, between(8, 16, random)), 6, 2);
        } else {
            // 3 to 7 emeralds for 6 to 12 raw iron: a higher price also gives more iron. Otherwise 3 emeralds could buy 12,
            // and other villagers pay an emerald for every 4 iron ingots.
            int emeralds = between(3, 7, random);
            sell(offers, cost(Items.EMERALD, emeralds), Optional.empty(), new ItemStack(Items.RAW_IRON, 6 + (emeralds - 3) * 6 / 4), 6, 2);
        }
    }

    /** An Apprentice's second trade: buys amethyst shards, or sells a rabbit's foot or a phantom membrane. */
    private static void tradeRareMaterial(MerchantOffers offers, RandomSource random) {
        switch (random.nextInt(3)) {
            case 0 -> sell(offers, cost(Items.AMETHYST_SHARD, 4), Optional.empty(), new ItemStack(Items.EMERALD), 12, 5);
            case 1 -> sell(offers, cost(Items.EMERALD, between(8, 28, random)), Optional.empty(), new ItemStack(Items.RABBIT_FOOT), 3, 10);
            default -> sell(offers, cost(Items.EMERALD, between(35, 64, random)), Optional.empty(), new ItemStack(Items.PHANTOM_MEMBRANE), 3, 10);
        }
    }

    /** Sells one of these cards, if any of them is switched on. */
    private static void sellCard(MerchantOffers offers, List<TradedCard> cards, Optional<ItemCost> extra, RandomSource random, int xp) {
        List<TradedCard> pool = cards.stream().filter(card -> card.enabled().get()).toList();
        if (pool.isEmpty()) return;
        ItemStack card = new ItemStack(pool.get(random.nextInt(pool.size())).item().get());
        sell(offers, cost(Items.EMERALD, ToolConfig.GEARSMITH_CARD_PRICE.get()), extra, card, 2, xp);
    }

    // ---------------- The Master's trades ----------------

    /** What a Master can sell: the diamond version of each tool, weapon and armor piece, and the gear that has no tiers. */
    private static List<Item> gearPool() {
        List<List<Item>> kinds = new ArrayList<>(List.of(
                ToolProgression.PICKAXE_TIERS, ToolProgression.AXE_TIERS, ToolProgression.SHOVEL_TIERS, ToolProgression.HOE_TIERS,
                ToolProgression.SWORD_TIERS, ToolProgression.SPEAR_TIERS));
        for (ArmorPiece piece : ArmorPiece.all()) kinds.add(piece.tiers());

        List<Item> pool = new ArrayList<>();
        for (List<Item> tiers : kinds) pool.add(tiers.get(ToolProgression.DIAMOND_TIER));
        // No diamond version. Remove a line's item here if Gearsmiths shouldn't sell it.
        pool.addAll(List.of(Items.BOW, Items.CROSSBOW, Items.SHIELD, Items.FISHING_ROD, Items.SHEARS, Items.BRUSH, Items.TRIDENT));
        return pool;
    }

    /** A random piece of that gear with a random level, and the perks of that level. */
    private static ItemStack leveledGear(RandomSource random) {
        List<Item> pool = gearPool();
        ItemStack gear = new ItemStack(pool.get(random.nextInt(pool.size())));
        ToolProgression.setLevel(gear, between(ToolConfig.GEARSMITH_GEAR_MIN_LEVEL.get(), ToolConfig.GEARSMITH_GEAR_MAX_LEVEL.get(), random));
        return gear;
    }

    /** A map to a Bastion Remnant or an Ancient City. If there is none of the first kind nearby it tries the other, and then gives up (empty). */
    private static ItemStack treasureMap(ServerLevel level, BlockPos from, RandomSource random) {
        boolean bastionFirst = random.nextBoolean();
        ItemStack map = bastionFirst ? bastionMap(level, from) : ancientCityMap(level, from);
        if (!map.isEmpty()) return map;
        return bastionFirst ? ancientCityMap(level, from) : bastionMap(level, from);
    }

    private static ItemStack ancientCityMap(ServerLevel level, BlockPos from) {
        return mapTo(level, from, Level.OVERWORLD, BuiltinStructures.ANCIENT_CITY, new ItemStack(Items.BURIED_ANCIENT_CITY_MAP), MapDecorationTypes.ANCIENT_CITY);
    }

    private static ItemStack bastionMap(ServerLevel level, BlockPos from) {
        // Minecraft has no bastion map of its own, so this is a normal map with a name and a red cross.
        ItemStack map = new ItemStack(Items.FILLED_MAP);
        map.set(DataComponents.ITEM_NAME, Component.translatable("toolleveling.bastion_map"));
        return mapTo(level, from, Level.NETHER, BuiltinStructures.BASTION_REMNANT, map, MapDecorationTypes.RED_X);
    }

    /**
     * Marks the nearest one that is not on another map yet, the way Minecraft's own treasure maps do. The structure can be in another
     * dimension than the villager: then it starts looking where a Nether portal next to the villager would lead.
     */
    private static ItemStack mapTo(ServerLevel villagerLevel, BlockPos from, ResourceKey<Level> dimension, ResourceKey<Structure> structure,
                                   ItemStack map, Holder<MapDecorationType> marker) {
        ServerLevel level = villagerLevel.getServer().getLevel(dimension);
        Optional<Holder.Reference<Structure>> target = villagerLevel.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(structure);
        if (level == null || target.isEmpty()) return ItemStack.EMPTY;

        double scale = DimensionType.getTeleportationScale(villagerLevel.dimensionType(), level.dimensionType());
        BlockPos start = BlockPos.containing(from.getX() * scale, from.getY(), from.getZ() * scale);
        // 100 = how far to look, the same as a cartographer's maps
        BlockPos found = level.findNearestMapStructure(HolderSet.direct(target.get()), start, 100, true);
        if (found == null) return ItemStack.EMPTY;

        MapItem.applyNewSavedData(level, map, found.getX(), found.getZ(), (byte) 2, true, true);
        // Draws the coastlines. The Nether has none.
        if (!level.dimensionType().hasCeiling()) MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, found, "+", marker);
        return map;
    }
}
