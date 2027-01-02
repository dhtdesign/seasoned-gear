package com.dhtdesign.toolleveling.tools;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.advancement.ModAdvancement;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.axe.AxePerk;
import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import com.dhtdesign.toolleveling.tools.brush.BrushPerk;
import com.dhtdesign.toolleveling.tools.fishingrod.FishingPerk;
import com.dhtdesign.toolleveling.tools.hoe.HoePerk;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.dhtdesign.toolleveling.tools.pick.PickaxePerk;
import com.dhtdesign.toolleveling.tools.pick.VeinShape;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.tools.trident.TridentPerk;
import com.dhtdesign.toolleveling.upgrade.CardTooltip;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The leveling rules shared by every leveling tool.
 *
 * - Levels never reset. Stone (leather for armor) covers levels 0-5, copper 5-10, iron 10-20, diamond 20-40, netherite 40-50.
 * - Every level costs 8% more XP than the one before.
 * - Levels ending in 5 give a durability perk; levels ending in 0 give a speed perk (not on hoes). Perks stack and are kept.
 * - Pickaxe: levels 5, 10, 15 ... 45 let Vein Miner mine more ores at once. Level 50 adds all other blocks and tunnels (see VeinMiner).
 *   Five more perks save durability, detect ores, find minerals and treasure, and help underwater and in the air (see PickaxePerk).
 * - Axe: level 30 unlocks the Lumberjack ability, which fells whole natural trees (see Lumberjack).
 *   From level 10, sneak + right-click strips several connected logs at once (see BarkStripper).
 *   Four more perks save durability, give more saplings and logs, and replant trees (see AxePerk).
 * - Shovel: level 30 unlocks Column Clearer, which brings down natural sand and gravel columns (see ColumnClearer).
 *   Level 50 gives it the pickaxe's Vein Miner, with all shapes (see VeinMiner).
 * - Hoe: right-click harvests ripe crops, in a bigger square at levels 4, 8, 20 and 30. Mass Planting replants them.
 *   Level 25 unlocks Green Thumb: harvesting sometimes makes a nearby crop grow (see HoeEvents).
 *   Five more perks save seeds, plant and fertilize whole squares, protect farmland and give extra crops (see HoePerk).
 * - Sword: more damage and faster swings (see SwordEvents), plus perks of its own (see SwordPerk).
 * - Spear: levels like a sword, with the same shared perks (see SwordEvents), plus four perks of its own (see SpearPerk).
 * - Fishing rod: one tier (0-50); levels ending in 0 give faster bites and more luck, and it has six perks (see FishingPerk).
 * - Shears: one tier (0-50) too. They cut faster at levels ending in 0 and have four perks (see ShearsPerk).
 * - Brush: one tier (0-50) too. It brushes faster at levels ending in 0 and has five perks (see BrushPerk).
 * - Trident: one tier (0-50) too. XP and XP cost like a sword, more damage at levels ending in 0, and five perks (see TridentPerk).
 * - Everything else with durability, also from other mods: one tier (0-50), only more durability and armor, no perks (see OtherGear).
 * - At the tier's top level: sneak + right-click with the next tier's material in the offhand to upgrade.
 *
 * All the numbers are in config/ToolConfig.java (and the in-game config file).
 */
public class ToolProgression {
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> XP_BOSSES =
            net.minecraft.tags.TagKey.create(Registries.ENTITY_TYPE, ToolLeveling.id("weapon_xp_bosses"));

    public static double killXp(LivingEntity victim, double rate) {
        return victim.getMaxHealth() * rate * (victim.is(XP_BOSSES) ? ToolConfig.BOSS_KILL_XP.get() : 1.0);
    }


    // ---------------- Tool lists (the numbers live in config/ToolConfig) ----------------

    /** Upgrade order for each tool. Items in no list can level up too, but without perks: see OtherGear. Every list uses the same tier order. */
    public static final List<Item> PICKAXE_TIERS = List.of(
            Items.STONE_PICKAXE, Items.COPPER_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE);
    public static final List<Item> AXE_TIERS = List.of(
            Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE);
    public static final List<Item> SHOVEL_TIERS = List.of(
            Items.STONE_SHOVEL, Items.COPPER_SHOVEL, Items.IRON_SHOVEL, Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL);
    public static final List<Item> HOE_TIERS = List.of(
            Items.STONE_HOE, Items.COPPER_HOE, Items.IRON_HOE, Items.DIAMOND_HOE, Items.NETHERITE_HOE);
    /** Shields have no tiers: one item, its own level cap (shieldMaxLevel), no upgrade. */
    public static final List<Item> SHIELD_TIERS = List.of(Items.SHIELD);
    /** Bows and crossbows: like shields, one item each, their own level cap (bowMaxLevel), no upgrade. */
    public static final List<Item> BOW_TIERS = List.of(Items.BOW);
    public static final List<Item> CROSSBOW_TIERS = List.of(Items.CROSSBOW);
    /** Fishing rods: one item too, their own level cap (fishingRodMaxLevel), no upgrade. */
    public static final List<Item> FISHING_ROD_TIERS = List.of(Items.FISHING_ROD);
    /** Shears: one item too, their own level cap (shearsMaxLevel), no upgrade. */
    public static final List<Item> SHEARS_TIERS = List.of(Items.SHEARS);
    /** Brushes: one item too, their own level cap (brushMaxLevel), no upgrade. */
    public static final List<Item> BRUSH_TIERS = List.of(Items.BRUSH);
    /** Tridents: one item too, their own level cap (tridentMaxLevel), no upgrade. */
    public static final List<Item> TRIDENT_TIERS = List.of(Items.TRIDENT);
    public static final List<Item> SWORD_TIERS = List.of(
            Items.STONE_SWORD, Items.COPPER_SWORD, Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD);
    public static final List<Item> SPEAR_TIERS = List.of(
            Items.STONE_SPEAR, Items.COPPER_SPEAR, Items.IRON_SPEAR, Items.DIAMOND_SPEAR, Items.NETHERITE_SPEAR);

    /** Position of diamond in the tier lists above (0 = stone or leather, 1 = copper, 2 = iron, 3 = diamond, 4 = netherite). */
    public static final int DIAMOND_TIER = 3;

    // ---------------- Config values ----------------

    /** Top level of tier `index` (0 = stone or leather, 1 = copper ... 4 = netherite). */
    public static int tierMaxLevelAt(int index) {
        return switch (index) {
            case 0 -> ToolConfig.STONE_MAX_LEVEL.get();
            case 1 -> ToolConfig.COPPER_MAX_LEVEL.get();
            case 2 -> ToolConfig.IRON_MAX_LEVEL.get();
            case 3 -> ToolConfig.DIAMOND_MAX_LEVEL.get();
            default -> ToolConfig.NETHERITE_MAX_LEVEL.get();
        };
    }

    /** Item needed in the offhand to upgrade INTO tier `index` (1 = copper, 2 = iron, 3 = diamond, 4 = netherite). */
    public static Item upgradeMaterial(int index) {
        String id = switch (index) {
            case 1 -> ToolConfig.COPPER_UPGRADE_ITEM.get();
            case 2 -> ToolConfig.IRON_UPGRADE_ITEM.get();
            case 3 -> ToolConfig.DIAMOND_UPGRADE_ITEM.get();
            case 4 -> ToolConfig.NETHERITE_UPGRADE_ITEM.get();
            default -> "minecraft:air";
        };
        Identifier key = Identifier.tryParse(id);
        return key == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(key);
    }

