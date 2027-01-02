package com.dhtdesign.toolleveling.config;

import com.dhtdesign.toolleveling.repair.RepairKitSettings;
import com.dhtdesign.toolleveling.tools.pick.VeinShape;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Every value you can change, in one place, with a description for each.
 *
 * This is a SYNCED config (NeoForge 26.x name for the old "server" config): each world gets its own copy at
 *   saves/<world name>/syncedconfig/toolleveling-synced.toml
 * (the file is created with these defaults the first time the world loads).
 * Edit it with any text editor while the game is closed, or while the world is open: NeoForge reloads it.
 * On a multiplayer server the values are sent to every player, so everyone uses the same numbers.
 *
 * In code, read a value with .get(), e.g. ToolConfig.SPEED_BONUS.get().
 */
public class ToolConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ---------------- Leveling ----------------

    static { BUILDER.comment("How tools gain levels. Every tool starts at level 0 and can level up to its tier's top level.").push("leveling"); }

    public static final ModConfigSpec.DoubleValue FIRST_LEVEL_XP = BUILDER
            .comment("XP needed to go from level 0 to level 1.")
            .defineInRange("firstLevelXp", 21.0, 1.0, 100000.0);

    public static final ModConfigSpec.DoubleValue XP_GROWTH = BUILDER
            .comment("Each level costs this many times more XP than the one before. 1.08 = +8% per level. 1.0 = every level costs the same.")
            .defineInRange("xpGrowth", 1.08, 1.0, 10.0);

    public static final ModConfigSpec.IntValue STONE_MAX_LEVEL = BUILDER
            .comment("Top level of the first tier: stone tools and leather armor. They can be upgraded to copper at this level.")
            .defineInRange("stoneMaxLevel", 5, 1, 1000);

    public static final ModConfigSpec.IntValue COPPER_MAX_LEVEL = BUILDER
            .comment("Top level of the copper tier (copper starts where stone and leather end). The tool can be upgraded to iron at this level.")
            .defineInRange("copperMaxLevel", 10, 1, 1000);

    public static final ModConfigSpec.IntValue IRON_MAX_LEVEL = BUILDER
            .comment("Top level of the iron tier (iron starts where copper ends). Upgrade to diamond at this level.")
            .defineInRange("ironMaxLevel", 20, 1, 1000);

    public static final ModConfigSpec.IntValue DIAMOND_MAX_LEVEL = BUILDER
            .comment("Top level of the diamond tier (diamond starts where iron ends). Upgrade to netherite at this level.")
            .defineInRange("diamondMaxLevel", 40, 1, 1000);

    public static final ModConfigSpec.IntValue NETHERITE_MAX_LEVEL = BUILDER
            .comment("Top level of the netherite tier (netherite starts where diamond ends). The highest level a tool can reach.")
            .defineInRange("netheriteMaxLevel", 50, 1, 1000);

    static { BUILDER.pop(); }

    // ---------------- Other gear ----------------

    static { BUILDER.comment("Tools, weapons and armor without tiers: gear from other mods, and wood, gold, chainmail, maces, turtle helmets and elytra.",
            "They get durabilityBonus and, for armor, armorPointsBonus and armorToughnessBonus, but no special perks.").push("otherGear"); }

    public static final ModConfigSpec.BooleanValue OTHER_GEAR_ENABLED = BUILDER
            .comment("false = only the items this mod has perks for level up. Other gear keeps its level for when you turn this back on.")
            .define("otherGearEnabled", true);

    public static final ModConfigSpec.IntValue OTHER_GEAR_MAX_LEVEL = BUILDER
            .comment("Top level of other gear.")
            .defineInRange("otherGearMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OTHER_GEAR_BLACKLIST = BUILDER
            .comment("Other gear that must not level up. A mod ID leaves out everything from that mod, an item ID leaves out one item.",
                    "Example: [\"somemod\", \"othermod:big_hammer\"]. \"minecraft\" leaves out wood, gold, chainmail, maces, turtle helmets and elytra.",
                    "Good for mods whose tools already have levels of their own. Items with perks from this mod are never left out.")
            .defineListAllowEmpty("otherGearBlacklist", List.of(), () -> "somemod:big_hammer", o -> o instanceof String text && !text.isBlank());

    static { BUILDER.pop(); }

    // ---------------- Perks ----------------

    static { BUILDER.comment("Perks every tool gets. A durability perk is given at every level ending in 5, a speed perk at every level ending in 0 (not on hoes). Perks stack and are kept when upgrading.").push("perks"); }

    public static final ModConfigSpec.DoubleValue DURABILITY_BONUS = BUILDER
            .comment("Extra max durability per durability perk. 0.25 = +25% of the tool's normal durability.")
            .defineInRange("durabilityBonus", 0.25, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue SPEED_BONUS = BUILDER
            .comment("Extra mining/chopping/digging speed per speed perk (pickaxes, axes, shovels and shears), and extra brushing speed (brushes). 0.20 = +20%.")
            .defineInRange("speedBonus", 0.20, 0.0, 10.0);

    static { BUILDER.pop(); }

    // ---------------- Upgrading ----------------

    static { BUILDER.comment("Upgrading: at a tier's top level, hold the material in your offhand and sneak + right-click.").push("upgrade"); }

    public static final ModConfigSpec.ConfigValue<String> COPPER_UPGRADE_ITEM = BUILDER
            .comment("Item needed in the offhand to upgrade stone tools and leather armor -> copper.")
            .define("copperUpgradeItem", "minecraft:copper_ingot");
    public static final ModConfigSpec.IntValue COPPER_UPGRADE_COUNT = BUILDER
            .comment("How many of that item the stone or leather -> copper upgrade uses.")
            .defineInRange("copperUpgradeCount", 3, 0, 64);

    public static final ModConfigSpec.ConfigValue<String> IRON_UPGRADE_ITEM = BUILDER
            .comment("Item needed in the offhand to upgrade copper -> iron (item ID, like minecraft:iron_ingot).")
            .define("ironUpgradeItem", "minecraft:iron_ingot");
    public static final ModConfigSpec.IntValue IRON_UPGRADE_COUNT = BUILDER
            .comment("How many of that item the copper -> iron upgrade uses.")
            .defineInRange("ironUpgradeCount", 3, 0, 64);

    public static final ModConfigSpec.ConfigValue<String> DIAMOND_UPGRADE_ITEM = BUILDER
            .comment("Item needed in the offhand to upgrade iron -> diamond.")
            .define("diamondUpgradeItem", "minecraft:diamond");
    public static final ModConfigSpec.IntValue DIAMOND_UPGRADE_COUNT = BUILDER
            .comment("How many of that item the iron -> diamond upgrade uses.")
            .defineInRange("diamondUpgradeCount", 3, 0, 64);

    public static final ModConfigSpec.ConfigValue<String> NETHERITE_UPGRADE_ITEM = BUILDER
            .comment("Item needed in the offhand to upgrade diamond -> netherite.")
            .define("netheriteUpgradeItem", "minecraft:netherite_ingot");
    public static final ModConfigSpec.IntValue NETHERITE_UPGRADE_COUNT = BUILDER
            .comment("How many of that item the diamond -> netherite upgrade uses.")
            .defineInRange("netheriteUpgradeCount", 1, 0, 64);

    static { BUILDER.pop(); }

    // ---------------- Durability ----------------

    static { BUILDER.comment("Low-durability warning and the broken state (tools never break and disappear).").push("durability"); }

    public static final ModConfigSpec.DoubleValue LOW_DURABILITY_WARNING = BUILDER
            .comment("Show a warning on every use once durability is at or below this share of the max. 0.10 = 10%.")
            .defineInRange("lowDurabilityWarning", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.IntValue BROKEN_AT_USES_LEFT = BUILDER
            .comment("The tool becomes 'broken' (can't mine or attack until repaired) with this many uses left.",
                    "Keep it at 2 or more: hitting a mob costs 2 durability, and at 0 vanilla would destroy the tool.")
            .defineInRange("brokenAtUsesLeft", 2, 2, 100);

    static { BUILDER.pop(); }

    // ---------------- Pickaxe and shovel: Vein Miner ----------------

    static { BUILDER.comment("Pickaxe Vein Miner: hold Sneak (or the Vein Miner key) while mining an ore to also mine connected ores of the same kind.",
            "At level 50 it also works on other blocks, and can dig tunnels. Switch it off completely with veinMinerEnabled (specialPerks).",
            "Shovels get it too, at shovelVeinMinerLevel. The levels here are only for pickaxes, everything else is for both.").push("veinMiner"); }

    public static final ModConfigSpec.IntValue VEIN_MINER_UNLOCK_LEVEL = BUILDER
            .comment("Pickaxe level that unlocks Vein Miner, with the first number of veinMinerSizes.")
            .defineInRange("veinMinerUnlockLevel", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> VEIN_MINER_LEVELS = BUILDER
            .comment("Pickaxe levels at which Vein Miner mines more blocks at once, from low to high. The first one is the unlock level: change that with veinMinerUnlockLevel.")
            .defineList("veinMinerLevels", List.of(5, 10, 15, 20, 25, 30, 35, 40, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> VEIN_MINER_SIZES = BUILDER
            .comment("How many blocks are mined at once from each of those levels (the block you mine counts). Same order as veinMinerLevels.")
            .defineList("veinMinerSizes", List.of(4, 8, 16, 24, 32, 40, 48, 56, 64), () -> 4, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue VEIN_MINER_MAX_BLOCKS = BUILDER
            .comment("Never more blocks at once than this, whatever veinMinerSizes says.")
            .defineInRange("veinMinerMaxBlocks", 64, 1, 512);

    public static final ModConfigSpec.IntValue VEIN_MINER_ALL_BLOCKS_LEVEL = BUILDER
            .comment("Pickaxe level from which Shapeless also mines blocks that aren't ores.")
            .defineInRange("veinMinerAllBlocksLevel", 50, 0, 1000);

    public static final ModConfigSpec.IntValue VEIN_MINER_SHAPES_LEVEL = BUILDER
            .comment("Pickaxe level that unlocks the tunnel shapes.")
            .defineInRange("veinMinerShapesLevel", 50, 0, 1000);

    public static final ModConfigSpec.BooleanValue VEIN_MINER_TUNNELS_ENABLED = BUILDER
            .comment("false = no tunnel shapes, only Shapeless.")
            .define("veinMinerTunnelsEnabled", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> VEIN_MINER_TUNNEL_SHAPES = BUILDER
            .comment("The tunnel shapes players can choose: 1x1, 1x2, mining (diagonally down), escape (diagonally up) and 3x3.",
                    "Shapeless is always there. 3x3 also needs the 3x3 or 5x5 Mining card.")
            .defineListAllowEmpty("veinMinerTunnelShapes", List.of("1x1", "1x2", "mining", "escape", "3x3"), () -> "1x1", VeinShape::isId);

    public static final ModConfigSpec.ConfigValue<String> VEIN_MINER_DEFAULT_SHAPE = BUILDER
            .comment("The shape of a tool for which the player hasn't chosen one yet: shapeless, 1x1, 1x2, mining, escape or 3x3.")
            .define("veinMinerDefaultShape", "shapeless", VeinShape::isId);

    public static final ModConfigSpec.BooleanValue VEIN_MINER_SCROLLING = BUILDER
            .comment("Hold the Vein Miner key and scroll to change the shape. false = the mouse wheel always changes the hotbar slot.")
            .define("veinMinerShapeScrolling", true);

    public static final ModConfigSpec.BooleanValue VEIN_MINER_ORE_PRIORITY = BUILDER
            .comment("true = mining an ore always mines its vein, whatever shape is chosen. false = with a tunnel shape, an ore starts a tunnel too.")
            .define("veinMinerOrePriority", true);

    public static final ModConfigSpec.IntValue VEIN_MINER_BLOCKS_PER_TICK = BUILDER
            .comment("How many of the extra blocks are mined per tick (20 ticks = 1 second). Lower = lighter for the server, but slower.")
            .defineInRange("veinMinerBlocksPerTick", 8, 1, 512);

    public static final ModConfigSpec.DoubleValue VEIN_MINER_MAX_HARDNESS_RATIO = BUILDER
            .comment("Tunnels leave blocks that are more than this many times harder than the block you mine. 2.0 = the same as 3x3 Mining.")
            .defineInRange("veinMinerMaxHardnessRatio", 2.0, 1.0, 1000.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> VEIN_MINER_BLACKLIST = BUILDER
            .comment("Blocks Vein Miner never mines, and doesn't start on. A block ID leaves out one block, a mod ID every block of that mod.",
                    "Example: [\"minecraft:ancient_debris\", \"somemod\"].")
            .defineListAllowEmpty("veinMinerBlacklist", List.of(), () -> "minecraft:ancient_debris", o -> o instanceof String text && !text.isBlank());

    public static final ModConfigSpec.DoubleValue VEIN_EXHAUSTION_PER_BLOCK = BUILDER
            .comment("Hunger cost for each EXTRA block, and for each extra block of Hedge Trimmer on Void. 4.0 = 1 point of saturation (or hunger once saturation is empty), so 0.25 = 1 point for every 16 blocks.")
            .defineInRange("exhaustionPerExtraBlock", 0.25, 0.0, 40.0);

    public static final ModConfigSpec.BooleanValue VEIN_MINER_OUTLINE_ENABLED = BUILDER
            .comment("While the Vein Miner key is held, the blocks that will be mined get an outline.")
            .define("veinMinerOutlineEnabled", true);

    public static final ModConfigSpec.BooleanValue VEIN_OUTLINE_THROUGH_BLOCKS = BUILDER
            .comment("The outline of ores: true = you also see it through stone. false = only on ores you can already see.",
                    "Of other blocks you always see only the visible parts.")
            .define("veinOutlineThroughBlocks", true);

    static { BUILDER.pop(); }

    // ---------------- Outline (Vein Miner, Bark Stripper and Hedge Trimmer) ----------------

    static { BUILDER.comment("The outline around the ores Vein Miner will mine, the logs Bark Stripper will strip and the leaves Hedge Trimmer will cut.").push("outline"); }

    public static final ModConfigSpec.IntValue OUTLINE_BRIGHTNESS = BUILDER
            .comment("How light the outline is, in percent. 100 = white, 70 = light gray, 0 = black.",
                    "Around 50 it is hard to see on stone.")
            .defineInRange("outlineBrightness", 70, 0, 100);

    static { BUILDER.pop(); }

    // ---------------- Axe: Lumberjack ----------------

    static { BUILDER.comment("Axe Lumberjack: chopping one log of a natural tree fells the whole tree. Toggle with V.").push("lumberjack"); }

    public static final ModConfigSpec.IntValue LUMBERJACK_LEVEL = BUILDER
            .comment("Axe level that unlocks Lumberjack.")
            .defineInRange("unlockLevel", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue EXTRA_TIME_PER_LOG = BUILDER
            .comment("Each extra log in the tree adds this much of one log's chopping time.",
                    "0.13 = a 32-log tree takes about 5x as long as one log (3 seconds -> about 15 seconds). 0 = no slowdown.")
            .defineInRange("extraTimePerLog", 0.13, 0.0, 10.0);

    public static final ModConfigSpec.IntValue MAX_LOGS = BUILDER
            .comment("Most logs felled at once (giant jungle trees can have 200+).")
            .defineInRange("maxLogs", 256, 1, 4096);

    public static final ModConfigSpec.IntValue MAX_LEAVES = BUILDER
            .comment("Most leaves cleared at once after felling.")
            .defineInRange("maxLeaves", 1024, 0, 8192);

    public static final ModConfigSpec.IntValue MIN_NATURAL_LEAVES = BUILDER
            .comment("A tree only counts as natural if its logs touch at least this many natural leaves. Stops Lumberjack on log buildings.")
            .defineInRange("minNaturalLeaves", 4, 0, 100);

    public static final ModConfigSpec.IntValue LEAF_LOG_RADIUS = BUILDER
            .comment("After felling, a leaf is only removed if no other log is within this many blocks, so nearby trees keep their leaves.")
            .defineInRange("leafLogRadius", 4, 0, 10);

    public static final ModConfigSpec.IntValue LEAF_SPREAD = BUILDER
            .comment("How far (in leaf blocks) leaf clearing spreads out from the felled logs.")
            .defineInRange("leafSpread", 6, 0, 16);

    static { BUILDER.pop(); }

    // ---------------- Axe: Bark Stripper ----------------

    static { BUILDER.comment("Axe Bark Stripper: sneak + right-click a log to strip all connected logs of the same kind. Toggle with V.").push("barkStripper"); }

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> BARK_STRIPPER_LEVELS = BUILDER
            .comment("Axe levels at which Bark Stripper strips more logs. The first one unlocks it.")
            .defineList("barkStripperLevels", List.of(10, 20, 30, 40, 50), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> BARK_STRIPPER_SIZES = BUILDER
            .comment("Most logs stripped at once from each level above (the log you click counts). Same order as barkStripperLevels. At most 1024.")
            .defineList("barkStripperSizes", List.of(8, 16, 32, 64, 128), () -> 8, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue BARK_STRIPPER_DURABILITY = BUILDER
            .comment("Durability each stripped log costs. Unbreaking works as normal. 0 = free.")
            .defineInRange("barkStripperDurability", 1, 0, 100);

    public static final ModConfigSpec.BooleanValue BARK_STRIPPER_OUTLINE = BUILDER
            .comment("While you sneak and look at a log, the logs that will be stripped get an outline. false = no outline.")
            .define("barkStripperOutline", true);

    public static final ModConfigSpec.BooleanValue BARK_STRIPPER_OUTLINE_THROUGH_BLOCKS = BUILDER
            .comment("true = you also see that outline through other blocks. false = only where you can see the logs.")
            .define("barkStripperOutlineThroughBlocks", false);

    static { BUILDER.pop(); }

    // ---------------- Axe: forestry perks ----------------

    static { BUILDER.comment("Axe forestry perks: Timber Saver, Seed Collector, Reforestation and Timber Master. Players can switch Reforestation off in Tool Settings (V), the others are always active.").push("forestry"); }

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TIMBER_SAVER_LEVELS = BUILDER
            .comment("Timber Saver: axe levels at which natural logs more often cost no durability. The first one unlocks it.")
            .defineList("timberSaverLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> TIMBER_SAVER_CHANCE = BUILDER
            .comment("Chance per natural log to use no durability, from each level above. Same order as timberSaverLevels. 0.25 = 25%. Unbreaking still works too.")
            .defineList("timberSaverChance", List.of(0.05, 0.10, 0.15, 0.20, 0.25), () -> 0.05, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SEED_COLLECTOR_LEVELS = BUILDER
            .comment("Seed Collector: axe levels at which a second sapling gets more likely. The first one unlocks it.")
            .defineList("seedCollectorLevels", List.of(20, 30, 40, 50), () -> 20, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SEED_COLLECTOR_CHANCE = BUILDER
            .comment("When natural leaves drop a sapling: chance of one more, from each level above. Same order as seedCollectorLevels. 0.40 = 40%.",
                    "Counts for leaves cleared by Lumberjack and leaves you break with the axe.")
            .defineList("seedCollectorChance", List.of(0.10, 0.20, 0.30, 0.40), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue REFORESTATION_LEVEL = BUILDER
            .comment("Axe level that unlocks Reforestation: trees felled with Lumberjack are replanted.")
            .defineInRange("reforestationLevel", 40, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> REFORESTATION_SAPLINGS = BUILDER
            .comment("Which sapling belongs to which leaves, as leaves ID=sapling ID. Only needed when the names don't match:",
                    "birch_leaves and birch_sapling find each other without being listed, also in other mods.")
            .defineListAllowEmpty("reforestationSaplings",
                    List.of("minecraft:mangrove_leaves=minecraft:mangrove_propagule", "minecraft:azalea_leaves=minecraft:azalea",
                            "minecraft:flowering_azalea_leaves=minecraft:flowering_azalea", "minecraft:red_poplar_leaves=minecraft:poplar_sapling",
                            "minecraft:orange_poplar_leaves=minecraft:poplar_sapling", "minecraft:yellow_poplar_leaves=minecraft:poplar_sapling"),
                    () -> "minecraft:oak_leaves=minecraft:oak_sapling", o -> o instanceof String text && text.contains("="));

    public static final ModConfigSpec.IntValue TIMBER_MASTER_LEVEL = BUILDER
            .comment("Axe level that unlocks Timber Master: natural logs sometimes drop one more log.")
            .defineInRange("timberMasterLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue TIMBER_MASTER_CHANCE = BUILDER
            .comment("Chance per natural log of one more log. 0.10 = 10%.")
            .defineInRange("timberMasterChance", 0.10, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Pickaxe ----------------

    static { BUILDER.comment("Pickaxes: XP from ores and natural stone, and how fast they can mine at most.").push("pickaxe"); }

    public static final ModConfigSpec.DoubleValue ORE_XP_PER_DROP = BUILDER
            .comment("XP for each item a natural ore drops, so Fortune gives more. Ores a player placed give none.",
                    "Parts are rounded by chance: 0.5 = every other item on average.")
            .defineInRange("oreXpPerDrop", 2.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue STONE_BLOCKS_PER_XP = BUILDER
            .comment("How many natural stone blocks (stone, deepslate, granite, netherrack ...) a pickaxe mines for 1 XP. Placed blocks don't count.",
                    "20 = 1 XP for every 20 blocks. 0 = no XP from stone.")
            .defineInRange("stoneBlocksPerXp", 20, 0, 100000);

    public static final ModConfigSpec.IntValue PICKAXE_MIN_DIG_TICKS = BUILDER
            .comment("Pickaxes never mine a block faster than this many ticks (20 ticks = 1 second), whatever the level or Efficiency.",
                    "Only exception: normal stone, with a pickaxe at the highest level (netherite, 50) while you have the Haste effect.",
                    "2 = 0.1 seconds, the fastest that isn't instant.")
            .defineInRange("pickaxeMinDigTicks", 2, 2, 200);

    static { BUILDER.pop(); }

    // ---------------- Pickaxe: perks ----------------

    static { BUILDER.comment("Pickaxe perks: Stone Saver, Prospector, Mineral Recovery, Deep Miner and Motherlode. Stone Saver and Deep Miner are always active, players can switch the others off in Tool Settings (V). (Vein Miner: see veinMiner.)",
            "What Mineral Recovery and Motherlode find is in two loot tables, for data packs: toolleveling:gameplay/mineral_recovery and toolleveling:gameplay/motherlode.").push("pickaxePerks"); }

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> STONE_SAVER_LEVELS = BUILDER
            .comment("Stone Saver: pickaxe levels at which natural stone more often costs no durability. The first one unlocks it.")
            .defineList("stoneSaverLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> STONE_SAVER_CHANCE = BUILDER
            .comment("Chance per natural stone block to use no durability, from each level above. Same order as stoneSaverLevels. 0.25 = 25%. Unbreaking still works too.")
            .defineList("stoneSaverChance", List.of(0.05, 0.10, 0.15, 0.20, 0.25), () -> 0.05, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> PROSPECTOR_LEVELS = BUILDER
            .comment("Prospector: pickaxe levels at which it detects ores from farther away. The first one unlocks it.")
            .defineList("prospectorLevels", List.of(15, 25, 35, 45), () -> 15, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> PROSPECTOR_RADIUS = BUILDER
            .comment("How many blocks away it detects ores, from each level above. Same order as prospectorLevels. At most 32.")
            .defineList("prospectorRadius", List.of(4, 6, 8, 10), () -> 4, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue PROSPECTOR_COOLDOWN = BUILDER
            .comment("Seconds between two scans of the same player, also with another pickaxe.")
            .defineInRange("prospectorCooldown", 15, 0, 3600);

    public static final ModConfigSpec.IntValue PROSPECTOR_DURABILITY_COST = BUILDER
            .comment("Durability the pickaxe loses for each scan. 0 = free. Unbreaking doesn't save it.")
            .defineInRange("prospectorDurabilityCost", 2, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MINERAL_RECOVERY_LEVELS = BUILDER
            .comment("Mineral Recovery: pickaxe levels at which natural stone in the Overworld more often drops a mineral too. The first one unlocks it.")
            .defineList("mineralRecoveryLevels", List.of(30, 40, 50), () -> 30, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> MINERAL_RECOVERY_CHANCE = BUILDER
            .comment("Chance per natural stone block, from each level above. Same order as mineralRecoveryLevels. 0.015 = 1.5%.")
            .defineList("mineralRecoveryChance", List.of(0.005, 0.01, 0.015), () -> 0.005, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> DEEP_MINER_LEVELS = BUILDER
            .comment("Deep Miner: pickaxe levels at which mining underwater and in the air gets less slow. The first one unlocks it.")
            .defineList("deepMinerLevels", List.of(40, 50), () -> 40, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> DEEP_MINER_REDUCTION = BUILDER
            .comment("How much smaller the penalty gets, from each level above. Same order as deepMinerLevels.",
                    "Without it you mine at 20% speed underwater, and at 20% in the air. 0.25 = 40% speed, 0.50 = 60%, 1.0 = no penalty.")
            .defineList("deepMinerReduction", List.of(0.25, 0.50), () -> 0.25, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue MOTHERLODE_LEVEL = BUILDER
            .comment("Pickaxe level that unlocks Motherlode: natural deepslate deep in the Overworld very rarely drops a treasure too.")
            .defineInRange("motherlodeLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue MOTHERLODE_CHANCE = BUILDER
            .comment("Chance per block. 0.0005 = 0.05%, about one treasure in 2000 blocks.")
            .defineInRange("motherlodeChance", 0.0005, 0.0, 1.0);

    public static final ModConfigSpec.IntValue MOTHERLODE_MAX_Y = BUILDER
            .comment("Highest Y level at which Motherlode works. 0 = at Y 0 and below.")
            .defineInRange("motherlodeMaxY", 0, -2048, 2048);

    static { BUILDER.pop(); }

    // ---------------- Shovel ----------------

    static { BUILDER.comment("Shovels: XP from digging natural blocks, and Column Clearer (natural sand and gravel columns come down at once). Toggle with V.").push("shovel"); }

    public static final ModConfigSpec.DoubleValue SHOVEL_XP_PER_BLOCK = BUILDER
            .comment("XP for each natural block a shovel digs (dirt, grass, sand, gravel, clay ...). Placed blocks and thin snow layers give none.",
                    "1 = the same as an axe gets per log. Parts are rounded by chance: 0.5 = every other block on average.")
            .defineInRange("shovelXpPerBlock", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue SHOVEL_MIN_DIG_TICKS = BUILDER
            .comment("Shovels never dig a block faster than this many ticks (20 ticks = 1 second), whatever the level or Efficiency. With the Haste effect there is no limit.",
                    "2 = 0.1 seconds, the fastest that isn't instant.")
            .defineInRange("shovelMinDigTicks", 2, 2, 200);

    public static final ModConfigSpec.IntValue COLUMN_CLEARER_LEVEL = BUILDER
            .comment("Shovel level that unlocks Column Clearer.")
            .defineInRange("columnClearerLevel", 30, 0, 1000);

    public static final ModConfigSpec.BooleanValue COLUMN_CLEARER_BOTTOM_ONLY = BUILDER
            .comment("true = only works on the very bottom block of a column (no sand or gravel under it).",
                    "false = works from any block of the column: everything above the block you dig comes down.")
            .define("columnClearerBottomOnly", false);

    public static final ModConfigSpec.IntValue COLUMN_CLEARER_MAX_BLOCKS = BUILDER
            .comment("Most blocks cleared above the block you dig.")
            .defineInRange("columnClearerMaxBlocks", 64, 1, 512);

    public static final ModConfigSpec.DoubleValue COLUMN_CLEARER_TIME_PER_BLOCK = BUILDER
            .comment("Each block that comes down with the one you dig adds this much of one block's digging time.",
                    "1 = the full time: a column of 10 takes 10x as long as one block. 0 = no extra time.")
            .defineInRange("columnClearerTimePerBlock", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.IntValue SHOVEL_VEIN_MINER_LEVEL = BUILDER
            .comment("Shovel level that unlocks Vein Miner, on every block a shovel is made for and with all shapes. Its other settings are in veinMiner.",
                    "The number of blocks is what veinMinerSizes gives a pickaxe of the same level.")
            .defineInRange("shovelVeinMinerLevel", 50, 0, 1000);

    static { BUILDER.pop(); }

    // ---------------- Hoe ----------------

    static { BUILDER.comment("Hoes: right-click a crop to harvest the ripe crops around it, and the perks that come with levels.").push("hoe"); }

    public static final ModConfigSpec.DoubleValue HOE_XP_PER_CROP = BUILDER
            .comment("XP for each ripe crop harvested with a hoe, by right-click or by breaking it. Unripe crops give none.",
                    "Parts are rounded by chance: 0.5 = every other crop on average.")
            .defineInRange("hoeXpPerCrop", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> AREA_HARVEST_LEVELS = BUILDER
            .comment("Area Harvest: hoe levels that make the harvested square bigger. Pairs with areaHarvestSizes. Below the first one only the clicked crop is harvested.")
            .defineList("areaHarvestLevels", List.of(4, 8, 20, 30), () -> 4, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> AREA_HARVEST_SIZES = BUILDER
            .comment("Width of the harvested square at each of those levels: 3 = 3x3, 11 = 11x11. Use odd numbers, 15 at most.")
            .defineList("areaHarvestSizes", List.of(3, 5, 9, 11), () -> 3, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue HOE_HARVEST_DURABILITY = BUILDER
            .comment("Durability one right-click harvest costs, however many crops it harvests. Unbreaking helps. 0 = free.")
            .defineInRange("hoeHarvestDurability", 1, 0, 1000);

    public static final ModConfigSpec.IntValue GREEN_THUMB_LEVEL = BUILDER
            .comment("Hoe level that unlocks Green Thumb: harvesting has a small chance to make a nearby crop grow.")
            .defineInRange("greenThumbLevel", 25, 0, 1000);

    public static final ModConfigSpec.DoubleValue GREEN_THUMB_CHANCE = BUILDER
            .comment("Green Thumb: chance for each ripe crop you harvest to make one nearby crop grow. 0.05 = 5%,",
                    "so a full 11x11 harvest (121 crops) makes about 6 crops grow.")
            .defineInRange("greenThumbChance", 0.05, 0.0, 1.0);

    public static final ModConfigSpec.IntValue GREEN_THUMB_RADIUS = BUILDER
            .comment("Green Thumb: how many blocks away (in each direction, same height) the growing crop can be.")
            .defineInRange("greenThumbRadius", 3, 1, 8);

    public static final ModConfigSpec.IntValue GREEN_THUMB_STAGES = BUILDER
            .comment("Green Thumb: growth stages it adds. Wheat, carrots and potatoes need 7 stages to ripen, beetroots and nether wart 3.")
            .defineInRange("greenThumbStages", 1, 1, 7);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SEED_SAVER_LEVELS = BUILDER
            .comment("Seed Saver: hoe levels at which a harvested crop is more often replanted without using a seed. The first one unlocks it. Only does something while Mass Planting replants.")
            .defineList("seedSaverLevels", List.of(10, 20, 30, 40, 50), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SEED_SAVER_CHANCE = BUILDER
            .comment("Chance per harvested crop, from each level above. Same order as seedSaverLevels. 0.25 = 25%.")
            .defineList("seedSaverChance", List.of(0.05, 0.10, 0.15, 0.20, 0.25), () -> 0.05, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MASS_PLANTING_LEVELS = BUILDER
            .comment("Mass Planting: hoe levels at which sneak + right-click with seeds in the offhand plants a bigger square. The first one unlocks it, and from then on harvested crops are replanted too.")
            .defineList("massPlantingAreaLevels", List.of(6, 10, 25, 35), () -> 6, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MASS_PLANTING_SIZES = BUILDER
            .comment("Width of the planted square at each of those levels: 3 = 3x3, 11 = 11x11. Use odd numbers, 15 at most.")
            .defineList("massPlantingSizes", List.of(3, 5, 9, 11), () -> 3, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue MASS_PLANTING_DURABILITY = BUILDER
            .comment("Durability one Mass Planting click costs, however many crops it plants. Unbreaking helps. 0 = free.")
            .defineInRange("massPlantingDurability", 1, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SOIL_KEEPER_LEVELS = BUILDER
            .comment("Soil Keeper: hoe levels at which the player holding the hoe tramples farmland less often. The first one unlocks it.")
            .defineList("soilKeeperLevels", List.of(30, 40, 50), () -> 30, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SOIL_KEEPER_CHANCE = BUILDER
            .comment("Chance that farmland is not trampled, from each level above. Same order as soilKeeperLevels. 1.0 = never trampled.")
            .defineList("soilKeeperChance", List.of(0.50, 0.75, 1.0), () -> 0.50, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> CULTIVATOR_LEVELS = BUILDER
            .comment("Cultivator: hoe levels at which sneak + right-click with bone meal in the offhand fertilizes a bigger square. The first one unlocks it.")
            .defineList("cultivatorLevels", List.of(40, 45, 50), () -> 40, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> CULTIVATOR_SIZES = BUILDER
            .comment("Width of the fertilized square at each of those levels: 3 = 3x3, 7 = 7x7. Use odd numbers, 15 at most.")
            .defineList("cultivatorSizes", List.of(3, 5, 7), () -> 3, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue CULTIVATOR_DURABILITY = BUILDER
            .comment("Durability one Cultivator click costs, however many crops it fertilizes. Unbreaking helps. 0 = free.")
            .defineInRange("cultivatorDurability", 1, 0, 1000);

    public static final ModConfigSpec.IntValue BOUNTIFUL_HARVEST_LEVEL = BUILDER
            .comment("Hoe level that unlocks Bountiful Harvest: ripe crops sometimes drop one more.")
            .defineInRange("bountifulHarvestLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue BOUNTIFUL_HARVEST_CHANCE = BUILDER
            .comment("Bountiful Harvest: chance per ripe crop. 0.10 = 10%, so a full 11x11 harvest (121 crops) gives about 12 more. Fortune doesn't raise it.")
            .defineInRange("bountifulHarvestChance", 0.10, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Sword and spear ----------------

    static { BUILDER.comment("Swords and spears: at every level ending in 0 (10, 20, 30 ...) the weapon gets more damage and swings faster. Spears use all of these values, except lifesteal.",
            "Both are a share of the weapon's OWN values, e.g. a 5-damage sword with 0.20 gets +1 damage per milestone.").push("sword"); }

    public static final ModConfigSpec.DoubleValue SWORD_DAMAGE_BONUS = BUILDER
            .comment("Extra attack damage per milestone, as a share of the weapon's normal damage. 0.20 = +20%. Also counts for a spear's charge.")
            .defineInRange("damageBonus", 0.20, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue SWORD_SWING_SPEED_BONUS = BUILDER
            .comment("Extra attack (swing) speed per milestone, as a share of the weapon's normal attack speed. 0.20 = +20%.")
            .defineInRange("swingSpeedBonus", 0.20, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue BOSS_KILL_XP = BUILDER
            .comment("Multiplier for health-based weapon XP from #toolleveling:weapon_xp_bosses. Does not change orb drops.")
            .defineInRange("bossKillXpMultiplier", 3.0, 1.0, 100.0);

    public static final ModConfigSpec.DoubleValue SWORD_XP_PER_KILL_HEALTH = BUILDER
            .comment("Swords and spears only get XP when they kill a mob (not per swing): this share of the mob's max health as XP.",
                    "0.1 = 10%: a zombie (20 health) gives 2 XP. Small amounts are rounded by chance. Killing players gives no XP.")
            .defineInRange("xpPerKillHealth", 0.1, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue SWORD_LIFESTEAL = BUILDER
            .comment("Netherite sword perk: heal the player for this share of the melee damage dealt. 0.2 = heal 20% of the damage (default), 1.0 = all of it, 0 = off.")
            .defineInRange("lifesteal", 0.2, 0.0, 10.0);

    public static final ModConfigSpec.BooleanValue LIFESTEAL_MAIN_TARGET_ONLY = BUILDER
            .comment("true = Lifesteal only heals from the mob you aim at. false = every mob in a sweep heals you too, so crowds can heal you faster than they hurt you.")
            .define("lifestealMainTargetOnly", true);

    public static final ModConfigSpec.DoubleValue SWORD_ORB_XP_SHARE = BUILDER
            .comment("Share of a mob's experience orbs the sword or spear absorbs when it kills the mob (the player gets the rest).",
                    "0.05 = 5% (the most allowed). Small amounts are rounded by chance, e.g. 0.25 XP = 25% chance of 1 XP. 0 = off.")
            .defineInRange("orbXpShare", 0.05, 0.0, 0.05);

    public static final ModConfigSpec.DoubleValue SWORD_XP_COST_MULTIPLIER = BUILDER
            .comment("Swords and spears need this many times more XP per level than pickaxes and axes (they also earn XP from orbs). 1.5 = +50%.")
            .defineInRange("xpCostMultiplier", 1.5, 1.0, 10.0);

    static { BUILDER.pop(); }

    // ---------------- Random critical hits ----------------

    static { BUILDER.comment("Random critical hits: melee hits with leveling swords, axes, spears and tridents can be critical without jumping.").push("randomCriticals"); }

    public static final ModConfigSpec.DoubleValue RANDOM_CRITICAL_CHANCE = BUILDER
            .comment("Chance per hit. 0.03 = 3%, 0 = off. The attack bar must be full. A critical hit does 50% more damage, without the part from enchantments.",
                    "Critical hits from jumping always work as normal.")
            .defineInRange("randomCriticalChance", 0.03, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Sword perks ----------------

    static { BUILDER.comment("The four unlockable perks of swords. Each one can be switched off per sword with V. (XP, damage, swing speed and Lifesteal: see sword.)").push("swordPerks"); }

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> WIDE_SWEEP_LEVELS = BUILDER
            .comment("Wide Sweep: sword levels at which sweep attacks cover a bigger area. The first one unlocks it.")
            .defineList("wideSweepLevels", List.of(10, 20, 30, 40, 50), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> WIDE_SWEEP_BLOCKS = BUILDER
            .comment("Extra blocks of sweep radius from each level above (not added up). Same order as wideSweepLevels.",
                    "Minecraft sweeps mobs up to 1 block around the target and 3 blocks from you: both get this much longer.")
            .defineList("wideSweepBlocks", List.of(0.5, 1.0, 1.5, 2.0, 2.5), () -> 0.5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> EXECUTIONER_LEVELS = BUILDER
            .comment("Executioner: sword levels that raise the damage against weakened enemies. The first one unlocks it.")
            .defineList("executionerLevels", List.of(20, 30, 40, 50), () -> 20, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> EXECUTIONER_DAMAGE = BUILDER
            .comment("Extra damage from each level above (not added up). Same order as executionerLevels. 0.15 = +15%.")
            .defineList("executionerDamage", List.of(0.15, 0.20, 0.25, 0.30), () -> 0.15, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue EXECUTIONER_HEALTH = BUILDER
            .comment("Executioner only works on enemies below this share of their max health. 0.2 = 20%.")
            .defineInRange("executionerHealth", 0.2, 0.0, 1.0);

    public static final ModConfigSpec.IntValue BATTLE_FRENZY_LEVEL = BUILDER
            .comment("Sword level that unlocks Battle Frenzy: killing hostile mobs makes you attack faster for a while.")
            .defineInRange("battleFrenzyLevel", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue BATTLE_FRENZY_SPEED = BUILDER
            .comment("Battle Frenzy: extra attack speed per kill (stack). 0.05 = +5%.")
            .defineInRange("battleFrenzySpeed", 0.05, 0.0, 10.0);

    public static final ModConfigSpec.IntValue BATTLE_FRENZY_MAX_STACKS = BUILDER
            .comment("Battle Frenzy: the most stacks you can have. 5 stacks of 5% = +25%.")
            .defineInRange("battleFrenzyMaxStacks", 5, 1, 100);

    public static final ModConfigSpec.DoubleValue BATTLE_FRENZY_SECONDS = BUILDER
            .comment("Battle Frenzy: how many seconds it lasts after your last kill.")
            .defineInRange("battleFrenzySeconds", 8.0, 0.0, 3600.0);

    public static final ModConfigSpec.IntValue FINISHING_BLOW_LEVEL = BUILDER
            .comment("Sword level that unlocks Finishing Blow: killing a hostile mob with a fully charged attack recharges the sword at once.")
            .defineInRange("finishingBlowLevel", 40, 0, 1000);

    static { BUILDER.pop(); }

    // ---------------- Spear perks ----------------

    static { BUILDER.comment("The four special perks of spears. Each one can be switched off per spear with V. (XP, damage and swing speed: see sword.)").push("spear"); }

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> EXTENDED_REACH_LEVELS = BUILDER
            .comment("Extended Reach: spear levels at which stabs and charges reach further. The first one unlocks it.")
            .defineList("extendedReachLevels", List.of(15, 30, 45), () -> 15, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> EXTENDED_REACH_BLOCKS = BUILDER
            .comment("Extra blocks of reach from each level above (not added up). Same order as extendedReachLevels. A normal spear reaches 4.5 blocks.",
                    "A spear you already hold changes when you select it again.")
            .defineList("extendedReachBlocks", List.of(0.5, 1.0, 1.5), () -> 0.5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> IMPALE_LEVELS = BUILDER
            .comment("Impale: spear levels at which a stab drives on into more enemies behind the one you hit. The first one unlocks it.")
            .defineList("impaleLevels", List.of(25, 40, 50), () -> 25, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> IMPALE_TARGETS = BUILDER
            .comment("How many enemies in a row Impale can bring one stab to, from each level above. Same order as impaleLevels.",
                    "Minecraft's own stab already hits every enemy within reach for full damage. Those count here, but are never skipped or weakened.")
            .defineList("impaleTargets", List.of(2, 3, 4), () -> 2, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> IMPALE_DAMAGE = BUILDER
            .comment("Share of the stab's damage for the 2nd, 3rd, 4th ... enemy in the row, when it stands beyond the spear's normal reach. 0.75 = 75%.",
                    "Enemies after the end of this list get the last value.")
            .defineList("impaleDamage", List.of(0.75, 0.50, 0.25), () -> 0.25, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue IMPALE_EXTRA_REACH = BUILDER
            .comment("How many blocks past the spear's reach Impale drives on. Walls stop it.")
            .defineInRange("impaleExtraReach", 3.0, 0.0, 32.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> ARMOR_PIERCER_LEVELS = BUILDER
            .comment("Armor Piercer: spear levels at which stabs and charges ignore more armor. The first one unlocks it.")
            .defineList("armorPiercerLevels", List.of(35, 40, 50), () -> 35, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> ARMOR_PIERCER_SHARES = BUILDER
            .comment("Share of the enemy's armor protection that is ignored from each level above. Same order as armorPiercerLevels. 0.25 = 25%.")
            .defineList("armorPiercerShares", List.of(0.10, 0.15, 0.25), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue RELENTLESS_CHARGE_LEVEL = BUILDER
            .comment("Spear level that unlocks Relentless Charge: a kill during a charge restarts it at full power, and you keep sprinting.")
            .defineInRange("relentlessChargeLevel", 50, 0, 1000);

    static { BUILDER.pop(); }

    // ---------------- Trident ----------------

    static { BUILDER.comment("Tridents: they level from 0 to tridentMaxLevel by killing mobs, in melee, thrown or with Riptide (no tiers, no upgrade).",
            "XP, XP cost and the damage bonus at levels ending in 0 use the values of the sword section, and the durability bonus is durabilityBonus.",
            "The five perks are always active once unlocked.").push("trident"); }

    public static final ModConfigSpec.IntValue TRIDENT_MAX_LEVEL = BUILDER
            .comment("Highest level a trident can reach.")
            .defineInRange("tridentMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TIDAL_THRUST_LEVELS = BUILDER
            .comment("Tidal Thrust: trident levels at which you swim faster while you hold it in your main hand. The first one unlocks it.")
            .defineList("tidalThrustLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> TIDAL_THRUST_SPEED = BUILDER
            .comment("Extra swimming speed from each level above (not added up). Same order as tidalThrustLevels. 0.50 = +50%.")
            .defineList("tidalThrustSpeed", List.of(0.10, 0.20, 0.30, 0.40, 0.50), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> STORM_CHANNEL_LEVELS = BUILDER
            .comment("Storm Channel: trident levels at which it does more damage while rain falls on you. The first one unlocks it.")
            .defineList("stormChannelLevels", List.of(15, 30, 45), () -> 15, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> STORM_CHANNEL_DAMAGE = BUILDER
            .comment("Extra damage from each level above (not added up), for melee, throws and Riptide. Same order as stormChannelLevels. 0.50 = +50%.",
                    "It never raises the extra damage of Impaling.")
            .defineList("stormChannelDamage", List.of(0.15, 0.30, 0.50), () -> 0.15, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SWIFT_RETURN_LEVELS = BUILDER
            .comment("Swift Return: trident levels at which a trident with Loyalty flies back faster. The first one unlocks it.")
            .defineList("swiftReturnLevels", List.of(25, 35, 45), () -> 25, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SWIFT_RETURN_REDUCTION = BUILDER
            .comment("How much shorter the way back takes, from each level above (not added up). Same order as swiftReturnLevels. 0.50 = half the time. 0.90 at most.")
            .defineList("swiftReturnReduction", List.of(0.20, 0.35, 0.50), () -> 0.20, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue AQUA_AFFINITY_LEVEL = BUILDER
            .comment("Trident level that unlocks Aqua Affinity: faster attacks and more damage while your head is underwater.")
            .defineInRange("aquaAffinityLevel", 35, 0, 1000);

    public static final ModConfigSpec.DoubleValue AQUA_AFFINITY_ATTACK_SPEED = BUILDER
            .comment("Aqua Affinity: extra attack speed underwater. 0.15 = +15%.")
            .defineInRange("aquaAffinityAttackSpeed", 0.15, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue AQUA_AFFINITY_DAMAGE = BUILDER
            .comment("Aqua Affinity: extra damage underwater, for melee, throws and Riptide. 0.15 = +15%. Adds up with Storm Channel, and never raises Impaling.")
            .defineInRange("aquaAffinityDamage", 0.15, 0.0, 10.0);

    public static final ModConfigSpec.IntValue RIPTIDE_MASTERY_LEVEL = BUILDER
            .comment("Trident level that unlocks Riptide Mastery: a stronger Riptide launch that costs less durability.")
            .defineInRange("riptideMasteryLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue RIPTIDE_MASTERY_DISTANCE = BUILDER
            .comment("Riptide Mastery: how much stronger the launch is. 0.25 = +25%. In water you get about that much further, in the air it also depends on the angle.")
            .defineInRange("riptideMasteryDistance", 0.25, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue RIPTIDE_MASTERY_DURABILITY_SAVING = BUILDER
            .comment("Riptide Mastery: chance that a launch costs no durability. 0.50 = 50%. Unbreaking still works on the other launches.")
            .defineInRange("riptideMasteryDurabilitySaving", 0.50, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Armor ----------------

    static { BUILDER.comment("Armor (helmet, chestplate, leggings, boots) levels like tools: leather, copper, iron, diamond, netherite.",
            "Levels ending in 5 give durability (durabilityBonus above); levels ending in 0 give more armor.").push("armor"); }

    public static final ModConfigSpec.DoubleValue ARMOR_DAMAGE_XP_SHARE = BUILDER
            .comment("XP from damage you take: every worn leveling piece gets this share of the damage as XP. Counted before your armor makes it smaller.",
                    "0.20 = 20%: taking 10 damage (5 hearts) gives each piece 2 XP. Small amounts are rounded by chance.")
            .defineInRange("armorDamageXpShare", 0.20, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue ARMOR_DAMAGE_XP_CAP = BUILDER
            .comment("The most damage one hit can count for in armorDamageXpShare, so a huge hit (like /kill) doesn't give huge XP. 40 = 20 hearts.")
            .defineInRange("armorDamageXpCap", 40.0, 0.0, 100000.0);

    public static final ModConfigSpec.DoubleValue ARMOR_XP_PER_KILL_HEALTH = BUILDER
            .comment("XP when you kill a mob with any weapon: every worn leveling piece gets this share of the mob's max health.",
                    "0.1 = 10%: a zombie (20 health) gives each piece 2 XP. Killing players gives no XP. 0 = off.")
            .defineInRange("armorXpPerKillHealth", 0.1, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue ARMOR_LEVEL_UP_REPAIR = BUILDER
            .comment("Every level an armor piece gains repairs this share of its max durability. 0.10 = 10%. 0 = off.",
                    "Levels from a Mastery Tome repair too: 5 levels = 50%.")
            .defineInRange("armorLevelUpRepair", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ARMOR_ORB_XP_SHARE = BUILDER
            .comment("Share of a killed mob's XP orbs your armor absorbs (you get the rest). Every worn piece gets that amount. 0.10 = 10%.")
            .defineInRange("armorOrbXpShare", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ARMOR_POINTS_BONUS = BUILDER
            .comment("Extra armor per milestone (levels ending in 0), as a share of the piece's own armor. 0.05 = +5%. 0 = off.")
            .defineInRange("armorPointsBonus", 0.05, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue ARMOR_TOUGHNESS_BONUS = BUILDER
            .comment("Extra armor toughness per milestone (levels ending in 0), as a share of the piece's own toughness. 0.02 = +2%. 0 = off.")
            .defineInRange("armorToughnessBonus", 0.02, 0.0, 10.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> ARMOR_HEALTH_LEVELS = BUILDER
            .comment("Armor levels that give extra max health (each piece on its own). Pairs with armorHealthSteps. Only used when armorHealthEnabled is true.")
            .defineList("armorHealthLevels", List.of(30, 40, 50), () -> 30, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> ARMOR_HEALTH_STEPS = BUILDER
            .comment("Extra max health given at each of those levels, in health points (2 = 1 heart). They add up:",
                    "2, 2, 1 = 1 heart at 30, 1 more at 40, half a heart at 50 = 2.5 hearts per piece, 10 hearts for a full set.")
            .defineList("armorHealthSteps", List.of(2.0, 2.0, 1.0), () -> 2.0, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue QUICK_LEARNER_LEVEL = BUILDER
            .comment("Helmet level that unlocks Quick Learner: more experience from orbs.")
            .defineInRange("quickLearnerLevel", 5, 0, 1000);

    public static final ModConfigSpec.DoubleValue QUICK_LEARNER_BONUS = BUILDER
            .comment("How much more experience orbs give you. 0.10 = +10%. Mending does not use the bonus. 0 = off.")
            .defineInRange("quickLearnerBonus", 0.10, 0.0, 10.0);

    public static final ModConfigSpec.IntValue HELMET_BREATH_LEVEL = BUILDER
            .comment("Helmet level that unlocks longer breath underwater.")
            .defineInRange("helmetBreathLevel", 15, 0, 1000);

    public static final ModConfigSpec.DoubleValue HELMET_BREATH_BONUS = BUILDER
            .comment("How much longer your breath lasts with that perk. 1.0 = +100%, so twice as long (15 seconds -> 30). 0 = off.",
                    "Each level of Respiration also adds 1.0, so with Respiration III it lasts 5x as long instead of 4x.")
            .defineInRange("helmetBreathBonus", 1.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue HELMET_NIGHT_VISION_LEVEL = BUILDER
            .comment("Helmet level that unlocks Night Vision (switch it with the Night Vision key, B).")
            .defineInRange("helmetNightVisionLevel", 30, 0, 1000);

    public static final ModConfigSpec.IntValue HELMET_NIGHT_VISION_LIGHT = BUILDER
            .comment("How bright the helmet's Night Vision makes dark places, as a block light level (a torch is 14, one less per block away from it).",
                    "7 = like standing 7 blocks from a torch. Never brighter than a Night Vision potion, which you reach at about 11.",
                    "A real Night Vision potion always keeps its full brightness.")
            .defineInRange("helmetNightVisionLight", 7, 1, 15);

    public static final ModConfigSpec.IntValue DANGER_SENSE_LEVEL = BUILDER
            .comment("Helmet level that unlocks Danger Sense: while you sneak, hostile mobs near you get an outline that only you see.")
            .defineInRange("dangerSenseLevel", 40, 0, 1000);

    public static final ModConfigSpec.DoubleValue DANGER_SENSE_RADIUS = BUILDER
            .comment("How far away Danger Sense shows mobs, in blocks.")
            .defineInRange("dangerSenseRadius", 12.0, 1.0, 64.0);

    public static final ModConfigSpec.IntValue HELMET_IMMUNITY_LEVEL = BUILDER
            .comment("Helmet level that makes you immune to the Blindness and Darkness effects.")
            .defineInRange("helmetImmunityLevel", 50, 0, 1000);

    public static final ModConfigSpec.IntValue QUICK_CLIMB_LEVEL = BUILDER
            .comment("Leggings level that unlocks Quick Climb: you climb ladders, vines and similar blocks faster.")
            .defineInRange("quickClimbLevel", 5, 0, 1000);

    public static final ModConfigSpec.DoubleValue QUICK_CLIMB_BONUS = BUILDER
            .comment("How much faster you climb up. 0.50 = +50%. Going down stays the same. 0 = off.")
            .defineInRange("quickClimbBonus", 0.50, 0.0, 5.0);

    public static final ModConfigSpec.IntValue LEGGINGS_SPRINT_LEVEL = BUILDER
            .comment("Leggings level that makes sprinting cost less hunger.")
            .defineInRange("leggingsSprintLevel", 15, 0, 1000);

    public static final ModConfigSpec.DoubleValue LEGGINGS_SPRINT_SAVING = BUILDER
            .comment("How much less hunger sprinting and sprint-jumping cost. 0.50 = 50% less, 1.0 = free, 0 = off.")
            .defineInRange("leggingsSprintSaving", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.IntValue LEGGINGS_SPEED_LEVEL = BUILDER
            .comment("Leggings level that makes you move faster.")
            .defineInRange("leggingsSpeedLevel", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue LEGGINGS_SPEED_BONUS = BUILDER
            .comment("How much faster you move with that perk. 0.10 = +10% (a Speed I potion is +20%). 0 = off.")
            .defineInRange("leggingsSpeedBonus", 0.10, 0.0, 10.0);

    public static final ModConfigSpec.IntValue QUICK_RECOVERY_LEVEL = BUILDER
            .comment("Leggings level that unlocks Quick Recovery: Slowness and Weakness end sooner.")
            .defineInRange("quickRecoveryLevel", 40, 0, 1000);

    public static final ModConfigSpec.DoubleValue QUICK_RECOVERY_REDUCTION = BUILDER
            .comment("How much shorter those effects are. 0.50 = half as long. Effects of 2 seconds or less stay as they are. 0 = off.")
            .defineInRange("quickRecoveryReduction", 0.50, 0.0, 0.95);

    public static final ModConfigSpec.IntValue LEGGINGS_SLOWDOWN_LEVEL = BUILDER
            .comment("Leggings level that makes cobwebs, soul sand, honey, sweet berry bushes and powder snow slow you less.")
            .defineInRange("leggingsSlowdownLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue LEGGINGS_SLOWDOWN_REDUCTION = BUILDER
            .comment("How much of that slowdown is taken away. 0.50 = half of it, 1.0 = those blocks never slow you, 0 = off.")
            .defineInRange("leggingsSlowdownReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.IntValue ENVIRONMENTAL_FIRST_LEVEL = BUILDER
            .comment("Chestplate level that unlocks the first stage of Environmental Protection: less damage from cactus, sweet berry bushes and freezing.")
            .defineInRange("environmentalFirstLevel", 5, 0, 1000);

    public static final ModConfigSpec.DoubleValue ENVIRONMENTAL_FIRST_REDUCTION = BUILDER
            .comment("How much less damage those three do in the first stage. 0.50 = 50% less.")
            .defineInRange("environmentalFirstReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.IntValue ENVIRONMENTAL_PROTECTION_LEVEL = BUILDER
            .comment("Chestplate level for the full Environmental Protection: no damage from cactus, sweet berry bushes, freezing and magma blocks,",
                    "less damage from fire and lava, and you burn for a shorter time.")
            .defineInRange("environmentalProtectionLevel", 15, 0, 1000);

    public static final ModConfigSpec.DoubleValue ENVIRONMENTAL_FIRE_REDUCTION = BUILDER
            .comment("How much less damage fire, campfires and burning do. 0.50 = 50% less, 1.0 = none, 0 = normal damage.")
            .defineInRange("environmentalFireReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ENVIRONMENTAL_LAVA_REDUCTION = BUILDER
            .comment("How much less damage lava does. 0.50 = 50% less, 1.0 = none, 0 = normal damage.")
            .defineInRange("environmentalLavaReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ENVIRONMENTAL_BURN_TIME_REDUCTION = BUILDER
            .comment("How much shorter you burn. 0.50 = half as long. Works on what is left after Fire Protection.")
            .defineInRange("environmentalBurnTimeReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.IntValue PURITY_LEVEL = BUILDER
            .comment("Chestplate level that unlocks Purity: Poison and Wither end sooner.")
            .defineInRange("purityLevel", 20, 0, 1000);

    public static final ModConfigSpec.DoubleValue PURITY_REDUCTION = BUILDER
            .comment("How much shorter those effects are. 0.50 = half as long. Effects of 2 seconds or less stay as they are. 0 = off.")
            .defineInRange("purityReduction", 0.50, 0.0, 0.95);

    public static final ModConfigSpec.IntValue GUARDIAN_LEVEL = BUILDER
            .comment("Chestplate level that unlocks Guardian: a barrier that takes damage before your hearts do. The shield above the XP level shows how much is left.")
            .defineInRange("guardianLevel", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue GUARDIAN_ABSORPTION = BUILDER
            .comment("How much damage a full Guardian barrier absorbs, in health points (2 = 1 heart). 6 = 3 hearts.")
            .defineInRange("guardianAbsorption", 6.0, 1.0, 100.0);

    public static final ModConfigSpec.IntValue GUARDIAN_RECHARGE_TIME = BUILDER
            .comment("Seconds without taking damage until the Guardian barrier is full again.")
            .defineInRange("guardianRechargeTime", 15, 1, 3600);

    public static final ModConfigSpec.IntValue SHOCKWAVE_LEVEL = BUILDER
            .comment("Chestplate level that unlocks Shockwave: when an attack breaks the Guardian barrier, it knocks the mobs around you back.",
                    "Damage without an attacker, such as falling, never starts it.")
            .defineInRange("shockwaveLevel", 40, 0, 1000);

    public static final ModConfigSpec.DoubleValue SHOCKWAVE_RADIUS = BUILDER
            .comment("How far the Shockwave reaches, in blocks.")
            .defineInRange("shockwaveRadius", 4.0, 1.0, 32.0);

    public static final ModConfigSpec.DoubleValue SHOCKWAVE_STRENGTH = BUILDER
            .comment("How hard it pushes. 0.4 = like a normal hit, 1.0 = about 5 blocks.")
            .defineInRange("shockwaveStrength", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.IntValue LAST_STAND_LEVEL = BUILDER
            .comment("Chestplate level that unlocks Last Stand: when your health gets low, you take less damage for a while.")
            .defineInRange("lastStandLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue LAST_STAND_HEALTH_THRESHOLD = BUILDER
            .comment("Last Stand starts when a hit leaves you under this share of your max health. 0.25 = 25%.")
            .defineInRange("lastStandHealthThreshold", 0.25, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue LAST_STAND_DAMAGE_REDUCTION = BUILDER
            .comment("How much less damage you take during Last Stand. 0.40 = 40% less.")
            .defineInRange("lastStandDamageReduction", 0.40, 0.0, 1.0);

    public static final ModConfigSpec.IntValue LAST_STAND_DURATION = BUILDER
            .comment("How many seconds Last Stand lasts.")
            .defineInRange("lastStandDuration", 10, 1, 3600);

    public static final ModConfigSpec.IntValue LAST_STAND_COOLDOWN = BUILDER
            .comment("Seconds from the start of Last Stand until it can start again. It only counts down while you are in the world.")
            .defineInRange("lastStandCooldown", 120, 1, 86400);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SOFT_LANDING_LEVELS = BUILDER
            .comment("Boots levels where Soft Landing takes away part of the fall damage. The first one unlocks it, each next one makes it stronger.")
            .defineList("softLandingLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue SOFT_LANDING_REDUCTION = BUILDER
            .comment("How much less fall damage at each of those levels. 0.05 = 5% less per step, so 25% less after five steps. Feather Falling works on what is left.")
            .defineInRange("softLandingReduction", 0.05, 0.0, 1.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> LIGHTFOOT_LEVELS = BUILDER
            .comment("Boots levels where Lightfoot makes you jump higher. The first one unlocks it, each next one makes it stronger.")
            .defineList("lightfootLevels", List.of(15, 30, 45), () -> 15, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue LIGHTFOOT_JUMP_HEIGHT = BUILDER
            .comment("How much higher at each of those levels. 0.15 = +15% jump height per step. A normal jump is 1.25 blocks, with three steps it is 1.8.")
            .defineInRange("lightfootJumpHeight", 0.15, 0.0, 10.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> STEADY_FOOTING_LEVELS = BUILDER
            .comment("Boots levels where Steady Footing makes hits push you back less. The first one unlocks it, each next one makes it stronger.")
            .defineList("steadyFootingLevels", List.of(25, 35, 45), () -> 25, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue STEADY_FOOTING_RESISTANCE = BUILDER
            .comment("How much less knockback at each of those levels. 0.10 = 10% less per step. Adds up with the 10% of each netherite armor piece.")
            .defineInRange("steadyFootingResistance", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.IntValue AIR_STEP_LEVEL = BUILDER
            .comment("Boots level that unlocks Air Step: one extra jump in the air. You get it back when you land.")
            .defineInRange("airStepLevel", 35, 0, 1000);

    public static final ModConfigSpec.IntValue AIR_STEP_DURABILITY_COST = BUILDER
            .comment("Durability one Air Step costs. Unbreaking can save it. 0 = free.")
            .defineInRange("airStepDurabilityCost", 1, 0, 1000);

    public static final ModConfigSpec.IntValue WINDRUNNER_LEVEL = BUILDER
            .comment("Boots level that unlocks Windrunner: a short dash in the air, or a boost while gliding with an elytra, with its own key.")
            .defineInRange("windrunnerLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue WINDRUNNER_DISTANCE = BUILDER
            .comment("How far the dash goes, in blocks.")
            .defineInRange("windrunnerDistance", 4.0, 0.5, 20.0);

    public static final ModConfigSpec.DoubleValue WINDRUNNER_GLIDE_BOOST_TIME = BUILDER
            .comment("While gliding with an elytra, Windrunner pulls you along like a firework rocket for this many seconds. The smallest rocket lasts 1 to 1.5 seconds.",
                    "0.75 with the 5 second cooldown is just enough to stay at the same height when you look slightly up.")
            .defineInRange("windrunnerGlideBoostTime", 0.75, 0.05, 10.0);

    public static final ModConfigSpec.IntValue WINDRUNNER_DURABILITY_COST = BUILDER
            .comment("Durability one dash costs. Unbreaking can save it. 0 = free.")
            .defineInRange("windrunnerDurabilityCost", 2, 0, 1000);

    public static final ModConfigSpec.IntValue WINDRUNNER_COOLDOWN = BUILDER
            .comment("Seconds from one dash until the next one.")
            .defineInRange("windrunnerCooldown", 5, 0, 3600);

    public static final ModConfigSpec.DoubleValue STEP_HEIGHT = BUILDER
            .comment("How high the Step Assist card lets you step, in blocks. Normal is 0.6 (slabs); 1.0 = a full block.")
            .defineInRange("stepHeight", 1.0, 0.6, 3.0);

    static { BUILDER.pop(); }

    // ---------------- Shield ----------------

    static { BUILDER.comment("Shields level up too. They have no tiers and no upgrade, just their own level cap.",
            "Levels ending in 5 give durability (durabilityBonus above).",
            "Shields also have five special perks. Players can switch Shield Bash and Deflection off with V, the others are always active.").push("shield"); }

    public static final ModConfigSpec.IntValue SHIELD_MAX_LEVEL = BUILDER
            .comment("Highest level a shield can reach.")
            .defineInRange("shieldMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.DoubleValue SHIELD_BLOCK_XP_PER_DAMAGE = BUILDER
            .comment("XP for a successful block: this much per point of damage blocked (at least 1 XP per block). A zombie hit is about 3 damage.")
            .defineInRange("shieldBlockXpPerDamage", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue SHIELD_ORB_XP_SHARE = BUILDER
            .comment("Share of a killed mob's XP orbs your shield absorbs while you hold it (you get the rest). 0.03 = 3%.")
            .defineInRange("shieldOrbXpShare", 0.03, 0.0, 1.0);

    public static final ModConfigSpec.IntValue QUICK_GUARD_LEVEL = BUILDER
            .comment("Shield level that unlocks Quick Guard: the shield blocks the moment you raise it, without the 0.25 second delay.")
            .defineInRange("quickGuardLevel", 10, 0, 1000);

    public static final ModConfigSpec.IntValue UNSHAKEN_LEVEL = BUILDER
            .comment("Shield level that unlocks Unshaken: axes disable the shield for a shorter time.")
            .defineInRange("unshakenLevel", 20, 0, 1000);

    public static final ModConfigSpec.DoubleValue UNSHAKEN_REDUCTION = BUILDER
            .comment("How much shorter. 0.50 = half as long: 2.5 seconds instead of 5.")
            .defineInRange("unshakenReduction", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.IntValue SHIELD_THORNS_LEVEL = BUILDER
            .comment("Shield level that unlocks Thorns: blocked attacks hurt the attacker.")
            .defineInRange("shieldThornsLevel", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue SHIELD_THORNS_SHARE = BUILDER
            .comment("Thorns: share of the blocked damage sent back to the attacker. 0.25 = 25%.")
            .defineInRange("shieldThornsShare", 0.25, 0.0, 10.0);

    public static final ModConfigSpec.IntValue SHIELD_BASH_LEVEL = BUILDER
            .comment("Shield level that unlocks Shield Bash: attack while you block to knock the mobs in front of you back.")
            .defineInRange("shieldBashLevel", 40, 0, 1000);

    public static final ModConfigSpec.DoubleValue SHIELD_BASH_RANGE = BUILDER
            .comment("How far Shield Bash reaches, in blocks.")
            .defineInRange("shieldBashRange", 3.5, 1.0, 16.0);

    public static final ModConfigSpec.DoubleValue SHIELD_BASH_STRENGTH = BUILDER
            .comment("How hard it pushes. 0.4 = like a normal hit, 1.0 = about 5 blocks.")
            .defineInRange("shieldBashStrength", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue SHIELD_BASH_COOLDOWN = BUILDER
            .comment("Seconds until the next Shield Bash.")
            .defineInRange("shieldBashCooldown", 5.0, 0.0, 3600.0);

    public static final ModConfigSpec.IntValue DEFLECTION_LEVEL = BUILDER
            .comment("Shield level that unlocks Deflection: blocked arrows, fireballs, wither skulls, shulker bullets and wind charges fly back at the shooter.")
            .defineInRange("deflectionLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue OFFHAND_SHIELD_LOWERING = BUILDER
            .comment("First person: how much lower the offhand shield is held while you don't block.",
                    "0 = the normal Minecraft height, 0.28 = only the top edge shows, 0.5 = out of view.")
            .defineInRange("offhandShieldLowering", 0.28, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Bow and crossbow ----------------

    static { BUILDER.comment("Bows and crossbows level up too. No tiers and no upgrade, just their own level cap.",
            "Levels ending in 5 give durability, levels ending in 0 give faster drawing.",
            "Bows also have six special perks. Players can switch Hunter's Mark and Ricochet off with V, the others are always active.").push("bow"); }

    public static final ModConfigSpec.IntValue BOW_MAX_LEVEL = BUILDER
            .comment("Highest level a bow or crossbow can reach.")
            .defineInRange("bowMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.DoubleValue BOW_DRAW_SPEED_BONUS = BUILDER
            .comment("Faster drawing (bow) and loading (crossbow) per milestone (levels ending in 0). 0.20 = +20%.")
            .defineInRange("drawSpeedBonus", 0.20, 0.0, 10.0);

    public static final ModConfigSpec.IntValue CROSSBOW_MIN_LOAD_TICKS = BUILDER
            .comment("The draw speed bonus never makes a crossbow load in fewer ticks than this (20 ticks = 1 second), also with Quick Charge IV.",
                    "5 = a quarter of a second. 1 = no limit.")
            .defineInRange("crossbowMinLoadTicks", 5, 1, 25);

    public static final ModConfigSpec.DoubleValue BOW_DAMAGE_BONUS = BUILDER
            .comment("More arrow damage per milestone (levels ending in 0), stacking on top of each other:",
                    "0.15 = +15% each time, so 6 -> 6.9 -> 7.9 -> 9.1 -> 10.5 -> 12.1 at level 50.")
            .defineInRange("bowDamageBonus", 0.15, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue BOW_POWER_PERK_SHARE = BUILDER
            .comment("How much of the extra damage from Power the damage perk (bowDamageBonus) also raises.",
                    "0 = none: the perk only raises the arrow's own damage, and Power is added as in vanilla. 1 = all of it.",
                    "Level 50 bow with Power V, before the random critical bonus: 0 = 21 damage, 0.5 = 26, 1 = 30.")
            .defineInRange("bowPowerPerkShare", 0.0, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue BOW_XP_PER_KILL_HEALTH = BUILDER
            .comment("XP when an arrow from your bow/crossbow kills a mob: this share of the mob's max health. 0.1 = a zombie gives 2 XP.")
            .defineInRange("bowXpPerKillHealth", 0.1, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue BOW_ORB_XP_SHARE = BUILDER
            .comment("Share of the XP orbs of a mob killed by your arrow that the bow absorbs (you get the rest). 0.05 = 5%.")
            .defineInRange("bowOrbXpShare", 0.05, 0.0, 1.0);

    // The special perks of bows. Crossbows don't have them.

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> STEADY_AIM_LEVELS = BUILDER
            .comment("Steady Aim: bow levels at which fully drawn arrows spread less. The first one unlocks it.")
            .defineList("steadyAimLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> STEADY_AIM_REDUCTION = BUILDER
            .comment("How much of the random spread goes away, from each level above (not added up). Same order as steadyAimLevels. 0.50 = half, 1 = always exactly on the crosshair.")
            .defineList("steadyAimReduction", List.of(0.10, 0.20, 0.30, 0.40, 0.50), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MOBILE_ARCHER_LEVELS = BUILDER
            .comment("Mobile Archer: bow levels at which you walk faster while drawing. The first one unlocks it.")
            .defineList("mobileArcherLevels", List.of(15, 30, 45), () -> 15, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> MOBILE_ARCHER_SPEED = BUILDER
            .comment("Share of your normal walking speed you keep while drawing, from each level above (not added up). Same order as mobileArcherLevels.",
                    "Without the perk it is 0.20. 1 = no slowdown. You never sprint while drawing.")
            .defineList("mobileArcherSpeed", List.of(0.35, 0.50, 0.65), () -> 0.35, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> LONGSHOT_LEVELS = BUILDER
            .comment("Longshot: bow levels at which fully drawn arrows do more damage to enemies far away. The first one unlocks it.")
            .defineList("longshotLevels", List.of(25, 35, 45), () -> 25, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> LONGSHOT_DAMAGE = BUILDER
            .comment("The most extra damage, from each level above (not added up). Same order as longshotLevels. 0.30 = +30%.",
                    "It never raises the extra damage of Power.")
            .defineList("longshotDamage", List.of(0.10, 0.20, 0.30), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.DoubleValue LONGSHOT_MIN_DISTANCE = BUILDER
            .comment("Longshot: distance in blocks at which the extra damage starts. From here it grows evenly up to longshotMaxDistance.")
            .defineInRange("longshotMinDistance", 15.0, 0.0, 500.0);

    public static final ModConfigSpec.DoubleValue LONGSHOT_MAX_DISTANCE = BUILDER
            .comment("Longshot: distance in blocks at which the extra damage reaches its maximum.")
            .defineInRange("longshotMaxDistance", 40.0, 0.0, 500.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> HUNTERS_MARK_LEVELS = BUILDER
            .comment("Hunter's Mark: bow levels at which fully drawn hits outline hostile mobs for longer. The first one unlocks it.")
            .defineList("huntersMarkLevels", List.of(35, 45, 50), () -> 35, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> HUNTERS_MARK_SECONDS = BUILDER
            .comment("How many seconds the outline stays, from each level above (not added up). Same order as huntersMarkLevels.")
            .defineList("huntersMarkSeconds", List.of(3.0, 5.0, 8.0), () -> 3.0, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue QUICK_NOCK_LEVEL = BUILDER
            .comment("Bow level that unlocks Quick Nock: killing a hostile mob with an arrow makes the next draw shorter.")
            .defineInRange("quickNockLevel", 45, 0, 1000);

    public static final ModConfigSpec.DoubleValue QUICK_NOCK_REDUCTION = BUILDER
            .comment("Quick Nock: how much shorter the next draw is, after the normal draw speed bonus. 0.25 = 25% shorter.")
            .defineInRange("quickNockReduction", 0.25, 0.0, 0.9);

    public static final ModConfigSpec.DoubleValue QUICK_NOCK_SECONDS = BUILDER
            .comment("Quick Nock: how many seconds you have to start drawing.")
            .defineInRange("quickNockSeconds", 5.0, 0.1, 600.0);

    public static final ModConfigSpec.IntValue QUICK_NOCK_MIN_DRAW_TICKS = BUILDER
            .comment("Quick Nock never makes a full draw shorter than this (20 ticks = 1 second).")
            .defineInRange("quickNockMinDrawTicks", 5, 1, 20);

    public static final ModConfigSpec.IntValue RICOCHET_LEVEL = BUILDER
            .comment("Bow level that unlocks Ricochet: a fully drawn hit on a hostile mob can bounce to other hostile mobs nearby.")
            .defineInRange("ricochetLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue RICOCHET_CHANCE = BUILDER
            .comment("Ricochet: chance per shot. 0.25 = 25%. Later bounces of the same shot need no luck, only another mob.")
            .defineInRange("ricochetChance", 0.25, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue RICOCHET_RADIUS = BUILDER
            .comment("Ricochet: how many blocks away the next mob can be.")
            .defineInRange("ricochetRadius", 6.0, 0.5, 32.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> RICOCHET_DAMAGE = BUILDER
            .comment("Ricochet: damage of each bounce as a share of the first hit. The number of values is the most bounces per shot.",
                    "The first hit counts here without Power, Longshot and the random critical bonus.")
            .defineList("ricochetDamage", List.of(0.50, 0.25), () -> 0.50, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue RICOCHET_DURABILITY = BUILDER
            .comment("Ricochet: durability for each bounce that hits. Unbreaking still helps.")
            .defineInRange("ricochetDurability", 1, 0, 100);

    static { BUILDER.pop(); }

    // ---------------- Fishing rod ----------------

    static { BUILDER.comment("Fishing rods: they level from 0 to fishingRodMaxLevel with every catch (no tiers, no upgrade).",
            "Levels ending in 5 give durability, levels ending in 0 give faster bites and more luck.").push("fishingRod"); }

    public static final ModConfigSpec.IntValue FISHING_ROD_MAX_LEVEL = BUILDER
            .comment("Highest level a fishing rod can reach.")
            .defineInRange("fishingRodMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.IntValue FISHING_XP_FISH = BUILDER
            .comment("XP for catching a fish (every item in the tags minecraft:fishes and toolleveling:bountiful_catch_fish).")
            .defineInRange("fishingXpFish", 12, 0, 100000);

    public static final ModConfigSpec.IntValue FISHING_XP_JUNK = BUILDER
            .comment("XP for catching junk: everything that is not fish or treasure.")
            .defineInRange("fishingXpJunk", 3, 0, 100000);

    public static final ModConfigSpec.IntValue FISHING_XP_SPECIAL = BUILDER
            .comment("Additional XP for each successful special treasure roll, including Shipwreck Treasure.")
            .defineInRange("fishingXpSpecialTreasure", 50, 0, 100000);

    public static final ModConfigSpec.IntValue FISHING_XP_TREASURE = BUILDER
            .comment("XP for catching treasure: the items in fishingTreasureItems, and anything enchanted.")
            .defineInRange("fishingXpTreasure", 30, 0, 100000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FISHING_TREASURE_ITEMS = BUILDER
            .comment("Items that count as treasure (item IDs). Enchanted items, like a treasure fishing rod, always count.",
                    "Add treasure from other mods or data packs here.")
            .defineListAllowEmpty("fishingTreasureItems",
                    List.of("minecraft:enchanted_book", "minecraft:name_tag", "minecraft:saddle",
                            "minecraft:nautilus_shell", "minecraft:bow"),
                    () -> "minecraft:nautilus_shell", entry -> entry instanceof String);

    public static final ModConfigSpec.DoubleValue FISHING_DURABILITY_BONUS = BUILDER
            .comment("Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%.")
            .defineInRange("fishingDurabilityBonus", 0.50, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue FISHING_SHIPWRECK_CHANCE = BUILDER
            .comment("At the rod's top level: chance per catch to also get one random item from the shipwreck treasure chest. 0.01 = 1%. 0 = off.",
                    "Treasure Sense raises it (1% becomes 1.5% at level 50).")
            .defineInRange("fishingShipwreckChance", 0.01, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue FISHING_BITE_SPEED_BONUS = BUILDER
            .comment("Faster bites per milestone (levels ending in 0). 0.20 = +20%, so at level 50 the wait for a fish is half as long.",
                    "Works on the time that is left after the Lure enchantment.")
            .defineInRange("biteSpeedBonus", 0.20, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue FISHING_LUCK_BONUS = BUILDER
            .comment("Extra luck per milestone (levels ending in 0). 1.0 = the same as one level of Luck of the Sea, and it adds to that enchantment.",
                    "More luck = more treasure and less junk. Treasure still needs open water, like in normal Minecraft.")
            .defineInRange("fishingLuckBonus", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> QUICK_CAST_LEVELS = BUILDER
            .comment("Quick Cast: rod levels at which the bobber flies to the water faster. The first one unlocks it.")
            .defineList("quickCastLevels", List.of(5, 15, 25, 35, 45), () -> 5, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> QUICK_CAST_REDUCTION = BUILDER
            .comment("How much shorter the flight takes from each level above (not added up). Same order as quickCastLevels. 0.25 = 25% less time.",
                    "It lands in the same place. The wait for a bite does not change.")
            .defineList("quickCastReduction", List.of(0.05, 0.10, 0.15, 0.20, 0.25), () -> 0.05, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> BOUNTIFUL_CATCH_LEVELS = BUILDER
            .comment("Bountiful Catch: rod levels at which a second fish gets more likely. The first one unlocks it.",
                    "Which items count as fish: the item tag toolleveling:bountiful_catch_fish (data pack).")
            .defineList("bountifulCatchLevels", List.of(10, 20, 30, 40), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> BOUNTIFUL_CATCH_CHANCE = BUILDER
            .comment("Chance per caught fish of one more of the same fish, from each level above. Same order as bountifulCatchLevels. 0.20 = 20%.")
            .defineList("bountifulCatchChance", List.of(0.05, 0.10, 0.15, 0.20), () -> 0.05, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> LURE_MASTER_LEVELS = BUILDER
            .comment("Lure Master: rod levels at which treasure gets more likely. The first one unlocks it.")
            .defineList("lureMasterLevels", List.of(20, 30, 40), () -> 20, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> LURE_MASTER_BONUS = BUILDER
            .comment("How much bigger the treasure chance gets from each level above, after luck. Same order as lureMasterLevels.",
                    "0.30 turns a 20% chance into 26%. Fish and junk both get rarer to make room. Still needs open water.")
            .defineList("lureMasterBonus", List.of(0.10, 0.20, 0.30), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> DEEP_ANGLER_LEVELS = BUILDER
            .comment("Deep Angler: rod levels at which the bobber sinks deeper and catches fly to you faster. The first one unlocks it.")
            .defineList("deepAnglerLevels", List.of(30, 40, 50), () -> 30, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> DEEP_ANGLER_DEPTH = BUILDER
            .comment("How many blocks below the surface the bobber sinks at most, from each level above (0 to 16). Same order as deepAnglerLevels.",
                    "It stops earlier when the water is not deep enough. The depth itself does not change what you catch.")
            .defineList("deepAnglerDepth", List.of(2, 3, 4), () -> 2, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> DEEP_ANGLER_RETRIEVAL_SPEED = BUILDER
            .comment("How much faster caught items fly to you, from each level above. Same order as deepAnglerLevels. 0.75 = +75%.",
                    "Hooked mobs and boats are pulled with the normal force.")
            .defineList("deepAnglerRetrievalSpeed", List.of(0.25, 0.50, 0.75), () -> 0.25, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TREASURE_SENSE_LEVELS = BUILDER
            .comment("Treasure Sense: rod levels at which special loot gets more likely. The first one unlocks it.",
                    "It also opens the extra loot sources in data/toolleveling/fishing_special_loot (data packs can change them or add more).")
            .defineList("treasureSenseLevels", List.of(40, 50), () -> 40, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> TREASURE_SENSE_BONUS = BUILDER
            .comment("How much bigger the chance of special loot gets, from each level above. Same order as treasureSenseLevels.",
                    "Counts for Shipwreck Treasure too: 0.50 turns 1% into 1.5%.")
            .defineList("treasureSenseBonus", List.of(0.25, 0.50), () -> 0.25, o -> o instanceof Number);

    static { BUILDER.pop(); }

    // ---------------- Shears ----------------

    static { BUILDER.comment("Shears: they level from 0 to shearsMaxLevel by shearing and cutting (no tiers, no upgrade).",
            "Levels ending in 5 give durability, levels ending in 0 give cutting speed (speedBonus above).").push("shears"); }

    public static final ModConfigSpec.IntValue SHEARS_MAX_LEVEL = BUILDER
            .comment("Highest level shears can reach.")
            .defineInRange("shearsMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.DoubleValue SHEARS_DURABILITY_BONUS = BUILDER
            .comment("Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%.")
            .defineInRange("shearsDurabilityBonus", 0.50, 0.0, 10.0);

    public static final ModConfigSpec.IntValue SHEARS_XP_PER_WOOL = BUILDER
            .comment("XP for each wool a sheep drops when you shear it.")
            .defineInRange("shearsXpPerWool", 3, 0, 100000);

    public static final ModConfigSpec.IntValue SHEARS_XP_MUSHROOMS = BUILDER
            .comment("XP for shearing a mooshroom or a bogged.")
            .defineInRange("shearsXpMushrooms", 5, 0, 100000);

    public static final ModConfigSpec.IntValue SHEARS_XP_PER_HONEYCOMB = BUILDER
            .comment("XP for each honeycomb you take from a beehive or bee nest.")
            .defineInRange("shearsXpPerHoneycomb", 3, 0, 100000);

    public static final ModConfigSpec.DoubleValue SHEARS_XP_PER_BLOCK = BUILDER
            .comment("XP for each natural leaf, vine or cobweb you cut. Placed ones give none.",
                    "Parts are rounded by chance: 0.5 = every other block on average.")
            .defineInRange("shearsXpPerBlock", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MASS_SHEARING_LEVELS = BUILDER
            .comment("Mass Shearing (sneak + right-click a sheep): levels at which it shears more sheep. The first one unlocks it.")
            .defineList("massShearingLevels", List.of(10, 20, 30, 40, 50), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MASS_SHEARING_SIZES = BUILDER
            .comment("Most sheep sheared at once from each level above (the one you click counts). Same order as massShearingLevels.")
            .defineList("massShearingSizes", List.of(3, 5, 8, 12, 16), () -> 3, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MASS_SHEARING_RADII = BUILDER
            .comment("How many blocks from the clicked sheep the others may be, from each level above. At most 32.")
            .defineList("massShearingRadii", List.of(2, 3, 4, 5, 6), () -> 2, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> HEDGE_TRIMMER_LEVELS = BUILDER
            .comment("Hedge Trimmer (hold Sneak or the Vein Miner key while cutting): levels at which it cuts more connected leaves, vines, cobwebs or small plants.",
                    "The first one unlocks it.")
            .defineList("hedgeTrimmerLevels", List.of(10, 20, 30, 40, 50), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> HEDGE_TRIMMER_SIZES = BUILDER
            .comment("Most blocks cut at once from each level above (the one you cut counts). Same order as hedgeTrimmerLevels. At most 1024.")
            .defineList("hedgeTrimmerSizes", List.of(8, 16, 32, 64, 128), () -> 8, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue HEDGE_TRIMMER_VOID_MAX_BLOCKS = BUILDER
            .comment("Most blocks cut at once while Hedge Trimmer is on Void (Void Filter card: destroys what it cuts), whatever the level.",
                    "On Void each extra block also costs hunger, as much as an extra ore with Vein Miner (exhaustionPerExtraBlock).")
            .defineInRange("hedgeTrimmerVoidMaxBlocks", 64, 1, 1024);

    public static final ModConfigSpec.BooleanValue HEDGE_TRIMMER_MIX_PLANTS = BUILDER
            .comment("true = small plants (grass, ferns, flowers, leaf litter ...) are all cut together. false = only plants of the same kind as the one you cut.")
            .define("hedgeTrimmerMixPlants", true);

    public static final ModConfigSpec.BooleanValue HEDGE_TRIMMER_OUTLINE = BUILDER
            .comment("While you hold the key and look at something Hedge Trimmer cuts, the blocks that will be cut get an outline. false = no outline.")
            .define("hedgeTrimmerOutline", true);

    public static final ModConfigSpec.BooleanValue HEDGE_TRIMMER_OUTLINE_THROUGH_BLOCKS = BUILDER
            .comment("true = you also see that outline through other blocks. false = only where you can see the blocks.")
            .define("hedgeTrimmerOutlineThroughBlocks", false);

    public static final ModConfigSpec.IntValue GENTLE_HARVEST_LEVEL = BUILDER
            .comment("Shears level that unlocks Gentle Harvest: taking honeycomb without a campfire doesn't anger the bees.")
            .defineInRange("gentleHarvestLevel", 30, 0, 1000);

    public static final ModConfigSpec.IntValue MASTER_SHEARER_LEVEL = BUILDER
            .comment("Shears level that unlocks Master Shearer: more wool per sheep.")
            .defineInRange("masterShearerLevel", 50, 0, 1000);

    public static final ModConfigSpec.IntValue MASTER_SHEARER_EXTRA_WOOL_MIN = BUILDER
            .comment("Master Shearer: least extra wool per sheep. A sheep normally drops 1 to 3, so 1 to 2 extra makes 2 to 5.")
            .defineInRange("masterShearerExtraWoolMin", 1, 0, 64);

    public static final ModConfigSpec.IntValue MASTER_SHEARER_EXTRA_WOOL_MAX = BUILDER
            .comment("Master Shearer: most extra wool per sheep.")
            .defineInRange("masterShearerExtraWoolMax", 2, 0, 64);

    static { BUILDER.pop(); }

    // ---------------- Brush ----------------

    static { BUILDER.comment("Brushes: they level from 0 to brushMaxLevel by brushing out suspicious sand and gravel (no tiers, no upgrade).",
            "Levels ending in 5 give durability, levels ending in 0 give brushing speed (speedBonus above).").push("brush"); }

    public static final ModConfigSpec.IntValue BRUSH_MAX_LEVEL = BUILDER
            .comment("Highest level a brush can reach.")
            .defineInRange("brushMaxLevel", 50, 1, 1000);

    public static final ModConfigSpec.DoubleValue BRUSH_DURABILITY_BONUS = BUILDER
            .comment("Extra max durability per milestone (levels ending in 5), used instead of durabilityBonus. 0.50 = +50%.")
            .defineInRange("brushDurabilityBonus", 0.50, 0.0, 10.0);

    public static final ModConfigSpec.IntValue BRUSH_XP_EXCAVATION = BUILDER
            .comment("XP for every suspicious block you brush out completely, whatever is in it.")
            .defineInRange("brushXpPerBlock", 150, 0, 100000);

    public static final ModConfigSpec.IntValue BRUSH_XP_SHERD = BUILDER
            .comment("Extra XP for each pottery sherd that comes out, on top of brushXpPerBlock.")
            .defineInRange("brushXpSherd", 75, 0, 100000);

    public static final ModConfigSpec.IntValue BRUSH_XP_TEMPLATE = BUILDER
            .comment("Extra XP for each smithing template that comes out, on top of brushXpPerBlock.")
            .defineInRange("brushXpTemplate", 150, 0, 100000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> CAREFUL_EXCAVATION_LEVELS = BUILDER
            .comment("Careful Excavation: brush levels at which brushing out a block more often costs no durability. The first one unlocks it.")
            .defineList("carefulExcavationLevels", List.of(10, 20, 30, 40), () -> 10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> CAREFUL_EXCAVATION_CHANCE = BUILDER
            .comment("Chance to use no durability, from each level above. Same order as carefulExcavationLevels. 0.40 = 40%. Unbreaking still works too.")
            .defineList("carefulExcavationChance", List.of(0.10, 0.20, 0.30, 0.40), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> ARCHAEOLOGISTS_EYE_LEVELS = BUILDER
            .comment("Archaeologist's Eye: brush levels at which you see suspicious blocks from farther away (they get an outline while you hold the brush). The first one unlocks it.")
            .defineList("archaeologistsEyeLevels", List.of(20, 40), () -> 20, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> ARCHAEOLOGISTS_EYE_RANGES = BUILDER
            .comment("How many blocks away you see them, from each level above. Same order as archaeologistsEyeLevels. 64 at most.")
            .defineList("archaeologistsEyeRanges", List.of(8.0, 16.0), () -> 8.0, o -> o instanceof Number n && n.doubleValue() > 0 && n.doubleValue() <= 64);

    public static final ModConfigSpec.BooleanValue ARCHAEOLOGISTS_EYE_THROUGH_BLOCKS = BUILDER
            .comment("true = you also see buried suspicious blocks, through other blocks. false = only the ones in plain sight.")
            .define("archaeologistsEyeThroughBlocks", true);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> HIDDEN_RELICS_LEVELS = BUILDER
            .comment("Hidden Relics: brush levels at which an additional item gets more likely. The first one unlocks it.")
            .defineList("hiddenRelicsLevels", List.of(30, 40), () -> 30, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> HIDDEN_RELICS_CHANCE = BUILDER
            .comment("Chance per suspicious block of one more item from the same loot, from each level above. Same order as hiddenRelicsLevels. 0.20 = 20%.")
            .defineList("hiddenRelicsChance", List.of(0.10, 0.20), () -> 0.10, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> ARTIFACT_HUNTER_LEVELS = BUILDER
            .comment("Artifact Hunter: brush levels at which rare artifacts get more likely. The first one unlocks it.",
                    "Which items are rare: the item tag toolleveling:rare_artifacts (data pack).")
            .defineList("artifactHunterLevels", List.of(40, 50), () -> 40, o -> o instanceof Number);

    public static final ModConfigSpec.ConfigValue<List<? extends Double>> ARTIFACT_HUNTER_BONUS = BUILDER
            .comment("How much bigger the chance of a rare artifact gets, from each level above. Same order as artifactHunterLevels.",
                    "0.40 turns a 10% chance into 14%. It does nothing for blocks that can't have rare artifacts.")
            .defineList("artifactHunterBonus", List.of(0.20, 0.40), () -> 0.20, o -> o instanceof Number);

    public static final ModConfigSpec.IntValue ANCIENT_DISCOVERY_LEVEL = BUILDER
            .comment("Brush level that unlocks Ancient Discovery: a small chance of an extra, exclusive treasure.",
                    "What it can be: the loot table toolleveling:archaeology/ancient_discovery (data pack).")
            .defineInRange("ancientDiscoveryLevel", 50, 0, 1000);

    public static final ModConfigSpec.DoubleValue ANCIENT_DISCOVERY_CHANCE = BUILDER
            .comment("Chance per suspicious block of an Ancient Discovery. 0.02 = 2%.")
            .defineInRange("ancientDiscoveryChance", 0.02, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Repair kit ----------------

    static { BUILDER.comment("Repair kit: charge it in a crafting grid with ingots and gems. While it is anywhere in your inventory",
            "it repairs worn armor when it gets low. Tools: right-click the kit onto them in your inventory.").push("repairKit"); }

    // New names on purpose: worlds save their config, so with the old names they would keep the old repair point numbers.
    public static final int MAX_REPAIR_KIT_CAPACITY = 1000000;

    public static final ModConfigSpec.BooleanValue REPAIR_KIT_ACCEPT_MODDED_INGOTS = BUILDER.define("repairKitAcceptModdedIngots", true);
    public static final ModConfigSpec.IntValue REPAIR_KIT_MODDED_INGOT_VALUE = BUILDER.defineInRange("repairKitModdedIngotValue", 100, 0, MAX_REPAIR_KIT_CAPACITY);
    public static final ModConfigSpec.BooleanValue REPAIR_KIT_ACCEPT_MODDED_BLOCKS = BUILDER.define("repairKitAcceptModdedBlocks", true);

    // Durability restored per 100 stored units, including manual and automatic repairs.
    public static final ModConfigSpec.IntValue CRUDE_EFFICIENCY = BUILDER.defineInRange("crudeRepairKitEfficiency", 100, 100, 1000);
    public static final ModConfigSpec.IntValue NORMAL_EFFICIENCY = BUILDER.defineInRange("repairKitEfficiency", 110, 100, 1000);
    public static final ModConfigSpec.IntValue ADVANCED_EFFICIENCY = BUILDER.defineInRange("advancedRepairKitEfficiency", 125, 100, 1000);

    public static final ModConfigSpec.IntValue REPAIR_KIT_CAPACITY = BUILDER
            .comment("Most stored units in one normal Repair Kit, before repair efficiency.")
            .defineInRange("repairKitCapacity", 25000, 1, MAX_REPAIR_KIT_CAPACITY);

    public static final ModConfigSpec.IntValue CRUDE_REPAIR_KIT_CAPACITY = BUILDER
            .comment("Most durability one Crude Repair Kit can store. The crude kit never auto-repairs and doesn't fit in a Tool Belt.")
            .defineInRange("crudeRepairKitCapacity", 5000, 1, MAX_REPAIR_KIT_CAPACITY);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> REPAIR_KIT_MATERIALS = BUILDER
            .comment("Items that charge the kits, as item ID=durability. Items from other mods work too.",
                    "The vanilla storage blocks (copper, iron, gold, emerald, diamond, netherite) work without being listed:",
                    "they give 9 times their item's durability. Quartz and amethyst blocks give 4 times their material value.",
                    "List a block yourself to give it another value (0 = not usable).")
            .defineListAllowEmpty("repairKitMaterials",
                    List.of("minecraft:copper_ingot=60", "minecraft:iron_ingot=100", "minecraft:gold_ingot=150",
                            "minecraft:emerald=200", "minecraft:diamond=800", "minecraft:netherite_ingot=4000",
                            "minecraft:quartz=40", "minecraft:amethyst_shard=75", "minecraft:netherite_scrap=1000", "minecraft:nether_star=15000"),
                    () -> "minecraft:iron_ingot=100",
                    o -> o instanceof String text && text.contains("="));

    public static final ModConfigSpec.DoubleValue REPAIR_KIT_THRESHOLD = BUILDER
            .comment("The kit auto-repairs worn armor once its durability left is at or below this share. 0.10 = 10%.",
                    "1.0 = repair any damage. Also used for tools in a Tool Belt, and for held items and Curios items with a kit in a Tool Belt.")
            .defineInRange("repairKitThreshold", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.IntValue REPAIR_KIT_CHECK_SECONDS = BUILDER
            .comment("How often (in seconds) a kit in your inventory checks your armor for auto-repair.")
            .defineInRange("repairKitInventoryCheckSeconds", 30, 1, 3600);

    public static final ModConfigSpec.IntValue REPAIR_KIT_CURIOS_CHECK_SECONDS = BUILDER
            .comment("How often (in seconds) a kit in the Tool Belt checks held items, armor and items in Curios slots.",
                    "It repairs them at the same durability share as above.")
            .defineInRange("repairKitCuriosCheckSeconds", 30, 1, 3600);

    public static final ModConfigSpec.IntValue ADVANCED_REPAIR_KIT_CAPACITY = BUILDER
            .comment("Most durability one Advanced Repair Kit can store.")
            .defineInRange("advancedRepairKitCapacity", 100000, 1, MAX_REPAIR_KIT_CAPACITY);

    public static final ModConfigSpec.IntValue ADVANCED_REPAIR_KIT_INTERVAL_TICKS = BUILDER
            .comment("How often an Advanced Repair Kit in the Tool Belt repairs, in ticks. 20 ticks = 1 second.",
                    "Loose in the inventory it uses repairKitInventoryCheckSeconds, like the normal kit.")
            .defineInRange("advancedRepairKitIntervalTicks", 200, 1, 72000);

    public static final ModConfigSpec.DoubleValue ADVANCED_REPAIR_KIT_THRESHOLD = BUILDER
            .comment("The threshold of every category on a new Advanced Repair Kit. 0.10 = 10%. Players change it in the kit's window.")
            .defineInRange("advancedRepairKitDefaultThreshold", 0.10, 0.01, 1.0);

    public static final ModConfigSpec.ConfigValue<String> ADVANCED_REPAIR_KIT_MODE = BUILDER
            .comment("The repair mode of a new Advanced Repair Kit: full, maintenance or emergency.")
            .define("advancedRepairKitDefaultMode", "full", o -> o instanceof String name && RepairKitSettings.Mode.byName(name) != null);

    public static final ModConfigSpec.DoubleValue ADVANCED_REPAIR_KIT_MAINTENANCE_INCREASE = BUILDER
            .comment("Maintenance mode repairs to this much above the threshold. 0.25 = 25 percentage points, so 10% becomes 35%.")
            .defineInRange("advancedRepairKitMaintenanceIncrease", 0.25, 0.01, 1.0);

    public static final ModConfigSpec.DoubleValue ADVANCED_REPAIR_KIT_EMERGENCY_TARGET = BUILDER
            .comment("Emergency Repair mode repairs broken equipment to this share of its durability. 0.25 = 25%.")
            .defineInRange("advancedRepairKitEmergencyTarget", 0.25, 0.01, 1.0);

    public static final ModConfigSpec.IntValue ADVANCED_REPAIR_KIT_RESERVE = BUILDER
            .comment("The emergency reserve of a new Advanced Repair Kit: durability kept for broken equipment. 0 = disabled.",
                    "Repairs by hand can always use everything.")
            .defineInRange("advancedRepairKitDefaultReserve", 0, 0, MAX_REPAIR_KIT_CAPACITY);

    public static final ModConfigSpec.DoubleValue ADVANCED_REPAIR_KIT_LOW_WARNING = BUILDER
            .comment("Automatic repairs warn you once when the Advanced Repair Kit drops below this share of its capacity. 0.10 = 10%, 0 = never.")
            .defineInRange("advancedRepairKitLowWarning", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.ConfigValue<String> ADVANCED_REPAIR_KIT_MESSAGES = BUILDER
            .comment("The chat messages of a new Advanced Repair Kit: warnings (low, reserve reached and empty),",
                    "all (also every repaired item) or off. Players change it in the kit's window.")
            .define("advancedRepairKitDefaultMessages", "warnings", o -> o instanceof String name && RepairKitSettings.Messages.byName(name) != null);

    public static final ModConfigSpec.BooleanValue REPAIR_KIT_CHARGING_GUI = BUILDER
            .comment("true = the normal Repair Kit can be charged in its own window. The crafting grid always works.")
            .define("repairKitChargingGui", true);

    public static final ModConfigSpec.BooleanValue ADVANCED_REPAIR_KIT_CHARGING_GUI = BUILDER
            .comment("true = the Advanced Repair Kit can be charged in its own window. The crafting grid always works.")
            .define("advancedRepairKitChargingGui", true);

    public static final ModConfigSpec.BooleanValue ADVANCED_REPAIR_KIT_SHOW_HUD = BUILDER
            .comment("Shows what is left in the Advanced Repair Kit in your Tool Belt, next to the hotbar.",
                    "Players can also switch it off for their own kit, in its window.")
            .define("advancedRepairKitShowHud", true);

    static { BUILDER.pop(); }

    // ---------------- Utility upgrades ----------------
    static { BUILDER.comment("Permanent utility upgrades installed at the Card Station.").push("utilityUpgrades"); }
    public static final ModConfigSpec.BooleanValue REINFORCED_STORAGE_ENABLED = BUILDER.define("reinforcedStorageEnabled", true);
    public static final ModConfigSpec.IntValue REINFORCED_STORAGE_MULTIPLIER = BUILDER.defineInRange("reinforcedStorageMultiplier", 2, 1, 3);
    public static final ModConfigSpec.BooleanValue RESTOCKING_ENABLED = BUILDER.define("restockingEnabled", true);
    public static final ModConfigSpec.IntValue RESTOCKING_CHECK_INTERVAL = BUILDER.defineInRange("restockingCheckInterval", 20, 1, 1200);
    public static final ModConfigSpec.BooleanValue UPGRADE_TEMPLATE_REQUIRED = BUILDER.define("upgradeTemplateRequired", true);
    static { BUILDER.pop(); }

    // ---------------- Quiver ----------------

    static { BUILDER.comment("Quiver: a bundle for arrows that bows and crossbows shoot from.").push("quiver"); }

    public static final ModConfigSpec.IntValue QUIVER_STACKS = BUILDER
            .comment("How many stacks of arrows a quiver holds. 5 = 320 arrows.",
                    "If you lower it, fuller quivers keep their arrows but take no new ones until there is room.")
            .defineInRange("quiverStacks", 5, 1, 64);

    public static final ModConfigSpec.IntValue QUIVER_FIREWORK_STACKS = BUILDER
            .comment("Shared stacks of crossbow-only ammunition (damaging fireworks and specialized bolts). 0 = disabled.",
                    "If you lower it, fuller quivers keep their crossbow ammunition but take no new ones until there is room.")
            .defineInRange("quiverFireworkStacks", 5, 0, 64);

    static { BUILDER.pop(); }

    // ---------------- Rocket Pouch ----------------
    static { BUILDER.comment("Rocket Pouch: flight rockets for Rocket Boost.").push("rocketPouch"); }
    public static final ModConfigSpec.IntValue ROCKET_POUCH_STACKS = BUILDER
            .comment("Shared stacks of flight rockets. Lowering this does not remove existing rockets.")
            .defineInRange("rocketPouchStacks", 6, 1, 64);
    static { BUILDER.pop(); }

    // ---------------- Lunch Box ----------------

    static { BUILDER.comment("Lunch Box and Advanced Lunch Box: carry food and eat straight from the box. Only the advanced one eats by itself.").push("lunchBox"); }

    public static final ModConfigSpec.IntValue LUNCH_BOX_SLOTS = BUILDER
            .comment("Food slots in a Lunch Box. If you lower it, food in the removed slots stays until it is taken out or eaten.")
            .defineInRange("lunchBoxSlots", 3, 1, 9);

    public static final ModConfigSpec.IntValue ADVANCED_LUNCH_BOX_SLOTS = BUILDER
            .comment("Food slots in an Advanced Lunch Box.")
            .defineInRange("advancedLunchBoxSlots", 9, 1, 9);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_AUTO_EAT_ENABLED = BUILDER
            .comment("Automatic eating with the Advanced Lunch Box. false = nobody can use it.")
            .define("lunchBoxAutoEatEnabled", true);

    public static final ModConfigSpec.IntValue LUNCH_BOX_AUTO_EAT_THRESHOLD = BUILDER
            .comment("Automatic eating starts at this many hunger points or less (2 points = 1 shank, 20 = full).",
                    "Players can choose their own number in the box's window. This is what a new box starts with.")
            .defineInRange("lunchBoxAutoEatThreshold", 14, 1, 19);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_AUTO_EAT_REQUIRES_CURIOS = BUILDER
            .comment("Only with the Curios mod: true = automatic eating only works from the Tool Belt.",
                    "false = also from anywhere in the inventory. Without Curios it always works from the inventory.")
            .define("lunchBoxAutoEatRequiresCurios", true);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_AUTO_EAT_PROTECTED = BUILDER
            .comment("true = the box may pick protected food by itself (golden apples, enchanted golden apples, chorus fruit).",
                    "false = protected food is only eaten when a player selects it. The list is the item tag toolleveling:protected_food.")
            .define("lunchBoxAutoEatProtected", false);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_ALLOW_NEGATIVE_EFFECTS = BUILDER
            .comment("false = food with a harmful effect (rotten flesh, pufferfish, spider eyes ...) can't go in the box or be eaten from it.")
            .define("lunchBoxAllowNegativeEffects", true);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_SHOW_HUD = BUILDER
            .comment("Shows the next food and how much of it is left, next to the hotbar.")
            .define("lunchBoxShowHud", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> LUNCH_BOX_BLACKLIST = BUILDER
            .comment("Item IDs of food that can't go in a Lunch Box or be eaten from it, for example \"minecraft:enchanted_golden_apple\".")
            .defineListAllowEmpty("lunchBoxBlacklist", List.of(), () -> "minecraft:enchanted_golden_apple",
                    o -> o instanceof String text && text.contains(":"));

    static { BUILDER.pop(); }

    // ---------------- Tool Belt ----------------

    static { BUILDER.comment("Tool Belt: carries tools and swaps them with the tool you are holding.").push("toolBelt"); }

    public static final ModConfigSpec.IntValue TOOL_BELT_SLOTS = BUILDER
            .comment("Tool slots in a Tool Belt. If you lower it, tools in the removed slots stay until they are taken out.")
            .defineInRange("toolBeltToolSlots", 9, 1, 9); // was toolBeltSlots: worlds from then have the old maximum of 8 saved under it

    public static final ModConfigSpec.BooleanValue TOOL_BELT_SHOW_LEVEL = BUILDER
            .comment("Show each tool's level in the radial menu.")
            .define("toolBeltShowLevel", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_SHOW_DURABILITY = BUILDER
            .comment("Show each tool's durability in the radial menu.")
            .define("toolBeltShowDurability", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_ALLOW_BROKEN = BUILDER
            .comment("true = broken tools can still be selected. They are red in the radial menu either way.")
            .define("toolBeltAllowBroken", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_REPAIR_STORED = BUILDER
            .comment("true = a Repair Kit also repairs tools inside the Tool Belt, after held items, worn armor and Curios items:",
                    "first broken tools, then tools at or below repairKitThreshold. Uses stored durability as normal.")
            .define("toolBeltRepairStored", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_CURIOS_SUPPORT = BUILDER
            .comment("Only with the Curios mod: true = the Tool Belt works from its own Curios slot only.",
                    "false = it works from anywhere in the inventory, like without Curios.")
            .define("toolBeltCuriosSupport", true);

    static { BUILDER.pop(); }

    // ---------------- Utility Toolkit ----------------

    static { BUILDER.comment("Utility Toolkit: opens vanilla workstations and a Trash Can without placing them.").push("utilityToolkit"); }

    public static final ModConfigSpec.BooleanValue UTILITY_TOOLKIT_ENABLED = BUILDER
            .comment("false = the Utility Toolkit does nothing. Its installed workstations stay stored.")
            .define("utilityToolkitEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_STONECUTTER_ENABLED = BUILDER
            .comment("false = the Stonecutter can't be installed or opened. Installed ones stay stored, also for the switches below.")
            .define("toolkitStonecutterEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_LOOM_ENABLED = BUILDER
            .comment("false = the Loom can't be installed or opened.")
            .define("toolkitLoomEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_CARTOGRAPHY_ENABLED = BUILDER
            .comment("false = the Cartography Table can't be installed or opened.")
            .define("toolkitCartographyEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_SMITHING_ENABLED = BUILDER
            .comment("false = the Smithing Table can't be installed or opened.")
            .define("toolkitSmithingEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_GRINDSTONE_ENABLED = BUILDER
            .comment("false = the Grindstone can't be installed or opened.")
            .define("toolkitGrindstoneEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_ANVIL_ENABLED = BUILDER
            .comment("false = the Anvil can't be installed or opened.")
            .define("toolkitAnvilEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_ENDER_CHEST_ENABLED = BUILDER
            .comment("false = the Ender Chest can't be installed or opened.")
            .define("toolkitEnderChestEnabled", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_ANVIL_DEGRADATION = BUILDER
            .comment("true = the Anvil wears down like a real one (12% chance per use, breaks after 3 times). false = it lasts forever.")
            .define("toolkitAnvilDegradation", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_TRASH_CAN_ENABLED = BUILDER
            .comment("false = the Trash Can can't be installed or opened.")
            .define("toolkitTrashCanEnabled", true);

    public static final ModConfigSpec.IntValue TOOLKIT_TRASH_CAN_SLOTS = BUILDER
            .comment("How many slots the Trash Can has, 9 in a row.")
            .defineInRange("toolkitTrashCanSlots", 27, 1, 54);

    public static final ModConfigSpec.BooleanValue TOOLKIT_TRASH_CAN_DELETE_ON_CLOSE = BUILDER
            .comment("true = items left in the Trash Can are deleted for good when it closes.",
                    "false = they go back to the player's inventory, so nothing is ever deleted.")
            .define("toolkitTrashCanDeleteOnClose", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_TRASH_CAN_ALLOW_ENCHANTED = BUILDER
            .comment("false = enchanted items can't be put in the Trash Can.")
            .define("toolkitTrashCanAllowEnchantedItems", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_TRASH_CAN_ALLOW_RENAMED = BUILDER
            .comment("false = renamed items can't be put in the Trash Can.")
            .define("toolkitTrashCanAllowRenamedItems", true);

    public static final ModConfigSpec.BooleanValue TOOLKIT_TRASH_CAN_ALLOW_FILLED = BUILDER
            .comment("false = items with other items inside (shulker boxes, bundles, Tool Belts ...) can't be put in the Trash Can.")
            .define("toolkitTrashCanAllowFilledContainers", true);

    static { BUILDER.pop(); }

    // ---------------- Potion Vial and Elixir ----------------

    static { BUILDER.comment("Potion Vial and Elixir: hold several drinks of one potion. Charge them with potions in a crafting grid.").push("potionVial"); }

    public static final ModConfigSpec.IntValue POTION_VIAL_CHARGES = BUILDER
            .comment("Most charges (drinks) a Potion Vial holds. Each potion adds 1.")
            .defineInRange("potionVialCharges", 8, 1, 1000);

    public static final ModConfigSpec.IntValue ELIXIR_CHARGES = BUILDER
            .comment("Most charges (drinks) an Elixir holds. Each potion adds 1.")
            .defineInRange("elixirCharges", 16, 1, 1000);

    public static final ModConfigSpec.DoubleValue ELIXIR_DURATION_BONUS = BUILDER
            .comment("How much longer timed effects last when drunk from an Elixir. 0.50 = +50%, 0 = the same as the potion.",
                    "Instant effects, like Healing, don't change. An Elixir filled before you change this shows the old time until its next drink or charge.")
            .defineInRange("elixirDurationBonus", 0.50, 0.0, 10.0);

    static { BUILDER.pop(); }

    // ---------------- Card Station ----------------

    static { BUILDER.comment("The Card Station: a block that takes upgrade cards off gear and gives them back.").push("cardStation"); }

    public static final ModConfigSpec.IntValue CARD_REMOVAL_FRAGMENT_COST = BUILDER
            .comment("Mastery Fragments spent per card removed.")
            .defineInRange("cardRemovalFragmentCost", 2, 1, 64);

    static { BUILDER.pop(); BUILDER.push("salvaging"); }

    public static final ModConfigSpec.BooleanValue SALVAGE_ENABLED = BUILDER.define("enableSalvaging", true);
    public static final ModConfigSpec.BooleanValue SALVAGE_PLAYER_GEAR = BUILDER
            .comment("If false, only gear marked as leveled loot when generated is eligible.")
            .define("allowPlayerLeveledGear", true);
    public static final ModConfigSpec.IntValue SALVAGE_MIN = BUILDER.defineInRange("minimumSalvageLevel", 5, 1, 1000);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SALVAGE_LEVELS = BUILDER
            .comment("Minimum levels paired by index with salvageFragments. The highest matching level wins.")
            .defineList("salvageLevels", List.of(5, 10, 15, 20, 30, 40, 50), () -> 5, o -> o instanceof Integer i && i > 0 && i <= 1000);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> SALVAGE_FRAGMENTS = BUILDER
            .defineList("salvageFragments", List.of(2, 3, 4, 6, 10, 16, 24), () -> 2, o -> o instanceof Integer i && i > 0 && i <= 64);
    public static final ModConfigSpec.IntValue SALVAGE_PER_CARD = BUILDER
            .comment("Extra Mastery Fragments per installed card destroyed during salvage. Zero disables the bonus.")
            .defineInRange("salvageFragmentsPerCard", 2, 0, 64);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SALVAGE_BLACKLIST = BUILDER
            .comment("Excluded item IDs, especially modded gear with custom inventories.")
            .defineListAllowEmpty("salvageBlacklist", List.of(), () -> "example:backpack", o -> o instanceof String s && !s.isBlank());

    static { BUILDER.pop(); }

    // ---------------- Enchanting table ----------------

    static { BUILDER.comment("Changes to Minecraft's enchanting table.").push("enchantingTable"); }

    public static final ModConfigSpec.BooleanValue ENCHANTING_TABLE_KEEPS_LAPIS = BUILDER
            .comment("true = lapis stays in the enchanting table when you close it. false = you get it back, as in normal Minecraft.",
                    "Lapis still in a table when you turn this off goes to the next player who opens and closes that table.")
            .define("enchantingTableKeepsLapis", true);

    static { BUILDER.pop(); }

    // ---------------- Mastery Tome ----------------

    static { BUILDER.comment("Mastery Tome: charge a Blank Mastery Tome at the Card Station, then use it in a smithing table to give an item levels.").push("masteryTome"); }

    public static final ModConfigSpec.BooleanValue MASTERY_TOME_ENABLED = BUILDER
            .comment("false = blank tomes can't be enchanted, and finished tomes do nothing.")
            .define("masteryTomeEnabled", true);

    public static final ModConfigSpec.IntValue MASTERY_TOME_LEVELS = BUILDER
            .comment("Levels one tome gives. It never takes an item past its own level cap.")
            .defineInRange("masteryTomeLevels", 5, 1, 1000);

    public static final ModConfigSpec.IntValue TOME_SECOND_FROM = BUILDER.defineInRange("masteryTomeSecondFrom", 20, 1, 1000);
    public static final ModConfigSpec.IntValue TOME_SECOND = BUILDER.defineInRange("masteryTomeSecondLevels", 4, 1, 1000);
    public static final ModConfigSpec.IntValue TOME_THIRD_FROM = BUILDER.defineInRange("masteryTomeThirdFrom", 30, 1, 1000);
    public static final ModConfigSpec.IntValue TOME_THIRD = BUILDER.defineInRange("masteryTomeThirdLevels", 3, 1, 1000);
    public static final ModConfigSpec.IntValue MASTERY_TOME_HIGH_FROM = BUILDER.defineInRange("masteryTomeHighFrom", 40, 1, 1000);
    public static final ModConfigSpec.IntValue MASTERY_TOME_HIGH_LEVELS = BUILDER.defineInRange("masteryTomeHighLevels", 2, 1, 1000);

    public static final ModConfigSpec.IntValue MASTERY_TOME_XP_LEVELS = BUILDER
            .comment("Experience levels it takes to enchant a blank tome. All of them are used up.")
            .defineInRange("masteryTomeXpLevels", 30, 1, 1000);

    public static final ModConfigSpec.IntValue TOME_FRAGMENT_COST = BUILDER.defineInRange("masteryTomeFragmentCost", 10, 1, 64);
    public static final ModConfigSpec.BooleanValue TOME_REQUIRE_TABLE = BUILDER.define("requireEnchantingTable", true);
    public static final ModConfigSpec.IntValue TOME_TABLE_RANGE = BUILDER
            .comment("Distance from Card Station to enchanting table, in blocks. Only loaded blocks count.")
            .defineInRange("enchantingTableRange", 8, 1, 16);

    static { BUILDER.pop(); }

    // ---------------- Ancient Tome ----------------

    static { BUILDER.comment("Ancient Tomes: found by brushing suspicious sand and gravel. Each holds one enchantment at one level above its normal maximum, for use in an anvil.").push("ancientTome"); }

    public static final ModConfigSpec.BooleanValue ANCIENT_TOME_ENABLED = BUILDER
            .comment("false = no more tomes are found, and tomes do nothing in an anvil. Items keep the levels they already got.")
            .define("ancientTomeEnabled", true);

    public static final ModConfigSpec.DoubleValue ANCIENT_TOME_CHANCE = BUILDER
            .comment("Chance that a suspicious block also holds a tome, with a brush of any level. 0.03 = 3%.")
            .defineInRange("ancientTomeChance", 0.03, 0.0, 1.0);

    public static final ModConfigSpec.IntValue ANCIENT_TOME_XP_COST = BUILDER
            .comment("Experience levels it costs to use a tome in an anvil.")
            .defineInRange("ancientTomeXpCost", 10, 1, 39);

    static { BUILDER.pop(); }

    // ---------------- Wandering trader ----------------

    static { BUILDER.comment("The Mastery Tome sold by wandering traders, on top of their normal trades.",
            "A trader gets the trade when a player first opens its trades. Changes don't affect traders that already have it.").push("wanderingTrader"); }

    public static final ModConfigSpec.IntValue TRADER_TOME_STOCK = BUILDER
            .comment("How many Mastery Tomes each wandering trader sells. 0 = none.")
            .defineInRange("traderTomeStock", 1, 0, 64);

    public static final ModConfigSpec.IntValue TRADER_TOME_BOTTLES = BUILDER
            .comment("Price of a tome in bottles o' enchanting.")
            .defineInRange("traderTomeBottles", 5, 1, 64);

    public static final ModConfigSpec.IntValue TRADER_TOME_ECHO_SHARDS = BUILDER
            .comment("Echo shards a tome costs on top of that. 0 = none.")
            .defineInRange("traderTomeEchoShards", 1, 0, 64);

    static { BUILDER.pop(); }

    // ---------------- Upgrade Smithing Template ----------------

    static { BUILDER.comment("Where players find their first Upgrade Smithing Template. After that they copy it with copper.",
            "Changes only affect chests that nobody has opened yet.").push("upgradeTemplate"); }

    public static final ModConfigSpec.DoubleValue TEMPLATE_WEAPONSMITH_CHANCE = BUILDER
            .comment("Chance of a template in the chest of a village weaponsmith. 1.0 = always.")
            .defineInRange("templateWeaponsmithChance", 1.0, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue TEMPLATE_OTHER_SMITH_CHANCE = BUILDER
            .comment("Chance of a template in the chest of a village toolsmith or armorer. 0.5 = 50%.")
            .defineInRange("templateOtherSmithChance", 0.5, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Gearsmith ----------------

    static { BUILDER.comment("The Gearsmith: the villager that works at a Card Station. Prices are in emeralds unless it says otherwise, 0 = no such trade.",
            "A villager gets its trades when it reaches a level. Changes don't affect trades it already has.").push("gearsmith"); }

    public static final ModConfigSpec.IntValue GEARSMITH_STARTER_COPPER_MIN = BUILDER
            .comment("Lowest price, in copper ingots, of the item a Novice sells: a Crude Repair Kit, Tool Belt, Utility Toolkit, Quiver or Lunch Bag.",
                    "The price is picked at random for each Gearsmith.")
            .defineInRange("gearsmithStarterCopperMin", 16, 1, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_STARTER_COPPER_MAX = BUILDER
            .comment("Highest price of that item, in copper ingots.")
            .defineInRange("gearsmithStarterCopperMax", 30, 1, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_TEMPLATE_COPPER = BUILDER
            .comment("Copper ingots for one Upgrade Smithing Template (Apprentice).")
            .defineInRange("gearsmithTemplateCopper", 16, 0, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_CARD_PRICE = BUILDER
            .comment("Price of the common cards it sells, on top of the material (Journeyman: Torch or Step Assist for 10 slime balls, Expert: Magnet or 3x3 Mining for 1 diamond).")
            .defineInRange("gearsmithCardPrice", 20, 0, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_GEAR_PRICE = BUILDER
            .comment("Price of the leveled diamond tool, weapon or armor piece (Master).")
            .defineInRange("gearsmithGearPrice", 24, 0, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_GEAR_MIN_LEVEL = BUILDER
            .comment("Lowest level of that gear.")
            .defineInRange("gearsmithGearMinLevel", 15, 0, 1000);

    public static final ModConfigSpec.IntValue GEARSMITH_GEAR_MAX_LEVEL = BUILDER
            .comment("Highest level of that gear. It can't go above the item's own top level (ironMaxLevel for iron gear).")
            .defineInRange("gearsmithGearMaxLevel", 20, 0, 1000);

    public static final ModConfigSpec.IntValue GEARSMITH_MAP_PRICE = BUILDER
            .comment("Price of the map to a Bastion Remnant or an Ancient City, on top of a compass (Master).")
            .defineInRange("gearsmithMapPrice", 25, 0, 64);

    public static final ModConfigSpec.IntValue GEARSMITH_DUMMY_PRICE = BUILDER
            .comment("Price of a Training Dummy. Every Novice sells it.")
            .defineInRange("gearsmithDummyPrice", 4, 0, 64);

    static { BUILDER.pop(); }

    // ---------------- Training Dummy ----------------

    static { BUILDER.comment("The Training Dummy: a target that shows how much damage you do. Its own settings are in its window (right-click it).").push("trainingDummy"); }

    public static final ModConfigSpec.DoubleValue TRAINING_DUMMY_DOWN_SECONDS = BUILDER
            .comment("How long a defeated dummy (Simulated Health) lies on the ground, in seconds.")
            .defineInRange("trainingDummyDownSeconds", 3.0, 0.5, 60.0);

    public static final ModConfigSpec.IntValue TRAINING_DUMMY_HISTORY_LIMIT = BUILDER
            .comment("Most recent attacks kept across sessions per player and training dummy.")
            .defineInRange("trainingDummyHistoryLimit", 20, 1, 100);

    public static final ModConfigSpec.DoubleValue TRAINING_DUMMY_SESSION_SECONDS = BUILDER
            .comment("Your statistics start over with the first hit after this many seconds without one.")
            .defineInRange("trainingDummySessionSeconds", 5.0, 1.0, 600.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> TRAINING_DUMMY_MOB_BLACKLIST = BUILDER
            .comment("Mobs you can't choose for a dummy. A mob ID leaves out one mob, a mod ID every mob of that mod.",
                    "Example: [\"minecraft:giant\", \"somemod\"]. A dummy that already is such a mob becomes a normal dummy with the same armor and health.",
                    "The Giant is not used by Minecraft itself, and a Creaking can't be hurt. With \"minecraft:player\" nobody can choose a player.")
            .defineListAllowEmpty("trainingDummyMobBlacklist", List.of("minecraft:giant", "minecraft:creaking"), () -> "minecraft:giant",
                    o -> o instanceof String text && !text.isBlank());

    public static final ModConfigSpec.BooleanValue TRAINING_DUMMY_AUTHOR_LINES = BUILDER
            .comment("A dummy that looks like dhtdesign, who made this mod, says something when you hit it.",
                    "Lines for other players come from data packs, see the README.")
            .define("trainingDummyAuthorLines", true);

    static { BUILDER.pop(); }

    // ---------------- Advancements ----------------

    static { BUILDER.comment("The mod's own advancements (the Seasoned Gear tab).").push("advancements"); }

    public static final ModConfigSpec.BooleanValue ADVANCEMENTS_IN_CHAT = BUILDER
            .comment("Tell everyone in chat when a player completes one of them.",
                    "Minecraft's game rule for advancement messages turns them off too.")
            .define("advancementsInChat", true);

    static { BUILDER.pop(); }

    // ---------------- Leveled loot ----------------

    static { BUILDER.comment("Gear found in chests or caught while fishing already has a random level, with the perks of that level.",
            "Changes only affect new loot: chests that nobody has opened yet, and new catches.").push("leveledLoot"); }

    public static final ModConfigSpec.BooleanValue LEVELED_LOOT_ENABLED = BUILDER
            .comment("false = gear from chests and fishing starts at level 0, like crafted gear.")
            .define("leveledLootEnabled", true);

    public static final ModConfigSpec.IntValue LEVELED_LOOT_MIN_LEVEL = BUILDER
            .comment("Lowest level the gear can have. Stone and leather have their own setting: leveledLootStoneMaxLevel.")
            .defineInRange("leveledLootMinLevel", 5, 0, 1000);

    public static final ModConfigSpec.IntValue LEVELED_LOOT_MAX_LEVEL = BUILDER
            .comment("Highest level the gear can have. An item never goes above its own top level: copper gets 5 to 10.",
                    "If this is lower than leveledLootMinLevel, all gear gets this level.")
            .defineInRange("leveledLootMaxLevel", 20, 0, 1000);

    public static final ModConfigSpec.IntValue LEVELED_LOOT_STONE_MAX_LEVEL = BUILDER
            .comment("Highest level of stone tools and leather armor. They get a random level from 0 to this one. 0 = always level 0.")
            .defineInRange("leveledLootStoneMaxLevel", 3, 0, 1000);

    public static final ModConfigSpec.DoubleValue LOOT_CARD_CHANCE = BUILDER
            .comment("Chance that a piece of gear in a chest has an upgrade card on it, if there is one that fits. 0.05 = 5%. 0 = never.",
                    "3x3 Mining, Torch, Magnet and Step Assist can be in any chest, the rare cards only where you can find the card itself. Not for fishing.")
            .defineInRange("lootCardChance", 0.05, 0.0, 1.0);

    static { BUILDER.pop(); }

    // ---------------- Special perks on/off ----------------

    static { BUILDER.comment("Turn the special perks on or off, e.g. if they are too strong for your modpack.",
            "Tools keep what they have unlocked: turning a perk back on gives it back.").push("specialPerks"); }

    public static final ModConfigSpec.BooleanValue VEIN_MINER_ENABLED = BUILDER
            .comment("Pickaxe Vein Miner (level 5+). false = holding the Vein Miner key does nothing for pickaxes.")
            .define("veinMinerEnabled", true);

    public static final ModConfigSpec.BooleanValue STONE_SAVER_ENABLED = BUILDER
            .comment("Pickaxe Stone Saver (level 5+). false = every stone block costs durability as normal.")
            .define("stoneSaverEnabled", true);

    public static final ModConfigSpec.BooleanValue PROSPECTOR_ENABLED = BUILDER
            .comment("Pickaxe Prospector (level 15+). false = the Prospecting key does nothing.")
            .define("prospectorEnabled", true);

    public static final ModConfigSpec.BooleanValue MINERAL_RECOVERY_ENABLED = BUILDER
            .comment("Pickaxe Mineral Recovery (level 30+). false = stone never drops minerals.")
            .define("mineralRecoveryEnabled", true);

    public static final ModConfigSpec.BooleanValue DEEP_MINER_ENABLED = BUILDER
            .comment("Pickaxe Deep Miner (level 40+). false = mining underwater and in the air is as slow as normal.")
            .define("deepMinerEnabled", true);

    public static final ModConfigSpec.BooleanValue MOTHERLODE_ENABLED = BUILDER
            .comment("Pickaxe Motherlode (level 50). false = deepslate never drops treasure.")
            .define("motherlodeEnabled", true);

    public static final ModConfigSpec.BooleanValue LUMBERJACK_ENABLED = BUILDER
            .comment("Axe Lumberjack (level 30+). false = axes only chop one log at a time.")
            .define("lumberjackEnabled", true);

    public static final ModConfigSpec.BooleanValue BARK_STRIPPER_ENABLED = BUILDER
            .comment("Axe Bark Stripper (level 10+). false = axes only strip one log at a time.")
            .define("barkStripperEnabled", true);

    public static final ModConfigSpec.BooleanValue TIMBER_SAVER_ENABLED = BUILDER
            .comment("Axe Timber Saver (level 5+). false = every log costs durability as normal.")
            .define("timberSaverEnabled", true);

    public static final ModConfigSpec.BooleanValue SEED_COLLECTOR_ENABLED = BUILDER
            .comment("Axe Seed Collector (level 20+). false = leaves never drop a second sapling.")
            .define("seedCollectorEnabled", true);

    public static final ModConfigSpec.BooleanValue REFORESTATION_ENABLED = BUILDER
            .comment("Axe Reforestation (level 40+). false = felled trees are never replanted.")
            .define("reforestationEnabled", true);

    public static final ModConfigSpec.BooleanValue TIMBER_MASTER_ENABLED = BUILDER
            .comment("Axe Timber Master (level 50). false = never an additional log.")
            .define("timberMasterEnabled", true);

    public static final ModConfigSpec.BooleanValue COLUMN_CLEARER_ENABLED = BUILDER
            .comment("Shovel Column Clearer (level 30+). false = sand and gravel columns fall as normal.")
            .define("columnClearerEnabled", true);

    public static final ModConfigSpec.BooleanValue SHOVEL_VEIN_MINER_ENABLED = BUILDER
            .comment("Shovel Vein Miner (level 50). false = holding the Vein Miner key does nothing for shovels.")
            .define("shovelVeinMinerEnabled", true);

    public static final ModConfigSpec.BooleanValue HOE_HARVEST_ENABLED = BUILDER
            .comment("Hoe right-click harvest. false = hoes only harvest crops by breaking them.")
            .define("hoeHarvestEnabled", true);

    public static final ModConfigSpec.BooleanValue GREEN_THUMB_ENABLED = BUILDER
            .comment("Hoe Green Thumb (level 25+). false = harvesting never makes other crops grow.")
            .define("greenThumbEnabled", true);

    public static final ModConfigSpec.BooleanValue SEED_SAVER_ENABLED = BUILDER
            .comment("Hoe Seed Saver (level 10+). false = replanting always uses a seed.")
            .define("seedSaverEnabled", true);

    public static final ModConfigSpec.BooleanValue MASS_PLANTING_ENABLED = BUILDER
            .comment("Hoe Mass Planting (level 6+). false = seeds are only planted one at a time, and harvested crops are not replanted.")
            .define("massPlantingEnabled", true);

    public static final ModConfigSpec.BooleanValue SOIL_KEEPER_ENABLED = BUILDER
            .comment("Hoe Soil Keeper (level 30+). false = holding a hoe never stops trampling.")
            .define("soilKeeperEnabled", true);

    public static final ModConfigSpec.BooleanValue CULTIVATOR_ENABLED = BUILDER
            .comment("Hoe Cultivator (level 40+). false = bone meal only works on one crop at a time.")
            .define("cultivatorEnabled", true);

    public static final ModConfigSpec.BooleanValue BOUNTIFUL_HARVEST_ENABLED = BUILDER
            .comment("Hoe Bountiful Harvest (level 50). false = never an additional crop.")
            .define("bountifulHarvestEnabled", true);

    public static final ModConfigSpec.BooleanValue MASS_SHEARING_ENABLED = BUILDER
            .comment("Shears Mass Shearing (level 10+). false = shears only shear one sheep at a time.")
            .define("massShearingEnabled", true);

    public static final ModConfigSpec.BooleanValue HEDGE_TRIMMER_ENABLED = BUILDER
            .comment("Shears Hedge Trimmer (level 10+). false = shears only cut one block at a time.")
            .define("hedgeTrimmerEnabled", true);

    public static final ModConfigSpec.BooleanValue GENTLE_HARVEST_ENABLED = BUILDER
            .comment("Shears Gentle Harvest (level 30+). false = taking honeycomb always needs a campfire to keep the bees calm.")
            .define("gentleHarvestEnabled", true);

    public static final ModConfigSpec.BooleanValue MASTER_SHEARER_ENABLED = BUILDER
            .comment("Shears Master Shearer (level 50). false = sheep never give extra wool.")
            .define("masterShearerEnabled", true);

    public static final ModConfigSpec.BooleanValue WIDE_SWEEP_ENABLED = BUILDER
            .comment("Sword Wide Sweep (level 10+). false = sweep attacks keep their normal size.")
            .define("wideSweepEnabled", true);

    public static final ModConfigSpec.BooleanValue EXECUTIONER_ENABLED = BUILDER
            .comment("Sword Executioner (level 20+). false = no extra damage against weakened enemies.")
            .define("executionerEnabled", true);

    public static final ModConfigSpec.BooleanValue BATTLE_FRENZY_ENABLED = BUILDER
            .comment("Sword Battle Frenzy (level 30+). false = kills never make you attack faster.")
            .define("battleFrenzyEnabled", true);

    public static final ModConfigSpec.BooleanValue FINISHING_BLOW_ENABLED = BUILDER
            .comment("Sword Finishing Blow (level 40+). false = kills don't recharge the sword.")
            .define("finishingBlowEnabled", true);

    public static final ModConfigSpec.BooleanValue EXTENDED_REACH_ENABLED = BUILDER
            .comment("Spear Extended Reach (level 15+). false = spears keep their normal reach.")
            .define("extendedReachEnabled", true);

    public static final ModConfigSpec.BooleanValue IMPALE_ENABLED = BUILDER
            .comment("Spear Impale (level 25+). false = stabs only hit enemies within the spear's reach.")
            .define("impaleEnabled", true);

    public static final ModConfigSpec.BooleanValue ARMOR_PIERCER_ENABLED = BUILDER
            .comment("Spear Armor Piercer (level 35+). false = armor protects against spears as normal.")
            .define("armorPiercerEnabled", true);

    public static final ModConfigSpec.BooleanValue RELENTLESS_CHARGE_ENABLED = BUILDER
            .comment("Spear Relentless Charge (level 50). false = kills don't restart a charge.")
            .define("relentlessChargeEnabled", true);

    public static final ModConfigSpec.BooleanValue TIDAL_THRUST_ENABLED = BUILDER
            .comment("Trident Tidal Thrust (level 5+). false = you swim at the normal speed.")
            .define("tidalThrustEnabled", true);

    public static final ModConfigSpec.BooleanValue STORM_CHANNEL_ENABLED = BUILDER
            .comment("Trident Storm Channel (level 15+). false = rain makes no difference to the damage.")
            .define("stormChannelEnabled", true);

    public static final ModConfigSpec.BooleanValue SWIFT_RETURN_ENABLED = BUILDER
            .comment("Trident Swift Return (level 25+). false = Loyalty brings it back at the normal speed.")
            .define("swiftReturnEnabled", true);

    public static final ModConfigSpec.BooleanValue AQUA_AFFINITY_ENABLED = BUILDER
            .comment("Trident Aqua Affinity (level 35+). false = no bonus underwater.")
            .define("aquaAffinityEnabled", true);

    public static final ModConfigSpec.BooleanValue RIPTIDE_MASTERY_ENABLED = BUILDER
            .comment("Trident Riptide Mastery (level 50). false = normal Riptide launches and durability cost.")
            .define("riptideMasteryEnabled", true);

    public static final ModConfigSpec.BooleanValue STEADY_AIM_ENABLED = BUILDER
            .comment("Bow Steady Aim (level 5+). false = arrows spread as normal.")
            .define("steadyAimEnabled", true);

    public static final ModConfigSpec.BooleanValue MOBILE_ARCHER_ENABLED = BUILDER
            .comment("Bow Mobile Archer (level 15+). false = drawing slows you as normal.")
            .define("mobileArcherEnabled", true);

    public static final ModConfigSpec.BooleanValue LONGSHOT_ENABLED = BUILDER
            .comment("Bow Longshot (level 25+). false = distance makes no difference to the damage.")
            .define("longshotEnabled", true);

    public static final ModConfigSpec.BooleanValue HUNTERS_MARK_ENABLED = BUILDER
            .comment("Bow Hunter's Mark (level 35+). false = hits don't outline mobs.")
            .define("huntersMarkEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_NOCK_ENABLED = BUILDER
            .comment("Bow Quick Nock (level 45+). false = kills don't make the next draw shorter.")
            .define("quickNockEnabled", true);

    public static final ModConfigSpec.BooleanValue RICOCHET_ENABLED = BUILDER
            .comment("Bow Ricochet (level 50). false = arrows never bounce.")
            .define("ricochetEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_CAST_ENABLED = BUILDER
            .comment("Fishing rod Quick Cast (level 5+). false = the bobber flies at the normal speed.")
            .define("quickCastEnabled", true);

    public static final ModConfigSpec.BooleanValue BOUNTIFUL_CATCH_ENABLED = BUILDER
            .comment("Fishing rod Bountiful Catch (level 10+). false = never a second fish.")
            .define("bountifulCatchEnabled", true);

    public static final ModConfigSpec.BooleanValue LURE_MASTER_ENABLED = BUILDER
            .comment("Fishing rod Lure Master (level 20+). false = the treasure chance depends on luck only.")
            .define("lureMasterEnabled", true);

    public static final ModConfigSpec.BooleanValue DEEP_ANGLER_ENABLED = BUILDER
            .comment("Fishing rod Deep Angler (level 30+). false = the bobber floats and catches fly at the normal speed.")
            .define("deepAnglerEnabled", true);

    public static final ModConfigSpec.BooleanValue TREASURE_SENSE_ENABLED = BUILDER
            .comment("Fishing rod Treasure Sense (level 40+). false = no extra loot sources, and Shipwreck Treasure keeps its base chance.")
            .define("treasureSenseEnabled", true);

    public static final ModConfigSpec.BooleanValue CAREFUL_EXCAVATION_ENABLED = BUILDER
            .comment("Brush Careful Excavation (level 10+). false = every block costs durability as normal.")
            .define("carefulExcavationEnabled", true);

    public static final ModConfigSpec.BooleanValue ARCHAEOLOGISTS_EYE_ENABLED = BUILDER
            .comment("Brush Archaeologist's Eye (level 20+). false = suspicious blocks never get an outline.")
            .define("archaeologistsEyeEnabled", true);

    public static final ModConfigSpec.BooleanValue HIDDEN_RELICS_ENABLED = BUILDER
            .comment("Brush Hidden Relics (level 30+). false = never an additional item.")
            .define("hiddenRelicsEnabled", true);

    public static final ModConfigSpec.BooleanValue ARTIFACT_HUNTER_ENABLED = BUILDER
            .comment("Brush Artifact Hunter (level 40+). false = rare artifacts keep their normal chance.")
            .define("artifactHunterEnabled", true);

    public static final ModConfigSpec.BooleanValue ANCIENT_DISCOVERY_ENABLED = BUILDER
            .comment("Brush Ancient Discovery (level 50). false = no exclusive treasures.")
            .define("ancientDiscoveryEnabled", true);

    public static final ModConfigSpec.BooleanValue LIFESTEAL_ENABLED = BUILDER
            .comment("Netherite sword Lifesteal. false = no healing on hit.")
            .define("lifestealEnabled", true);

    public static final ModConfigSpec.BooleanValue MAGMA_WALKER_ENABLED = BUILDER
            .comment("Magma Walker card makes temporary crust only on lava when Frost Walker is enchanted on the boots.")
            .define("magmaWalkerEnabled", true);

    public static final ModConfigSpec.BooleanValue STEP_ASSIST_ENABLED = BUILDER
            .comment("Step Assist card on boots (smithing table). false = normal step height.")
            .define("stepAssistEnabled", true);

    public static final ModConfigSpec.BooleanValue NIGHT_VISION_ENABLED = BUILDER
            .comment("Helmet Night Vision (level 30+). false = helmets never give night vision.")
            .define("nightVisionEnabled", true);

    public static final ModConfigSpec.BooleanValue HELMET_IMMUNITY_ENABLED = BUILDER
            .comment("Helmet immunity to Blindness and Darkness (level 50). false = those effects work as normal.")
            .define("helmetImmunityEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_LEARNER_ENABLED = BUILDER
            .comment("Helmet Quick Learner (level 5+). false = orbs give the normal experience.")
            .define("quickLearnerEnabled", true);

    public static final ModConfigSpec.BooleanValue DANGER_SENSE_ENABLED = BUILDER
            .comment("Helmet Danger Sense (level 40+). false = sneaking shows no mobs.")
            .define("dangerSenseEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_CLIMB_ENABLED = BUILDER
            .comment("Leggings Quick Climb (level 5+). false = normal climbing speed.")
            .define("quickClimbEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_RECOVERY_ENABLED = BUILDER
            .comment("Leggings Quick Recovery (level 40+). false = Slowness and Weakness last as long as normal.")
            .define("quickRecoveryEnabled", true);

    public static final ModConfigSpec.BooleanValue QUICK_GUARD_ENABLED = BUILDER
            .comment("Shield Quick Guard (level 10+). false = shields have the normal delay.")
            .define("quickGuardEnabled", true);

    public static final ModConfigSpec.BooleanValue UNSHAKEN_ENABLED = BUILDER
            .comment("Shield Unshaken (level 20+). false = axes disable shields for the normal time.")
            .define("unshakenEnabled", true);

    public static final ModConfigSpec.BooleanValue SHIELD_BASH_ENABLED = BUILDER
            .comment("Shield Bash (level 40+). false = attacking while you block does nothing.")
            .define("shieldBashEnabled", true);

    public static final ModConfigSpec.BooleanValue DEFLECTION_ENABLED = BUILDER
            .comment("Shield Deflection (level 50). false = blocked shots don't fly back.")
            .define("deflectionEnabled", true);

    public static final ModConfigSpec.BooleanValue SHIELD_THORNS_ENABLED = BUILDER
            .comment("Shield Thorns. false = blocking never hurts the attacker.")
            .define("shieldThornsEnabled", true);

    public static final ModConfigSpec.BooleanValue AREA_MINING_ENABLED = BUILDER
            .comment("Pickaxe, shovel, hoe and shears 3x3 Mining upgrade (smithing table). false = upgraded tools only mine one block at a time.")
            .define("areaMiningEnabled", true);

    public static final ModConfigSpec.BooleanValue AREA_MINING_5X5_ENABLED = BUILDER
            .comment("5x5 Mining upgrade (smithing table, diamond and netherite tools). false = tools with the 5x5 card can only mine 3x3 or one block.")
            .define("areaMining5x5Enabled", true);

    public static final ModConfigSpec.IntValue AREA_MINING_5X5_SIZE = BUILDER
            .comment("How many blocks wide and high the 5x5 pattern is. Only odd numbers have a middle block: 4 works like 3, 6 like 5.")
            .defineInRange("areaMining5x5Size", 5, 3, 9);

    public static final ModConfigSpec.IntValue AREA_MINING_5X5_VERTICAL_OFFSET = BUILDER
            .comment("How many blocks the 5x5 pattern moves up when you mine a wall. 1 = 3 blocks above and 1 below the block you hit, 0 = centered.",
                    "Floors and ceilings are always centered. The block you hit always stays inside the pattern.")
            .defineInRange("areaMining5x5VerticalOffset", 1, 0, 4);

    public static final ModConfigSpec.IntValue AREA_MINING_5X5_EXTRA_DURABILITY = BUILDER
            .comment("Durability each extra block of 5x5 Mining costs (the block you hit costs the normal 1).",
                    "Always charged in full: Unbreaking doesn't reduce it.")
            .defineInRange("areaMining5x5ExtraDurability", 1, 0, 100);

    public static final ModConfigSpec.BooleanValue AREA_MINING_5X5_OUTLINE_ENABLED = BUILDER
            .comment("While 5x5 Mining is chosen, the blocks that will be mined get an outline. false = no outline.")
            .define("areaMining5x5OutlineEnabled", true);

    public static final ModConfigSpec.BooleanValue ARMOR_HEALTH_ENABLED = BUILDER
            .comment("Extra hearts on armor (levels 30, 40 and 50). Off by default. true = armor gives them again, also armor that already has the levels.")
            .define("armorHealthEnabled", false);

    public static final ModConfigSpec.BooleanValue ENVIRONMENTAL_PROTECTION_ENABLED = BUILDER
            .comment("Chestplate Environmental Protection (level 5+, better at 15+). false = hazards hurt as normal.")
            .define("environmentalProtectionEnabled", true);

    public static final ModConfigSpec.BooleanValue PURITY_ENABLED = BUILDER
            .comment("Chestplate Purity (level 20+). false = Poison and Wither last as long as normal.")
            .define("purityEnabled", true);

    public static final ModConfigSpec.BooleanValue GUARDIAN_ENABLED = BUILDER
            .comment("Chestplate Guardian (level 30+). false = no barrier.")
            .define("guardianEnabled", true);

    public static final ModConfigSpec.BooleanValue SHOCKWAVE_ENABLED = BUILDER
            .comment("Chestplate Shockwave (level 40+). false = nothing happens when the Guardian barrier breaks.")
            .define("shockwaveEnabled", true);

    public static final ModConfigSpec.BooleanValue LAST_STAND_ENABLED = BUILDER
            .comment("Chestplate Last Stand (level 50). false = low health gives no protection.")
            .define("lastStandEnabled", true);

    public static final ModConfigSpec.BooleanValue SOFT_LANDING_ENABLED = BUILDER
            .comment("Boots Soft Landing (level 5+). false = normal fall damage.")
            .define("softLandingEnabled", true);

    public static final ModConfigSpec.BooleanValue LIGHTFOOT_ENABLED = BUILDER
            .comment("Boots Lightfoot (level 15+). false = normal jump height.")
            .define("lightfootEnabled", true);

    public static final ModConfigSpec.BooleanValue STEADY_FOOTING_ENABLED = BUILDER
            .comment("Boots Steady Footing (level 25+). false = normal knockback.")
            .define("steadyFootingEnabled", true);

    public static final ModConfigSpec.BooleanValue AIR_STEP_ENABLED = BUILDER
            .comment("Boots Air Step (level 35+). false = no second jump.")
            .define("airStepEnabled", true);

    public static final ModConfigSpec.BooleanValue WINDRUNNER_ENABLED = BUILDER
            .comment("Boots Windrunner (level 50). false = no dash.")
            .define("windrunnerEnabled", true);

    public static final ModConfigSpec.BooleanValue FLIGHT_ENABLED = BUILDER
            .comment("Chestplate Elytra Flight card (smithing table). false = upgraded chestplates can't glide.")
            .define("flightEnabled", true);

    public static final ModConfigSpec.BooleanValue CREATIVE_FLIGHT_ENABLED = BUILDER
            .comment("Chestplate Creative Flight card (smithing table). false = upgraded chestplates can only fly like an elytra.")
            .define("creativeFlightEnabled", true);

    public static final ModConfigSpec.BooleanValue CRASH_GUARD_ENABLED = BUILDER
            .comment("Crash Guard cards (both) on helmets (smithing table). false = normal damage from crashing while gliding.")
            .define("crashGuardEnabled", true);

    public static final ModConfigSpec.DoubleValue CRASH_GUARD_REDUCTION = BUILDER
            .comment("How much less damage you take with the Crash Guard card when you crash while gliding. 0.30 = 30% less.")
            .defineInRange("crashGuardCardReduction", 0.30, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ADVANCED_CRASH_GUARD_REDUCTION = BUILDER
            .comment("The same for the Advanced Crash Guard card. 0.60 = 60% less.")
            .defineInRange("advancedCrashGuardReduction", 0.60, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue ADVANCED_CRASH_GUARD_CHEST_CHANCE = BUILDER
            .comment("Chance to find an Advanced Crash Guard card in each End City chest. 0.10 = 10%. 0 = never.",
                    "Only counts for chests nobody has opened yet.")
            .defineInRange("advancedCrashGuardChestChance", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue OCEAN_CARD_ENABLED = BUILDER
            .comment("Ocean Card on helmets (smithing table). false = the card does nothing.")
            .define("oceanCardEnabled", true);

    public static final ModConfigSpec.DoubleValue OCEAN_CARD_BREATH_BONUS = BUILDER
            .comment("How much longer your breath lasts underwater with the Ocean Card, on top of the helmet's perk and Respiration.",
                    "1.0 = 100% longer, so twice as long.")
            .defineInRange("oceanCardBreathBonus", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue OCEAN_CARD_SWIM_BONUS = BUILDER
            .comment("How much faster you move in water with the Ocean Card. 0.20 = 20% faster.")
            .defineInRange("oceanCardSwimBonus", 0.20, 0.0, 5.0);

    public static final ModConfigSpec.BooleanValue DIVERS_LENS_ENABLED = BUILDER
            .comment("Diver's Lens on helmets (smithing table). false = you see the normal fog underwater.")
            .define("diversLensEnabled", true);

    public static final ModConfigSpec.BooleanValue MAGNET_ENABLED = BUILDER
            .comment("Magnet card (smithing table). false = drops fall on the ground as normal.")
            .define("magnetEnabled", true);

    public static final ModConfigSpec.DoubleValue MAGNET_RANGE = BUILDER
            .comment("Magnet: how far away (in blocks) items and experience orbs can be. Farther away they are let go.",
                    "Drops of a block you broke from farther away, such as the end of a Vein Miner tunnel, still come to you.")
            .defineInRange("magnetRange", 16.0, 1.0, 64.0);

    public static final ModConfigSpec.IntValue MAGNET_DURATION = BUILDER
            .comment("Magnet: how long each item is attracted, in ticks. 100 = 5 seconds. After that it's a normal item on the ground.")
            .defineInRange("magnetAttractionDuration", 100, 1, 6000);

    public static final ModConfigSpec.DoubleValue MAGNET_MAX_SPEED = BUILDER
            .comment("Magnet: how fast items can fly, in blocks per tick. 1 = 20 blocks per second.")
            .defineInRange("magnetMaxSpeed", 1.0, 0.05, 3.0);

    public static final ModConfigSpec.DoubleValue MAGNET_ACCELERATION = BUILDER
            .comment("Magnet: how much faster items fly every tick, until magnetMaxSpeed. 0.1 = full speed after 10 ticks.")
            .defineInRange("magnetAcceleration", 0.1, 0.01, 3.0);

    public static final ModConfigSpec.BooleanValue MAGNET_ATTRACT_EXPERIENCE = BUILDER
            .comment("Magnet: true = also collects experience. false = experience orbs drop as normal, for ranged kills too.")
            .define("magnetAttractExperience", true);

    public static final ModConfigSpec.BooleanValue MAGNET_ATTRACT_WHEN_FULL = BUILDER
            .comment("Magnet: true = items also fly to you when they don't fit in your inventory. false = they are let go.")
            .define("magnetAttractWhenFull", true);

    public static final ModConfigSpec.BooleanValue MAGNET_THROUGH_WALLS = BUILDER
            .comment("Magnet: true = items fly through blocks. false = blocks stop them.")
            .define("magnetThroughWalls", true);

    public static final ModConfigSpec.BooleanValue MAGNET_OWN_DROPS_ONLY = BUILDER
            .comment("Magnet: true = only drops you made with the tool. false = also other loose items and orbs in range,",
                    "except items that a player threw away.")
            .define("magnetOwnDropsOnly", true);

    public static final ModConfigSpec.BooleanValue MAGNET_RANGED_INSTANT_PICKUP = BUILDER
            .comment("Magnet on a bow, crossbow or thrown trident: true = loot and experience go straight to you.",
                    "false = they fly to you like other drops, so only from within magnetRange.")
            .define("magnetRangedInstantPickup", true);

    public static final ModConfigSpec.BooleanValue MAGNET_RANGED_UNLIMITED_RANGE = BUILDER
            .comment("Magnet on ranged weapons: true = from any distance. false = only from within magnetRange.")
            .define("magnetRangedUnlimitedRange", true);

    public static final ModConfigSpec.BooleanValue MAGNET_RANGED_OVERFLOW_AT_PLAYER = BUILDER
            .comment("Magnet on ranged weapons: true = loot that doesn't fit in your inventory drops at your feet. false = it stays at the mob.")
            .define("magnetRangedOverflowAtPlayer", true);

    public static final ModConfigSpec.BooleanValue AUTO_SMELT_ENABLED = BUILDER
            .comment("Pickaxe and shovel Auto Smelt card. false = upgraded tools drop the normal, unsmelted items.")
            .define("autoSmeltEnabled", true);

    public static final ModConfigSpec.BooleanValue AUTO_SMELT_GIVES_XP = BUILDER
            .comment("true = Auto Smelt also gives the experience a furnace would have given for those items.")
            .define("autoSmeltGivesXp", true);

    public static final ModConfigSpec.IntValue AUTO_SMELT_BLOCKS_PER_DURABILITY = BUILDER
            .comment("Auto Smelt takes 1 extra durability for every this many blocks of stone or deepslate that dropped as themselves, or sand that became glass. 0 = free.",
                    "Unbreaking and Stone Saver don't reduce it.")
            .defineInRange("autoSmeltBlocksPerDurability", 5, 0, 1000);

    public static final ModConfigSpec.DoubleValue AUTO_SMELT_CHEST_CHANCE = BUILDER
            .comment("Chance to find an Auto Smelt card in each bastion chest (all four kinds). 0.10 = 10%. 0 = never.",
                    "Only counts for chests nobody has opened yet.")
            .defineInRange("autoSmeltChestChance", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue VOID_FILTER_ENABLED = BUILDER
            .comment("Void Filter card. false = selected items drop as normal.")
            .define("voidFilterEnabled", true);

    public static final ModConfigSpec.DoubleValue VOID_FILTER_CHEST_CHANCE = BUILDER
            .comment("Chance to find a Void Filter card in each stronghold chest (all three kinds) and End City chest. 0.10 = 10%. 0 = never.",
                    "Only counts for chests nobody has opened yet.")
            .defineInRange("voidFilterChestChance", 0.10, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue SNIPER_ENABLED = BUILDER
            .comment("Sniper card (crossbows). false = arrows drop as normal and there is no zoom.")
            .define("sniperEnabled", true);

    public static final ModConfigSpec.DoubleValue SNIPER_ZOOM = BUILDER
            .comment("The most the Sniper card can zoom in. 10 = the same as a spyglass (the most Minecraft allows).",
                    "Players scroll to zoom less, down to 1.5.")
            .defineInRange("sniperZoom", 10.0, 1.5, 10.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_ARMOR_IGNORE = BUILDER
            .comment("Fraction of armor damage reduction ignored by armor-piercing bolts.")
            .defineInRange("sniperBoltArmorIgnore", 0.50, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_FIRE_SECONDS = BUILDER
            .comment("Seconds an incendiary bolt sets its target on fire.")
            .defineInRange("sniperBoltFireSeconds", 8.0, 0.0, 60.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_EXPLOSION_POWER = BUILDER
            .comment("Explosive bolt blast strength. Never breaks blocks or starts fires.")
            .defineInRange("sniperBoltExplosionPower", 1.5, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_HIGH_EXPLOSION_POWER = BUILDER
            .comment("High-explosive bolt blast strength. Never breaks blocks or starts fires.")
            .defineInRange("sniperBoltHighExplosionPower", 2.5, 0.0, 6.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_FRAGMENT_RADIUS = BUILDER
            .comment("Fragmentation bolt splash radius in blocks.")
            .defineInRange("sniperBoltFragmentRadius", 3.0, 0.0, 12.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_FRAGMENT_DAMAGE = BUILDER
            .comment("Fragmentation bolt splash base damage in health points, before armor.")
            .defineInRange("sniperBoltFragmentDamage", 4.0, 0.0, 40.0);

    public static final ModConfigSpec.DoubleValue SNIPER_BOLT_HOLLOW_BONUS = BUILDER
            .comment("Extra damage against targets with zero armor. 0.5 = 50%.")
            .defineInRange("sniperBoltHollowBonus", 0.50, 0.0, 3.0);

    public static final ModConfigSpec.IntValue SNIPER_BOLT_CRYO_SECONDS = BUILDER
            .comment("Cryogenic bolt slows targets at Slowness III for this many seconds. Freeze-capable targets also get frozen ticks.")
            .defineInRange("sniperBoltCryoSeconds", 5, 0, 60);

    public static final ModConfigSpec.IntValue SHOCK_IMMUNITY = BUILDER
            .comment("Seconds after a Shock Bolt stun before another can apply. Hits still deal damage.")
            .defineInRange("sniperBoltShockImmunitySeconds", 5, 0, 120);

    public static final ModConfigSpec.IntValue SNIPER_BOLT_SHOCK_SECONDS = BUILDER
            .comment("Shock bolt disables ordinary melee damage and ground movement (Slowness VII) for this many seconds.")
            .defineInRange("sniperBoltShockSeconds", 2, 0, 20);

    public static final ModConfigSpec.DoubleValue SNIPER_CHEST_CHANCE = BUILDER
            .comment("Chance to find a Sniper card in each Ancient City chest. 0.05 = 5%. 0 = never.",
                    "Only counts for chests nobody has opened yet.")
            .defineInRange("sniperChestChance", 0.05, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue SOULBOUND_ENABLED = BUILDER
            .comment("Soulbound card (smithing table). false = soulbound items drop on death like everything else.")
            .define("soulboundEnabled", true);

    public static final ModConfigSpec.DoubleValue SOULBOUND_CHEST_CHANCE = BUILDER
            .comment("Chance to find a Soulbound card in each Ancient City chest. 0.05 = 5%. 0 = never.",
                    "Only counts for chests nobody has opened yet.")
            .defineInRange("soulboundChestChance", 0.05, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue AREA_MINING_EXTRA_TIME_PER_BLOCK = BUILDER
            .comment("Extra mining time for each extra block that 3x3 or 5x5 Mining breaks. 0.15 = +15%, so a full 3x3 takes 2.2 times",
                    "as long as one block, and a full 5x5 4.6 times.",
                    "0 = no slowdown.")
            .defineInRange("areaMiningExtraTimePerBlock", 0.15, 0.0, 10.0);

    public static final ModConfigSpec.IntValue AREA_MINING_DURABILITY_PER_BLOCK = BUILDER
            .comment("Durability each extra block of 3x3 Mining costs (the block you hit costs the normal 1).",
                    "Always charged in full: Unbreaking doesn't reduce it.")
            .defineInRange("areaMiningDurabilityPerBlock", 1, 0, 100);

    public static final ModConfigSpec.BooleanValue TORCH_ENABLED = BUILDER
            .comment("Pickaxe Torch card (smithing table). false = right-clicking with an upgraded pickaxe places no torch.")
            .define("torchEnabled", true);

    public static final ModConfigSpec.IntValue TORCH_DURABILITY_COST = BUILDER
            .comment("Durability a pickaxe with the Torch card loses for each torch it places. 0 = free.",
                    "Always charged in full: Unbreaking doesn't reduce it.")
            .defineInRange("torchDurabilityCost", 2, 0, 1000);

    static { BUILDER.pop(); }

    // ---------------- Weapon oils ----------------
    static { BUILDER.push("fletchingTable"); }
    public static final ModConfigSpec.BooleanValue ENABLE_FLETCHING_TABLE = BUILDER.define("enableFletchingTable", true);
    public static final ModConfigSpec.IntValue ARROW_OUTPUT_MULTIPLIER = BUILDER.defineInRange("arrowOutputMultiplier", 2, 1, 16);
    public static final ModConfigSpec.IntValue SPECTRAL_ARROW_OUTPUT_MULTIPLIER = BUILDER.defineInRange("spectralArrowOutputMultiplier", 2, 1, 16);
    public static final ModConfigSpec.BooleanValue FLETCHING_IMPORT_ARROW_RECIPES = BUILDER.define("fletchingImportArrowRecipes", true);
    public static final ModConfigSpec.BooleanValue FLETCHING_IMPORT_MODDED_RECIPES = BUILDER.define("fletchingImportModdedRecipes", true);
    public static final ModConfigSpec.BooleanValue FLETCHING_ALLOW_REGULAR_POTIONS = BUILDER.define("fletchingAllowRegularPotions", false);
    public static final ModConfigSpec.BooleanValue FLETCHING_ALLOW_SPLASH_POTIONS = BUILDER.define("fletchingAllowSplashPotions", false);
    public static final ModConfigSpec.BooleanValue FLETCHING_ALLOW_FLASKS = BUILDER.define("fletchingAllowFlasks", false);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FLETCHING_RECIPE_BLACKLIST =
            BUILDER.defineListAllowEmpty("fletchingRecipeBlacklist", List.<String>of(),
                    () -> "example:arrow", value -> value instanceof String);
    static { BUILDER.pop(); }

    static { BUILDER.comment("Consumable oils, independent of leveling. A charge is spent only after a successful activation.").push("weaponOils"); }
    public static final ModConfigSpec.DoubleValue OIL_CHANCE = BUILDER
            .comment("Chance per eligible melee attack. 0.15 = 15%.")
            .defineInRange("activationChance", 0.15, 0.0, 1.0);

    public static final ModConfigSpec.IntValue CONCENTRATED_OIL_MULTIPLIER = BUILDER
            .comment("Charge multiplier for concentrated weapon oils.")
            .defineInRange("concentratedOilMultiplier", 2, 1, 10);

    public static final ModConfigSpec.IntValue OIL_CHARGES = BUILDER
            .comment("Charges supplied by one oil bottle.")
            .defineInRange("charges", 8, 1, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OIL_WHITELIST = BUILDER
            .comment("Oil weapon whitelist. Item IDs or mod IDs. Blacklist takes priority; ranged weapon items are always excluded.")
            .defineListAllowEmpty("weaponWhitelist", List.of(), () -> "somemod:greatsword", o -> o instanceof String text && !text.isBlank());

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OIL_BLACKLIST = BUILDER
            .comment("Oil weapon blacklist. Item IDs or mod IDs. Blacklist takes priority; ranged weapon items are always excluded.")
            .defineListAllowEmpty("weaponBlacklist", List.of(), () -> "somemod:greatsword", o -> o instanceof String text && !text.isBlank());

    public static final ModConfigSpec.IntValue OIL_VENOM_SECONDS = BUILDER
            .comment("venom effect duration in seconds.")
            .defineInRange("venomSeconds", 5, 0, 120);

    public static final ModConfigSpec.IntValue OIL_VENOM_LEVEL = BUILDER
            .comment("venom status effect level (1 = I).")
            .defineInRange("venomLevel", 3, 1, 10);

    public static final ModConfigSpec.IntValue OIL_FROST_SECONDS = BUILDER
            .comment("frostbite effect duration in seconds.")
            .defineInRange("frostbiteSeconds", 5, 0, 120);

    public static final ModConfigSpec.IntValue OIL_FROST_LEVEL = BUILDER
            .comment("frostbite status effect level (1 = I).")
            .defineInRange("frostbiteLevel", 3, 1, 10);

    public static final ModConfigSpec.IntValue OIL_WITHER_SECONDS = BUILDER
            .comment("withering effect duration in seconds.")
            .defineInRange("witheringSeconds", 5, 0, 120);

    public static final ModConfigSpec.IntValue OIL_WITHER_LEVEL = BUILDER
            .comment("withering status effect level (1 = I).")
            .defineInRange("witheringLevel", 2, 1, 10);

    public static final ModConfigSpec.IntValue OIL_PARALYSIS_SECONDS = BUILDER
            .comment("Paralysis length in seconds. Bosses immune.")
            .defineInRange("paralyticSeconds", 2, 0, 60);

    public static final ModConfigSpec.IntValue OIL_BLEED_SECONDS = BUILDER
            .comment("Bleeding duration, refreshed on each activation.")
            .defineInRange("hemorrhageSeconds", 5, 0, 120);

    public static final ModConfigSpec.DoubleValue OIL_BLEED_DAMAGE = BUILDER
            .comment("Base health points per second per bleed stack.")
            .defineInRange("hemorrhageDamagePerStack", 1.0, 0.0, 20.0);

    public static final ModConfigSpec.IntValue OIL_BLEED_STACKS = BUILDER
            .comment("Maximum stacks of hemorrhage.")
            .defineInRange("hemorrhageMaxStacks", 3, 1, 10);

    public static final ModConfigSpec.IntValue OIL_DISRUPTION_SECONDS = BUILDER
            .comment("disruption duration in seconds.")
            .defineInRange("disruptionSeconds", 8, 0, 120);

    public static final ModConfigSpec.DoubleValue OIL_DISRUPTION_AMOUNT = BUILDER
            .comment("disruption fraction, reduced by half on configured bosses.")
            .defineInRange("disruptionAmount", 0.75, 0.0, 1.0);

    public static final ModConfigSpec.IntValue OIL_WEAKEN_SECONDS = BUILDER
            .comment("weakening duration in seconds.")
            .defineInRange("weakeningSeconds", 6, 0, 120);

    public static final ModConfigSpec.DoubleValue OIL_WEAKEN_AMOUNT = BUILDER
            .comment("weakening fraction, reduced by half on configured bosses.")
            .defineInRange("weakeningAmount", 0.25, 0.0, 1.0);

    public static final ModConfigSpec.IntValue OIL_NULLIFICATION_SECONDS = BUILDER
            .comment("Duration for which nullification prevents the target inflicting harmful status effects on others. Configured bosses are immune.")
            .defineInRange("nullificationSeconds", 6, 0, 120);

    public static final ModConfigSpec.IntValue OIL_BRITTLE_SECONDS = BUILDER
            .comment("brittleness duration in seconds.")
            .defineInRange("brittlenessSeconds", 8, 0, 120);

    public static final ModConfigSpec.DoubleValue OIL_BRITTLE_AMOUNT = BUILDER
            .comment("brittleness fraction, reduced by half on configured bosses.")
            .defineInRange("brittlenessAmount", 0.25, 0.0, 1.0);

    static { BUILDER.pop(); }

    static { BUILDER.push("unraveling"); }
    public static final ModConfigSpec.BooleanValue UNRAVELING_ENABLED = BUILDER.define("enabled", true);
    public static final ModConfigSpec.DoubleValue UNRAVELING_MULTIPLIER = BUILDER
            .comment("Multiply the total durability cost per craft, rounded up before Unbreaking.")
            .defineInRange("durabilityMultiplier", 1.0, 0.0, 100.0);
    public static final ModConfigSpec.BooleanValue UNRAVELING_EQUIPMENT = BUILDER.define("allowEquipmentRecycling", true);
    public static final ModConfigSpec.BooleanValue UNRAVELING_TEXTILES = BUILDER.define("allowTextileRecycling", true);
    public static final ModConfigSpec.BooleanValue UNRAVELING_DECORATIVE = BUILDER.define("allowDecorativeRecycling", true);
    static { BUILDER.pop(); }

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** False on the title screen (no world loaded yet): then the values above can't be read. */
    public static boolean isLoaded() {
        return SPEC.isLoaded();
    }
}