    /** How many of that item the upgrade INTO tier `index` uses. */
    public static int upgradeCount(int index) {
        return switch (index) {
            case 1 -> ToolConfig.COPPER_UPGRADE_COUNT.get();
            case 2 -> ToolConfig.IRON_UPGRADE_COUNT.get();
            case 3 -> ToolConfig.DIAMOND_UPGRADE_COUNT.get();
            case 4 -> ToolConfig.NETHERITE_UPGRADE_COUNT.get();
            default -> 0;
        };
    }

    public static float durabilityBonus() { return ToolConfig.DURABILITY_BONUS.get().floatValue(); }
    /** Extra max durability per durability perk for this item. Fishing rods, shears and brushes have their own, bigger bonus. */
    public static float durabilityBonus(ItemStack stack) {
        if (isFishingRod(stack)) return ToolConfig.FISHING_DURABILITY_BONUS.get().floatValue();
        if (isBrush(stack)) return ToolConfig.BRUSH_DURABILITY_BONUS.get().floatValue();
        return isShears(stack) ? ToolConfig.SHEARS_DURABILITY_BONUS.get().floatValue() : durabilityBonus();
    }
    public static float speedBonus() { return ToolConfig.SPEED_BONUS.get().floatValue(); }
    public static int lumberjackLevel() { return ToolConfig.LUMBERJACK_LEVEL.get(); }
    public static int columnClearerLevel() { return ToolConfig.COLUMN_CLEARER_LEVEL.get(); }
    public static int brokenAt() { return ToolConfig.BROKEN_AT_USES_LEFT.get(); }

    /** XP needed to go from `level` to `level + 1`. */
    public static int xpForNextLevel(int level) {
        return (int) Math.round(ToolConfig.FIRST_LEVEL_XP.get() * Math.pow(ToolConfig.XP_GROWTH.get(), level));
    }

    /** XP this tool needs for its next level. Swords, spears and tridents need more (they also absorb XP from mob orbs). */
    public static int xpForNextLevel(ItemStack stack, int level) {
        int base = xpForNextLevel(level);
        return isMeleeWeapon(stack) || isTrident(stack) || OtherGear.isMeleeWeapon(stack) ? (int) Math.round(base * ToolConfig.SWORD_XP_COST_MULTIPLIER.get()) : base;
    }

    // ---------------- Which tool is this? ----------------

    /** A leveling item: the tier list it belongs to and its place in that list. */
    private record Tier(List<Item> tiers, int index) {}

    /**
     * Every leveling item with its tier. This is asked many times per tick and per frame, so instead of searching all the
     * lists each time, they are put in one map. (In a class of its own, so it's made the first time it's needed.)
     */
    private static class Tiers {
        private static final Map<Item, Tier> BY_ITEM = new HashMap<>();

        static {
            for (List<Item> tiers : List.of(PICKAXE_TIERS, AXE_TIERS, SHOVEL_TIERS, HOE_TIERS, SWORD_TIERS, SPEAR_TIERS,
                    SHIELD_TIERS, BOW_TIERS, CROSSBOW_TIERS, FISHING_ROD_TIERS, SHEARS_TIERS, BRUSH_TIERS, TRIDENT_TIERS)) {
                add(tiers);
            }
            for (ArmorPiece piece : ArmorPiece.all()) add(piece.tiers());
        }

        private static void add(List<Item> tiers) {
            for (int i = 0; i < tiers.size(); i++) BY_ITEM.put(tiers.get(i), new Tier(tiers, i));
        }
    }

    /** The tier list this item belongs to, or an empty list if it isn't a leveling tool. */
    public static List<Item> tiersFor(Item item) {
        Tier tier = Tiers.BY_ITEM.get(item);
        return tier == null ? List.of() : tier.tiers();
    }

    /** 0 = stone or leather, 1 = copper, 2 = iron, 3 = diamond, 4 = netherite, -1 = not a leveling tool. */
    public static int tierIndex(Item item) {
        Tier tier = Tiers.BY_ITEM.get(item);
        return tier == null ? -1 : tier.index();
    }

    /** Is this item in that tier list? */
    private static boolean isIn(List<Item> tiers, ItemStack stack) {
        return tiersFor(stack.getItem()) == tiers;
    }

    /**
     * Every stone, copper, iron, diamond and netherite pickaxe, axe, shovel, hoe, sword and spear levels up.
     * A freshly crafted tool starts at level 0 and can level up to its tier's top level
     * (iron 20, diamond 40, netherite 50), earning all the perks on the way.
     * Other gear with durability, also from other mods, levels up to 50 (see OtherGear).
     */
    public static boolean isLevelingTool(ItemStack stack) {
        return tierIndex(stack.getItem()) >= 0 || OtherGear.isOtherGear(stack);
    }

    /** True once the tool has earned any XP or levels (it then carries our data). */
    public static boolean hasProgress(ItemStack stack) {
        return isLevelingTool(stack) && stack.has(ModComponents.TOOL_PROGRESS.get());
    }

    /** True until the first XP or level, such as a freshly crafted item. Its tooltip says nothing about leveling yet. */
    public static boolean isUnused(ItemStack stack) {
        ToolProgress progress = getProgress(stack);
        return progress.level() <= 0 && progress.xp() <= 0;
    }

    /** Leveling armor with perks (helmet, chestplate, leggings, boots). Other armor: OtherGear.isArmor. */
    public static boolean isArmor(ItemStack stack) {
        return isLevelingTool(stack) && ArmorPiece.of(stack) != null;
    }

    /** A leveling pickaxe, axe, shovel, hoe, sword or spear (not armor). */
    public static boolean isTool(ItemStack stack) {
        return isLevelingTool(stack) && !isArmor(stack) && !OtherGear.isArmor(stack);
    }

    /** A broken pickaxe, axe, shovel, hoe, shears, sword, spear or trident, or a broken tool from other mods: it can't mine or attack until repaired. */
    public static boolean isBrokenTool(ItemStack stack) {
        return (isPickaxe(stack) || isAxe(stack) || isShovel(stack) || isHoe(stack) || isShears(stack) || isMeleeWeapon(stack) || isTrident(stack) || OtherGear.isTool(stack)) && isBroken(stack);
    }

    /** A leveling bow or crossbow. */
    public static boolean isBow(ItemStack stack) {
        return isIn(BOW_TIERS, stack) || isIn(CROSSBOW_TIERS, stack);
    }

    /** A leveling bow, not a crossbow: only these have the special perks in BowPerk. */
    public static boolean isNormalBow(ItemStack stack) {
        return isIn(BOW_TIERS, stack);
    }

    /** Bows/crossbows: how much faster they draw (1.0 = normal), from the perks at levels ending in 0. */
    public static float drawSpeedMultiplier(ItemStack stack) {
        if (!isBow(stack)) return 1.0f;
        return 1.0f + ToolConfig.BOW_DRAW_SPEED_BONUS.get().floatValue() * getProgress(stack).milestones();
    }

    /** The same for this player or mob, but a crossbow never loads in fewer ticks than crossbowMinLoadTicks, also with Quick Charge IV. */
    public static float drawSpeedMultiplier(ItemStack stack, LivingEntity holder) {
        float multiplier = drawSpeedMultiplier(stack);
        if (multiplier <= 1.0f || !isIn(CROSSBOW_TIERS, stack)) return multiplier;
        float most = CrossbowItem.getChargeDuration(stack, holder) / (float) ToolConfig.CROSSBOW_MIN_LOAD_TICKS.get();
        return Math.max(1.0f, Math.min(multiplier, most));
    }

    /** Bows/crossbows: arrow damage multiplier. +15% per milestone, each on top of the last (1.15, 1.32, 1.52 ...). */
    public static double arrowDamageMultiplier(ItemStack stack) {
        if (!isBow(stack)) return 1.0;
        return Math.pow(1.0 + ToolConfig.BOW_DAMAGE_BONUS.get(), getProgress(stack).milestones());
    }

    /** An arrow's own damage before its flying speed and enchantments, same as in vanilla. */
    public static final double ARROW_BASE_DAMAGE = 2.0;

    /**
     * The perk multiplier for a shot that also has enchantment damage. The perk raises the arrow's own damage in full, but only
     * bowPowerPerkShare (0 = nothing) of what Power added, so the two don't multiply each other into huge numbers.
     * perk = arrowDamageMultiplier, enchantDamage = what the enchantments add to the arrow's own 2 damage (Power V = 3).
     */
    public static double arrowDamageMultiplier(double perk, double enchantDamage) {
        if (enchantDamage <= 0) return perk;
        double raised = ARROW_BASE_DAMAGE + enchantDamage * ToolConfig.BOW_POWER_PERK_SHARE.get();
        return 1.0 + (perk - 1.0) * raised / (ARROW_BASE_DAMAGE + enchantDamage);
    }

    public static boolean isFishingRod(ItemStack stack) {
        return isIn(FISHING_ROD_TIERS, stack);
    }

    /** Fishing rods: how much faster fish bite (1.0 = normal), from the perks at levels ending in 0. */
    public static float biteSpeedMultiplier(ItemStack stack) {
        if (!isFishingRod(stack)) return 1.0f;
        return 1.0f + ToolConfig.FISHING_BITE_SPEED_BONUS.get().floatValue() * getProgress(stack).milestones();
    }

    /** Fishing rods: extra luck from the same perks. +1 = one level of Luck of the Sea. */
    public static double fishingLuck(ItemStack stack) {
        if (!isFishingRod(stack)) return 0;
        return ToolConfig.FISHING_LUCK_BONUS.get() * getProgress(stack).milestones();
    }

    /** 0.01 -> "1%", 0.005 -> "0.5%", 0.0005 -> "0.05%". Below 1% it shows two decimals. */
    public static String percent(double share) {
        double value = share < 0.01 ? Math.round(share * 10000) / 100.0 : Math.round(share * 1000) / 10.0;
        return (value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value)) + "%";
    }

    public static boolean isShield(ItemStack stack) {
        return isIn(SHIELD_TIERS, stack);
    }

    public static boolean isShears(ItemStack stack) {
        return isIn(SHEARS_TIERS, stack);
    }

    public static boolean isBrush(ItemStack stack) {
        return isIn(BRUSH_TIERS, stack);
    }

    /** Brushes: how much faster they brush (1.0 = normal), from the perks at levels ending in 0. */
    public static float brushSpeedMultiplier(ItemStack stack) {
        return isBrush(stack) ? 1.0f + speedBonus() * getProgress(stack).milestones() : 1.0f;
    }

    public static boolean isPickaxe(ItemStack stack) {
        return isIn(PICKAXE_TIERS, stack);
    }

    public static boolean isAxe(ItemStack stack) {
        return isIn(AXE_TIERS, stack);
    }

    public static boolean isShovel(ItemStack stack) {
        return isIn(SHOVEL_TIERS, stack);
    }

    public static boolean isHoe(ItemStack stack) {
        return isIn(HOE_TIERS, stack);
    }

    public static boolean isSword(ItemStack stack) {
        return isIn(SWORD_TIERS, stack);
    }

    public static boolean isSpear(ItemStack stack) {
        return isIn(SPEAR_TIERS, stack);
    }

    /** Not a "melee weapon" here: tridents get no swing speed, and their damage bonus also counts for throws (see TridentEvents). */
    public static boolean isTrident(ItemStack stack) {
        return isIn(TRIDENT_TIERS, stack);
    }

    /** A leveling sword or spear: they share their XP rules and their damage and swing speed perks. */
    public static boolean isMeleeWeapon(ItemStack stack) {
        return isSword(stack) || isSpear(stack);
    }

    /** Netherite (leveling) swords have Lifesteal. Spears don't. The player can switch it off: see SwordPerk.LIFESTEAL.isOn. */
    public static boolean hasLifesteal(ItemStack stack) {
        return isSword(stack) && tierIndex(stack.getItem()) == DIAMOND_TIER + 1
                && ToolConfig.LIFESTEAL_ENABLED.get() && ToolConfig.SWORD_LIFESTEAL.get() > 0;
    }

    // ---------------- Helpers ----------------

    public static ToolProgress getProgress(ItemStack stack) {
        return stack.getOrDefault(ModComponents.TOOL_PROGRESS.get(), ToolProgress.EMPTY);
    }

    /** Highest level for this tool's tier (stone and leather 5, copper 10, iron 20, diamond 40, netherite 50), or for items without tiers. */
    public static int tierMaxLevel(Item item) {
        List<Item> tiers = tiersFor(item);
        if (tiers.isEmpty()) return ToolConfig.OTHER_GEAR_MAX_LEVEL.get();
        if (tiers == SHIELD_TIERS) return ToolConfig.SHIELD_MAX_LEVEL.get();
        if (tiers == BOW_TIERS || tiers == CROSSBOW_TIERS) return ToolConfig.BOW_MAX_LEVEL.get();
        if (tiers == FISHING_ROD_TIERS) return ToolConfig.FISHING_ROD_MAX_LEVEL.get();
        if (tiers == SHEARS_TIERS) return ToolConfig.SHEARS_MAX_LEVEL.get();
        if (tiers == BRUSH_TIERS) return ToolConfig.BRUSH_MAX_LEVEL.get();
        if (tiers == TRIDENT_TIERS) return ToolConfig.TRIDENT_MAX_LEVEL.get();
        return tierMaxLevelAt(Math.max(0, tierIndex(item)));
    }

    /** The tool's level. Every tool starts at 0, whatever its tier; levels are capped at the tier's top level. */
    public static int getLevel(ItemStack stack) {
        if (!isLevelingTool(stack)) return 0;
        return Math.min(getProgress(stack).level(), tierMaxLevel(stack.getItem()));
    }

    /** Mining speed multiplier (1.0 = normal). Swords and spears get swing speed instead (see SwordEvents), hoes get no speed at all. */
    public static float speedMultiplier(ItemStack stack) {
        if (!isPickaxe(stack) && !isAxe(stack) && !isShovel(stack) && !isShears(stack)) return 1.0f;
        return 1.0f + speedBonus() * getProgress(stack).milestones();
    }

    /** How many blocks Vein Miner mines at once at this pickaxe level, with the one you hit (1 = not unlocked). */
    public static int veinSizeAt(int level) {
        if (level < ToolConfig.VEIN_MINER_UNLOCK_LEVEL.get()) return 1;
        // (List<?> + Number: the config file may store numbers as Integer or Long)
        List<?> levels = ToolConfig.VEIN_MINER_LEVELS.get();
        List<?> sizes = ToolConfig.VEIN_MINER_SIZES.get();
        int size = ((Number) sizes.get(0)).intValue();
        for (int i = 1; i < Math.min(levels.size(), sizes.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) size = ((Number) sizes.get(i)).intValue();
        }
        return Math.max(1, Math.min(size, ToolConfig.VEIN_MINER_MAX_BLOCKS.get()));
    }

    /** Pickaxes and shovels: how many blocks Vein Miner can mine at once (1 = not unlocked). Shovels get it later, with the same number of blocks. */
    public static int veinSize(ItemStack stack) {
        if (isShovel(stack)) {
            boolean unlocked = ToolConfig.SHOVEL_VEIN_MINER_ENABLED.get() && getLevel(stack) >= ToolConfig.SHOVEL_VEIN_MINER_LEVEL.get();
            return unlocked ? veinSizeAt(getLevel(stack)) : 1;
        }
        if (!isPickaxe(stack) || !ToolConfig.VEIN_MINER_ENABLED.get()) return 1;
        return veinSizeAt(getLevel(stack));
    }

    /** Does Vein Miner also mine blocks that aren't ores? Pickaxes need a higher level for that, shovels do it from the start. */
    public static boolean veinMinesAllBlocks(ItemStack stack) {
        return veinSize(stack) > 1 && (isShovel(stack) || getLevel(stack) >= ToolConfig.VEIN_MINER_ALL_BLOCKS_LEVEL.get());
    }

    /** Axe only: has this axe unlocked Lumberjack (level 30 or higher)? */
    public static boolean hasLumberjack(ItemStack stack) {
        return isAxe(stack) && ToolConfig.LUMBERJACK_ENABLED.get() && getLevel(stack) >= lumberjackLevel();
    }

    /** Axe only: Lumberjack unlocked and switched on. */
    public static boolean lumberjackActive(ItemStack stack) {
        return hasLumberjack(stack) && !getProgress(stack).abilityOff();
    }

    /** Axe only: how many connected logs Bark Stripper strips at once (1 = not unlocked, or turned off on this server). */
    public static int barkStripperSize(ItemStack stack) {
        return isAxe(stack) && ToolConfig.BARK_STRIPPER_ENABLED.get() ? barkStripperSizeAt(getLevel(stack)) : 1;
    }

    private static int barkStripperSizeAt(int level) {
        List<?> levels = ToolConfig.BARK_STRIPPER_LEVELS.get();
        List<?> sizes = ToolConfig.BARK_STRIPPER_SIZES.get();
        int size = 1;
        for (int i = 0; i < Math.min(levels.size(), sizes.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) size = Math.max(size, ((Number) sizes.get(i)).intValue());
        }
        return Math.min(size, 1024); // whatever the config says, so one click can't freeze the game
    }

    /** The axe level that unlocks Bark Stripper. */
    public static int barkStripperLevel() {
        return ((List<?>) ToolConfig.BARK_STRIPPER_LEVELS.get()).stream().mapToInt(n -> ((Number) n).intValue()).min().orElse(0);
    }

    /** Axe only: has this axe unlocked Bark Stripper (level 10 or higher)? */
    public static boolean hasBarkStripper(ItemStack stack) {
        return barkStripperSize(stack) > 1;
    }

    /** Axe only: Bark Stripper unlocked and switched on. */
    public static boolean barkStripperActive(ItemStack stack) {
        return hasBarkStripper(stack) && stack.getOrDefault(ModComponents.BARK_STRIPPER.get(), true);
    }

    /** Shovel only: has this shovel unlocked Column Clearer (level 30 or higher)? */
    public static boolean hasColumnClearer(ItemStack stack) {
        return isShovel(stack) && ToolConfig.COLUMN_CLEARER_ENABLED.get() && getLevel(stack) >= columnClearerLevel();
    }

    /** Shovel only: Column Clearer unlocked and switched on. */
    public static boolean columnClearerActive(ItemStack stack) {
        return hasColumnClearer(stack) && !getProgress(stack).abilityOff();
    }

    /** Hoe only: right-click harvesting is allowed (every leveling hoe has it from level 0). */
    public static boolean canHarvest(ItemStack stack) {
        return isHoe(stack) && ToolConfig.isLoaded() && ToolConfig.HOE_HARVEST_ENABLED.get();
    }

    /** Hoe only: has this hoe unlocked Area Harvest (level 4 or higher)? Before that, right-click harvests only the crop you click. */
    public static boolean hasAreaHarvest(ItemStack stack) {
        return canHarvest(stack) && harvestSizeAt(getLevel(stack)) > 1;
    }

    /** Hoe only: Area Harvest unlocked and switched on. */
    public static boolean areaHarvestActive(ItemStack stack) {
        return hasAreaHarvest(stack) && !getProgress(stack).abilityOff();
    }

    /** The hoe level that unlocks Area Harvest. */
    public static int areaHarvestLevel() {
        return SpearPerk.firstLevel(ToolConfig.AREA_HARVEST_LEVELS.get());
    }

    /** Hoe only: width of the square one right-click harvests (1 = just the crop you click, 3 = 3x3 ...). */
    public static int harvestSize(ItemStack stack) {
        return areaHarvestActive(stack) ? harvestSizeAt(getLevel(stack)) : 1;
    }

    /** Hoe only: has this hoe unlocked Green Thumb (level 25 or higher)? */
    public static boolean hasGreenThumb(ItemStack stack) {
        return isHoe(stack) && ToolConfig.isLoaded() && ToolConfig.GREEN_THUMB_ENABLED.get()
                && ToolConfig.GREEN_THUMB_CHANCE.get() > 0 && getLevel(stack) >= ToolConfig.GREEN_THUMB_LEVEL.get();
    }

    private static int harvestSizeAt(int level) {
        List<?> levels = ToolConfig.AREA_HARVEST_LEVELS.get();
        List<?> sizes = ToolConfig.AREA_HARVEST_SIZES.get();
        int size = 1;
        for (int i = 0; i < Math.min(levels.size(), sizes.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) size = Math.max(size, ((Number) sizes.get(i)).intValue());
        }
        // The crop you click is the middle, so the width is always odd. At most 15x15, whatever the config says.
        return Math.min(size, 15) / 2 * 2 + 1;
    }

    public static Item nextTier(Item item) {
        List<Item> tiers = tiersFor(item);
        int index = tiers.indexOf(item);
        if (index < 0 || index + 1 >= tiers.size()) return null;
        return tiers.get(index + 1);
    }

    public static boolean canUpgrade(ItemStack stack) {
        return isLevelingTool(stack) && getLevel(stack) >= tierMaxLevel(stack.getItem()) && nextTier(stack.getItem()) != null;
    }

    /** True at the very top: the last tier's highest level (netherite 50), with nothing left to upgrade to. */
    public static boolean isAtHighestLevel(ItemStack stack) {
        return isLevelingTool(stack) && nextTier(stack.getItem()) == null && getLevel(stack) >= tierMaxLevel(stack.getItem());
    }

    /** Sets max durability to the item's normal value, plus the bonus from all durability perks earned. */
    public static void applyDurabilityPerk(ItemStack stack) {
        int base = stack.getOrDefault(ModComponents.BASE_DURABILITY.get(), 0);
        if (base <= 0) base = stack.getItem().getDefaultInstance().getMaxDamage();
        int bonus = Math.round(base * durabilityBonus(stack) * getProgress(stack).durabilityPerks());
        stack.set(DataComponents.MAX_DAMAGE, base + bonus);
    }

    /** The max durability this item would have without our durability perks. */
    public static int durabilityWithoutPerks(ItemStack stack) {
        int base = stack.getOrDefault(ModComponents.BASE_DURABILITY.get(), 0);
        if (base > 0) return base;
        return getProgress(stack).durabilityPerks() > 0 ? stack.getItem().getDefaultInstance().getMaxDamage() : stack.getMaxDamage();
    }

    /** Lowers the max durability to this. The item keeps the uses it has left, as far as they fit. Does nothing if it is already that low. */
    public static void lowerMaxDurability(ItemStack stack, int max) {
        if (stack.getMaxDamage() <= max) return;
        int uses = Math.min(max, stack.getMaxDamage() - stack.getDamageValue());
        stack.set(DataComponents.MAX_DAMAGE, max);
        stack.setDamageValue(max - uses);
    }

    /**
     * Some tools from other mods get their durability from the parts they are made of, so every one of them is different.
     * Such a tool remembers its own durability before its first level, so the perks count from that. Call it before changing the level.
     */
    private static void rememberOwnDurability(ItemStack stack) {
        if (!OtherGear.isOtherGear(stack) || getProgress(stack).level() > 0 || stack.has(ModComponents.BASE_DURABILITY.get())) return;
        if (stack.getMaxDamage() == stack.getItem().getDefaultInstance().getMaxDamage()) return;
        stack.set(ModComponents.BASE_DURABILITY.get(), stack.getMaxDamage());
    }

    /**
     * Armor only: every level gained repairs armorLevelUpRepair (10%) of the piece's max durability, so it lasts longer.
     * Call it after applyDurabilityPerk, so a new durability perk counts. Returns true if it repaired anything.
     */
    private static boolean repairOnLevelUp(ItemStack stack, int levelsGained) {
        if (levelsGained <= 0 || !(isArmor(stack) || OtherGear.isArmor(stack)) || !stack.isDamaged()) return false;
        int repair = (int) Math.round(stack.getMaxDamage() * Math.min(1.0, ToolConfig.ARMOR_LEVEL_UP_REPAIR.get() * levelsGained));
        if (repair <= 0) return false;
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - repair));
        return true;
    }

    // ---------------- Durability ----------------

    public static int usesLeft(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    /** The same for this item: an elytra goes on for one more use, like in Minecraft. */
    public static int brokenAt(ItemStack stack) {
        return OtherGear.isOtherGear(stack) ? OtherGear.brokenAt(stack) : brokenAt();
    }

    /** A broken tool cannot mine or attack until it is repaired (repair kit, anvil or Mending). */
    public static boolean isBroken(ItemStack stack) {
        return isLevelingTool(stack) && stack.isDamageableItem() && usesLeft(stack) <= brokenAt(stack);
    }

    /** At this many uses left or fewer, there is a warning every time. */
    public static int lowDurabilityThreshold(ItemStack stack) {
        return Math.max(brokenAt(stack) + 1, (int) Math.round(stack.getMaxDamage() * ToolConfig.LOW_DURABILITY_WARNING.get()));
    }

    /**
     * Called just BEFORE a block is broken (the tool loses 1 durability right after).
     * Sends a warning every use at 10% or less, and a message when it becomes broken.
     */
    public static void checkDurabilityWarnings(ServerPlayer player, ItemStack stack) {
        checkDurabilityWarnings(player, stack, 1);
    }

    /** The same, for a use that costs more than 1 durability (like placing a torch with the Torch card). */
    public static void checkDurabilityWarnings(ServerPlayer player, ItemStack stack, int cost) {
        if (!stack.isDamageableItem()) return;
        int before = usesLeft(stack);
        warnDurability(player, stack, before, before - cost);
    }

    /** The same, when you know exactly how many uses were left before and after. */
    public static void warnDurability(ServerPlayer player, ItemStack stack, int before, int after) {
        if (before > brokenAt(stack) && after <= brokenAt(stack)) {
            player.sendSystemMessage(Component.literal("Your tool broke! Repair it to use it again.")
                    .withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND,
                    SoundSource.PLAYERS, 0.5f, 1.5f);
        } else if (after <= lowDurabilityThreshold(stack)) {
            // Shown every time the tool is used while at 10% or less.
            player.sendSystemMessage(Component.literal("Durability low: " + after + " uses left!")
                    .withStyle(ChatFormatting.YELLOW), true);
        }
    }

    // ---------------- Main logic ----------------

    /** Adds XP to a leveling tool in the player's main hand. */
    public static void addXp(ServerPlayer player, ItemStack stack, int amount) {
        ToolProgress progress = getProgress(stack);
        int level = getLevel(stack);
        int maxLevel = tierMaxLevel(stack.getItem());
        if (level >= maxLevel) return; // tier full: waiting for the player to upgrade
        rememberOwnDurability(stack);

        // A huge amount from the command must not go past the highest int, or the XP becomes negative. Gear that already has negative XP is repaired.
        int xp = Math.clamp((long) progress.xp() + amount, 0, Integer.MAX_VALUE);
        int oldLevel = level;
        int durabilityPerks = progress.durabilityPerks();
        int milestones = progress.milestones();
        boolean gotDurability = false;
        boolean gotSpeed = false;

        while (level < maxLevel && xp >= xpForNextLevel(stack, level)) {
            xp -= xpForNextLevel(stack, level);
            level++;
            if (level % 10 == 5) { durabilityPerks++; gotDurability = true; }
            if (level % 10 == 0) { milestones++; gotSpeed = true; }
        }
        if (level >= maxLevel) xp = 0;

        stack.set(ModComponents.TOOL_PROGRESS.get(),
                new ToolProgress(xp, level, durabilityPerks, milestones, progress.abilityOff()));
        if (level == oldLevel) return;

        applyDurabilityPerk(stack);
        boolean repaired = repairOnLevelUp(stack, level - oldLevel);
        String message = "Level " + level + "!";
        if (repaired) message += " Repaired " + percent(Math.min(1.0, ToolConfig.ARMOR_LEVEL_UP_REPAIR.get() * (level - oldLevel))) + "!";
        if (gotDurability) message += " Durability increased!";
        if (OtherGear.isOtherGear(stack)) {
            if (gotSpeed && OtherGear.isArmor(stack) && OtherGear.hasArmorPoints(stack)) message += " Armor increased!";
        } else if (gotSpeed && !isShield(stack) && !isHoe(stack)) message += isBow(stack) ? " Draw speed and arrow damage increased!" : isFishingRod(stack) ? " Faster bites and better treasure!" : isArmor(stack) ? " Armor increased!" : isMeleeWeapon(stack) ? " Damage and swing speed increased!" : isTrident(stack) ? " Damage increased!" : isShears(stack) ? " Cutting speed increased!" : isBrush(stack) ? " Brushing speed increased!" : " Speed increased!";
        if (isArmor(stack)) message += ArmorPiece.of(stack).specialLevelUpMessage(stack, oldLevel, level);
        if (isPickaxe(stack) && veinSize(stack) > veinSizeAt(oldLevel)) message += " Vein Miner: " + veinSize(stack) + " ores!";
        if (isPickaxe(stack) && veinMinesAllBlocks(stack) && oldLevel < ToolConfig.VEIN_MINER_ALL_BLOCKS_LEVEL.get()) message += " Vein Miner works on all blocks!";
        if (hasLumberjack(stack) && oldLevel < lumberjackLevel() && level >= lumberjackLevel()) message += " Lumberjack unlocked! (Tool Settings key to toggle)";
        if (isAxe(stack) && ToolConfig.BARK_STRIPPER_ENABLED.get() && barkStripperSizeAt(level) > barkStripperSizeAt(oldLevel)) {
            message += " Bark Stripper: " + barkStripperSizeAt(level) + " logs!";
        }
        if (isPickaxe(stack)) {
            for (PickaxePerk perk : PickaxePerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isAxe(stack)) {
            for (AxePerk perk : AxePerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (hasColumnClearer(stack) && oldLevel < columnClearerLevel()) message += " Column Clearer unlocked! (Tool Settings key to toggle)";
        if (isShovel(stack) && veinSize(stack) > 1 && oldLevel < ToolConfig.SHOVEL_VEIN_MINER_LEVEL.get()) message += " Vein Miner unlocked! (Tool Settings key to toggle)";
        if (canHarvest(stack) && harvestSizeAt(level) > harvestSizeAt(oldLevel)) {
            message += " Harvests " + harvestSizeAt(level) + "x" + harvestSizeAt(level) + " crops!";
        }
        if (isHoe(stack)) {
            for (HoePerk perk : HoePerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (hasGreenThumb(stack) && oldLevel < ToolConfig.GREEN_THUMB_LEVEL.get()) message += " Green Thumb unlocked!";
        if (isShears(stack)) {
            for (ShearsPerk perk : ShearsPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isSword(stack)) {
            for (SwordPerk perk : SwordPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isSpear(stack)) {
            for (SpearPerk perk : SpearPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isTrident(stack)) {
            for (TridentPerk perk : TridentPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isNormalBow(stack)) message += BowPerk.levelUpMessages(oldLevel, level);
        if (isFishingRod(stack)) {
            for (FishingPerk perk : FishingPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isBrush(stack)) {
            for (BrushPerk perk : BrushPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isShield(stack)) {
            for (ShieldPerk perk : ShieldPerk.values()) message += perk.levelUpMessage(oldLevel, level);
        }
        if (isArmor(stack)) {
            double gained = armorHealth(level) - armorHealth(oldLevel);
            if (gained > 0) message += " +" + formatHearts(gained / 2) + " max health!";
        }
        if (canUpgrade(stack)) message += " Ready to upgrade!";
        // Armor: say which piece leveled up, since it isn't in your hand.
        Component text = isArmor(stack) || OtherGear.isArmor(stack)
                ? Component.empty().append(stack.getHoverName()).append(" " + message)
                : Component.literal(message);
        player.sendSystemMessage(text.copy().withStyle(ChatFormatting.AQUA), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.5f, 1.4f);
    }

    /**
     * Sneak + right-click with a maxed tool in the main hand. Needs the next tier's material in the offhand.
     * Swaps the tool for the next tier, keeping its level, perks, enchantments and name.
     */
    public static void tryUpgrade(ServerPlayer player, ItemStack oldStack) {
        if (!canUpgrade(oldStack)) return;
        Item next = nextTier(oldStack.getItem());

        int nextIndex = tierIndex(next);
        Item material = upgradeMaterial(nextIndex);
        int count = upgradeCount(nextIndex);
        ItemStack offhand = player.getOffhandItem();
        if (count > 0 && (!offhand.is(material) || offhand.getCount() < count)) {
            player.sendSystemMessage(Component.literal("Hold " + count + " ")
                    .append(Component.translatable(material.getDescriptionId()))
                    .append(" in your offhand to upgrade.")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!player.isCreative()) offhand.shrink(count);

        ItemStack newStack = oldStack.transmuteCopy(next); // copies enchantments, custom name, our data, etc.
        newStack.remove(DataComponents.DYED_COLOR); // dyed leather: copper can't show the color
        ToolProgress old = getProgress(oldStack);
        newStack.set(ModComponents.TOOL_PROGRESS.get(), old.withXpAndLevel(0, getLevel(oldStack))); // level and perks stay
        applyDurabilityPerk(newStack); // new tier's durability + all earned durability perks
        newStack.setDamageValue(0);    // upgrading fully repairs the tool

        player.setItemInHand(InteractionHand.MAIN_HAND, newStack);
        ModAdvancement.MOVING_UP.award(player);
        // Holding the button a bit too long repeats the click. A 1 second pause stops the new axe from stripping logs with it.
        if (isAxe(newStack)) player.getCooldowns().addCooldown(newStack, 20);
        player.sendSystemMessage(Component.literal("Upgraded to ")
                .append(Component.translatable(next.getDescriptionId()))
                .append("!")
                .withStyle(ChatFormatting.GOLD), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 1.0f, 0.8f);
    }

    /**
     * Used by /toolleveling level set. Sets the level (kept inside this tier's range) and gives exactly
     * the perks a tool would have earned by playing up to that level. Returns the level actually set.
     */
    public static int setLevel(ItemStack stack, int wantedLevel) {
        int level = Math.max(0, Math.min(wantedLevel, tierMaxLevel(stack.getItem())));
        rememberOwnDurability(stack);

        int durabilityPerks = 0, milestones = 0;
        for (int l = 1; l <= level; l++) {
            if (l % 10 == 5) durabilityPerks++;
            if (l % 10 == 0) milestones++;
        }
        stack.set(ModComponents.TOOL_PROGRESS.get(),
                new ToolProgress(0, level, durabilityPerks, milestones, getProgress(stack).abilityOff()));
        applyDurabilityPerk(stack);
        return level;
    }

    /**
     * Used by the Mastery Tome. Raises the level (never past the tier's top level) and gives the perks on the way, like leveling
     * up by playing. The XP already collected toward the next level stays, except at the top level. Returns the levels gained.
     */
    public static int addLevels(ItemStack stack, int amount) {
        ToolProgress old = getProgress(stack);
        int oldLevel = getLevel(stack);
        int maxLevel = tierMaxLevel(stack.getItem());
        int level = Math.min(oldLevel + amount, maxLevel);
        rememberOwnDurability(stack);

        int durabilityPerks = old.durabilityPerks(), milestones = old.milestones();
        for (int l = oldLevel + 1; l <= level; l++) {
            if (l % 10 == 5) durabilityPerks++;
            if (l % 10 == 0) milestones++;
        }
        stack.set(ModComponents.TOOL_PROGRESS.get(),
                new ToolProgress(level >= maxLevel ? 0 : old.xp(), level, durabilityPerks, milestones, old.abilityOff()));
        applyDurabilityPerk(stack);
        repairOnLevelUp(stack, level - oldLevel);
        return level - oldLevel;
    }

    /** Vein Miner unlocked and switched on (switched in the Tool Settings screen). On shovels, abilityOff already belongs to Column Clearer. */
    public static boolean veinMinerOn(ItemStack stack) {
        if (veinSize(stack) <= 1) return false;
        return isShovel(stack) ? stack.getOrDefault(ModComponents.SHOVEL_VEIN_MINER.get(), true) : !getProgress(stack).abilityOff();
    }

    /** Called from the Tool Settings screen: turns Vein Miner on/off on the held pickaxe or shovel. */
    public static void toggleVeinMiner(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (veinSize(stack) <= 1) return;
        boolean nowOff = veinMinerOn(stack);
        if (isShovel(stack)) stack.set(ModComponents.SHOVEL_VEIN_MINER.get(), !nowOff);
        else stack.set(ModComponents.TOOL_PROGRESS.get(), getProgress(stack).withAbilityOff(nowOff));
        player.sendSystemMessage(Component.literal("Vein Miner: " + (nowOff ? "OFF" : "ON"))
                .withStyle(nowOff ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    /** Called from the Tool Settings screen: turns Lumberjack on/off on the held axe. */
    public static void toggleLumberjack(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!ToolConfig.LUMBERJACK_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Lumberjack is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!hasLumberjack(stack)) {
            player.sendSystemMessage(Component.literal("Hold an axe of level " + lumberjackLevel() + " or higher to toggle Lumberjack.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        ToolProgress progress = getProgress(stack);
        boolean nowOff = !progress.abilityOff();
        stack.set(ModComponents.TOOL_PROGRESS.get(), progress.withAbilityOff(nowOff));
        player.sendSystemMessage(Component.literal("Lumberjack: " + (nowOff ? "OFF" : "ON"))
                .withStyle(nowOff ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    /** Called from the Tool Settings screen: turns Column Clearer on/off on the held shovel. */
    public static void toggleColumnClearer(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasColumnClearer(stack)) return;
        ToolProgress progress = getProgress(stack);
        boolean nowOff = !progress.abilityOff();
        stack.set(ModComponents.TOOL_PROGRESS.get(), progress.withAbilityOff(nowOff));
        player.sendSystemMessage(Component.literal("Column Clearer: " + (nowOff ? "OFF" : "ON"))
                .withStyle(nowOff ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    /** Called from the Tool Settings screen: turns Area Harvest on/off on the held hoe. */
    public static void toggleAreaHarvest(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasAreaHarvest(stack)) return;
        ToolProgress progress = getProgress(stack);
        boolean nowOff = !progress.abilityOff();
        stack.set(ModComponents.TOOL_PROGRESS.get(), progress.withAbilityOff(nowOff));
        player.sendSystemMessage(Component.literal("Area Harvest: " + (nowOff ? "OFF" : "ON"))
                .withStyle(nowOff ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    /**
     * Armor only: total extra max health (in health points, 2 = 1 heart) for a piece at this level.
     * +2 at level 30, +2 at 40, +1 at 50 = 5 points = 2.5 hearts per piece. 0 while it's switched off (armorHealthEnabled, off by default).
     */
    public static double armorHealth(int level) {
        if (!ToolConfig.ARMOR_HEALTH_ENABLED.get()) return 0;
        List<?> levels = ToolConfig.ARMOR_HEALTH_LEVELS.get();
        List<?> steps = ToolConfig.ARMOR_HEALTH_STEPS.get();
        double health = 0;
        for (int i = 0; i < Math.min(levels.size(), steps.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) health += ((Number) steps.get(i)).doubleValue();
        }
        return health;
    }

    /** 2.0 -> "2 hearts", 0.5 -> "0.5 hearts", 1.0 -> "1 heart". */
    private static String formatHearts(double hearts) {
        String number = hearts == Math.floor(hearts) ? String.valueOf((int) hearts) : String.valueOf(hearts);
        return number + (hearts == 1.0 ? " heart" : " hearts");
    }

    /** The heading "Perks:" in the Ctrl text: the same purple as perk names in the guide. */
    private static final int PERK_HEADING_COLOR = 0xB98CFF;

    /** The line shown instead of the perks while Ctrl isn't held. */
    public static Component ctrlHint() {
        return Component.literal("Hold Ctrl to show perks").withStyle(ChatFormatting.DARK_GRAY);
    }

    /** Lines added to the tool tooltip. */
    public static List<Component> describe(ItemStack stack) {
        return describe(stack, true);
    }

    /** Lines added to the tool tooltip. showPerks = false folds the perk lines into one "Hold Ctrl" hint. */
    public static List<Component> describe(ItemStack stack, boolean showPerks) {
        List<Component> lines = new ArrayList<>();
        if (!ToolConfig.isLoaded()) return lines; // no world loaded yet (e.g. title screen): config not available
        if (isUnused(stack)) { // looks like a normal item: only its cards and durability
            List<Component> cards = CardTooltip.lines(stack);
            if (showPerks) lines.addAll(cards);
            else if (!cards.isEmpty()) lines.add(ctrlHint());
            if (stack.isDamageableItem()) lines.add(durabilityLine(stack));
            return lines;
        }
        ToolProgress progress = getProgress(stack);
        int level = getLevel(stack);
        int maxLevel = tierMaxLevel(stack.getItem());

        // At the very last level (top of the last tier, e.g. netherite 50 or shield 50) the level line is hidden.
        boolean finalMax = level >= maxLevel && nextTier(stack.getItem()) == null;
        if (!finalMax) {
            lines.add(Component.literal("Level " + level + " / " + maxLevel).withStyle(ChatFormatting.AQUA));
        }
        if (level < maxLevel) {
            String how = OtherGear.isOtherGear(stack) ? OtherGear.howToEarnXp(stack) : isBow(stack) ? " (kill mobs with arrows)" : isFishingRod(stack) ? " (catch fish)" : isShears(stack) ? " (shear sheep, cut leaves)" : isBrush(stack) ? " (brush suspicious sand and gravel)" : isShield(stack) ? " (block attacks, kill mobs)" : isArmor(stack) ? " (take damage, kill mobs)" : isAxe(stack) ? " (chop trees)" : isShovel(stack) ? " (dig natural blocks)" : isHoe(stack) ? " (harvest ripe crops)" : isMeleeWeapon(stack) || isTrident(stack) ? " (kill mobs)" : " (mine ores and natural stone)";
            lines.add(Component.literal("XP: " + progress.xp() + " / " + xpForNextLevel(stack, level) + how)
                    .withStyle(ChatFormatting.GRAY));
        }
        // Perk lines are hidden unless Ctrl is held (showPerks).
        List<Component> perks = new ArrayList<>();
        if (progress.durabilityPerks() > 0) {
            perks.add(Component.literal("+" + Math.round(durabilityBonus(stack) * 100 * progress.durabilityPerks()) + "% durability")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (OtherGear.isOtherGear(stack) && !(OtherGear.isArmor(stack) && OtherGear.hasArmorPoints(stack))) {
            // Other tools, and an elytra: levels ending in 0 give them nothing.
        } else if (progress.milestones() > 0 && (isArmor(stack) || OtherGear.isArmor(stack))) {
            perks.add(Component.literal("+" + Math.round(ToolConfig.ARMOR_POINTS_BONUS.get() * 100 * progress.milestones()) + "% armor, +"
                            + Math.round(ToolConfig.ARMOR_TOUGHNESS_BONUS.get() * 100 * progress.milestones()) + "% toughness")
                    .withStyle(ChatFormatting.GREEN));
        } else if (progress.milestones() > 0 && isMeleeWeapon(stack)) {
            perks.add(Component.literal("+" + Math.round(ToolConfig.SWORD_DAMAGE_BONUS.get() * 100 * progress.milestones()) + "% damage, +"
                            + Math.round(ToolConfig.SWORD_SWING_SPEED_BONUS.get() * 100 * progress.milestones()) + "% swing speed")
                    .withStyle(ChatFormatting.GREEN));
        } else if (progress.milestones() > 0 && isTrident(stack)) {
            perks.add(Component.literal("+" + Math.round(ToolConfig.SWORD_DAMAGE_BONUS.get() * 100 * progress.milestones()) + "% damage")
                    .withStyle(ChatFormatting.GREEN));
        } else if (progress.milestones() > 0 && isBow(stack)) {
            perks.add(Component.literal("+" + Math.round(ToolConfig.BOW_DRAW_SPEED_BONUS.get() * 100 * progress.milestones()) + "% draw speed, +"
                            + Math.round((arrowDamageMultiplier(stack) - 1) * 100) + "% base arrow damage")
                    .withStyle(ChatFormatting.GREEN));
        } else if (progress.milestones() > 0 && isFishingRod(stack)) {
            perks.add(Component.literal("+" + Math.round((biteSpeedMultiplier(stack) - 1) * 100) + "% bite speed, +"
                            + Math.round(fishingLuck(stack) * 10) / 10.0 + " luck (more treasure, less junk)")
                    .withStyle(ChatFormatting.GREEN));
        } else if (progress.milestones() > 0 && !isShield(stack) && !isHoe(stack)) {
            perks.add(Component.literal("+" + Math.round(speedBonus() * 100 * progress.milestones()) + (isShears(stack) ? "% cutting speed" : isBrush(stack) ? "% brushing speed" : "% mining speed"))
                    .withStyle(ChatFormatting.GREEN));
        }
        for (FishingPerk perk : FishingPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        for (BrushPerk perk : BrushPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        // Pickaxe perks. (Shovels have Vein Miner too.)
        addPickaxePerk(perks, stack, PickaxePerk.STONE_SAVER);
        addPickaxePerk(perks, stack, PickaxePerk.PROSPECTOR);
        if (veinSize(stack) > 1) {
            boolean on = veinMinerOn(stack);
            perks.add(Component.literal("Vein Miner " + (on ? "(ON)" : "(OFF)") + ": "
                            + veinSize(stack) + (veinMinesAllBlocks(stack) ? " blocks" : " ores")
                            + (VeinShape.available(stack).size() > 1 ? ", " + VeinShape.of(stack).label() + " (hold Vein Miner key, scroll to change)"
                            : " (hold Vein Miner key)"))
                    .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        addPickaxePerk(perks, stack, PickaxePerk.MINERAL_RECOVERY);
        addPickaxePerk(perks, stack, PickaxePerk.DEEP_MINER);
        addPickaxePerk(perks, stack, PickaxePerk.MOTHERLODE);
        // Axe perks, in the order they unlock.
        addAxePerk(perks, stack, AxePerk.TIMBER_SAVER);
        if (hasBarkStripper(stack)) {
            boolean on = barkStripperActive(stack);
            perks.add(Component.literal("Bark Stripper " + (on ? "(ON)" : "(OFF)") + ": sneak + right-click strips up to "
                            + barkStripperSize(stack) + " connected logs")
                    .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        addAxePerk(perks, stack, AxePerk.SEED_COLLECTOR);
        if (hasLumberjack(stack)) {
            perks.add(Component.literal("Lumberjack " + (progress.abilityOff() ? "(OFF)" : "(ON)") + " - fells natural trees")
                    .withStyle(progress.abilityOff() ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN));
        }
        addAxePerk(perks, stack, AxePerk.REFORESTATION);
        addAxePerk(perks, stack, AxePerk.TIMBER_MASTER);
        if (hasColumnClearer(stack)) {
            perks.add(Component.literal("Column Clearer " + (progress.abilityOff() ? "(OFF)" : "(ON)")
                            + " - brings down natural sand and gravel columns")
                    .withStyle(progress.abilityOff() ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN));
        }
        if (canHarvest(stack)) {
            int size = harvestSizeAt(getLevel(stack));
            if (hasAreaHarvest(stack)) {
                boolean on = areaHarvestActive(stack);
                perks.add(Component.literal("Area Harvest " + (on ? "(ON)" : "(OFF)") + ": right-click ripe crops to harvest " + size + "x" + size)
                        .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            } else {
                perks.add(Component.literal("Harvest: right-click a ripe crop to harvest it").withStyle(ChatFormatting.GREEN));
            }
        }
        addHoePerk(perks, stack, HoePerk.MASS_PLANTING);
        addHoePerk(perks, stack, HoePerk.SEED_SAVER);
        if (hasGreenThumb(stack)) {
            perks.add(Component.literal("Green Thumb: " + percent(ToolConfig.GREEN_THUMB_CHANCE.get())
                            + " chance per harvested crop to make a nearby crop grow")
                    .withStyle(ChatFormatting.GREEN));
        }
        addHoePerk(perks, stack, HoePerk.SOIL_KEEPER);
        addHoePerk(perks, stack, HoePerk.CULTIVATOR);
        addHoePerk(perks, stack, HoePerk.BOUNTIFUL_HARVEST);
        for (ShearsPerk perk : ShearsPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        for (SpearPerk perk : SpearPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        for (SwordPerk perk : SwordPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        for (TridentPerk perk : TridentPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        for (BowPerk perk : BowPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        if (isArmor(stack) && armorHealth(level) > 0) {
            perks.add(Component.literal("+" + formatHearts(armorHealth(level) / 2) + " max health")
                    .withStyle(ChatFormatting.RED));
        }
        for (ShieldPerk perk : ShieldPerk.values()) {
            if (perk.isUnlocked(stack)) perks.add(perk.tooltipLine(stack));
        }
        if (isArmor(stack)) ArmorPiece.of(stack).addSpecialTooltip(stack, progress, perks); // helmet and leggings perks
        List<Component> cards = CardTooltip.lines(stack); // installed upgrade cards, with their own heading
        if (showPerks) {
            if (!perks.isEmpty()) lines.add(Component.literal("Perks:").withColor(PERK_HEADING_COLOR));
            lines.addAll(perks);
            lines.addAll(cards);
        } else {
            if (!perks.isEmpty() || !cards.isEmpty()) lines.add(ctrlHint());
        }
        Item next = nextTier(stack.getItem());
        if (canUpgrade(stack)) {
            int nextIndex = tierIndex(next);
            lines.add(Component.literal("Sneak + right-click with " + upgradeCount(nextIndex) + " ")
                    .append(Component.translatable(upgradeMaterial(nextIndex).getDescriptionId()))
                    .append(" in offhand to upgrade to ")
                    .append(Component.translatable(next.getDescriptionId()))
                    .withStyle(ChatFormatting.GOLD));
        }

        // Durability, always the last line.
        if (stack.isDamageableItem()) lines.add(durabilityLine(stack));
        return lines;
    }

    private static void addPickaxePerk(List<Component> lines, ItemStack stack, PickaxePerk perk) {
        if (perk.isUnlocked(stack)) lines.add(perk.tooltipLine(stack));
    }

    private static void addAxePerk(List<Component> lines, ItemStack stack, AxePerk perk) {
        if (perk.isUnlocked(stack)) lines.add(perk.tooltipLine(stack));
    }

    private static void addHoePerk(List<Component> lines, ItemStack stack, HoePerk perk) {
        if (perk.isUnlocked(stack)) lines.add(perk.tooltipLine(stack));
    }

    /**
     * "Durability: 916 / 916" (yellow under 25%, red at the warning level), or BROKEN for a broken leveling item.
     * Also used for normal (non-leveling) tools and armor, so every tooltip looks the same.
     */
    public static Component durabilityLine(ItemStack stack) {
        if (isBroken(stack)) {
            return Component.literal("BROKEN - repair to use").withStyle(ChatFormatting.DARK_RED);
        }
        int left = usesLeft(stack);
        ChatFormatting color = left <= lowDurabilityThreshold(stack) ? ChatFormatting.RED
                : left <= stack.getMaxDamage() / 4 ? ChatFormatting.YELLOW
                : ChatFormatting.WHITE;
        return Component.literal("Durability: " + left + " / " + stack.getMaxDamage()).withStyle(color);
    }
}
