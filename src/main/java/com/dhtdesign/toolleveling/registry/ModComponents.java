package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxData;
import com.dhtdesign.toolleveling.oil.OilData;
import com.dhtdesign.toolleveling.oil.OilType;
import com.dhtdesign.toolleveling.repair.RepairKitSettings;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolkit.ToolkitData;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.pick.VeinShape;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilterData;
import com.mojang.serialization.Codec;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers our custom item data ("data component") with the game.
 * In-game they are called toolleveling:tool_progress, toolleveling:step_assist (boots with the Step Assist card),
 * toolleveling:stored_durability (repair kits only) and toolleveling:area_mining (pickaxes with the 3x3 upgrade).
 */
public class ModComponents {

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ToolLeveling.MODID);

    public static final Supplier<DataComponentType<ToolProgress>> TOOL_PROGRESS =
            COMPONENTS.registerComponentType("tool_progress", builder -> builder
                    .persistent(ToolProgress.CODEC)
                    .networkSynchronized(ToolProgress.STREAM_CODEC));

    /** A tool from another mod whose durability isn't the normal one of its item, for example because it is built from parts: that durability, without our perks. */
    public static final Supplier<DataComponentType<Integer>> BASE_DURABILITY =
            COMPONENTS.registerComponentType("base_durability", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Paper with the pose of a Training Dummy on it. */
    public static final Supplier<DataComponentType<DummyPosture>> DUMMY_POSE =
            COMPONENTS.registerComponentType("dummy_pose", builder -> builder
                    .persistent(DummyPosture.CODEC)
                    .networkSynchronized(DummyPosture.STREAM_CODEC));

    /** Magma Walker: missing = not installed. Frost Walker: missing = vanilla behavior. */
    public static final Supplier<DataComponentType<Boolean>> MAGMA_WALKER =
            COMPONENTS.registerComponentType("magma_walker", builder -> builder
                    .persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final Supplier<DataComponentType<Boolean>> FROST_WALKER_ON =
            COMPONENTS.registerComponentType("frost_walker_on", builder -> builder
                    .persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** Boots with the Step Assist card: true = on, false = switched off. Missing = no card. */
    public static final Supplier<DataComponentType<Boolean>> STEP_ASSIST =
            COMPONENTS.registerComponentType("step_assist", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * NOT USED any more: the old Step Assist levels. Keep this registered: boots saved before Step Assist became
     * a card still have this data, and Minecraft can't load an item that has data it doesn't know.
     */
    public static final Supplier<DataComponentType<Unit>> OLD_STEP_PROGRESS =
            COMPONENTS.registerComponentType("step_progress", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Repair kits: how much durability is stored in it. 1 stored = 1 repaired. */
    public static final Supplier<DataComponentType<Integer>> STORED_DURABILITY =
            COMPONENTS.registerComponentType("stored_durability", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Integer>> REPAIR_CREDIT =
            COMPONENTS.registerComponentType("repair_credit", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Boolean>> LEVELED_LOOT =
            COMPONENTS.registerComponentType("leveled_loot", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** Only on repair kits from before stored durability: their repair points, worth 25 durability each. RepairKitItem converts them. Keep this registered. */
    public static final Supplier<DataComponentType<Integer>> OLD_REPAIR_POINTS =
            COMPONENTS.registerComponentType("repair_points", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Advanced Repair Kits: the settings from its window. Missing = the defaults in the config. */
    public static final Supplier<DataComponentType<RepairKitSettings>> REPAIR_KIT_SETTINGS =
            COMPONENTS.registerComponentType("repair_kit_settings", builder -> builder
                    .persistent(RepairKitSettings.CODEC)
                    .networkSynchronized(RepairKitSettings.STREAM_CODEC));

    /** Potion Vial and Elixir: how many drinks are left. The potion itself is in the game's own minecraft:potion_contents. */
    public static final Supplier<DataComponentType<Integer>> POTION_CHARGES =
            COMPONENTS.registerComponentType("potion_charges", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Quivers: the kind of arrow chosen in the radial menu. Missing = nothing chosen, the first arrows are shot. */
    public static final Supplier<DataComponentType<ItemStackTemplate>> CHOSEN_ARROW =
            COMPONENTS.registerComponentType("chosen_arrow", builder -> builder
                    .persistent(ItemStackTemplate.CODEC)
                    .networkSynchronized(ItemStackTemplate.STREAM_CODEC));

    /** Quivers: the kind of firework rocket chosen with a crossbow. It goes before the chosen arrow. Missing = no rockets are shot. */
    public static final Supplier<DataComponentType<ItemStackTemplate>> CHOSEN_ROCKET =
            COMPONENTS.registerComponentType("chosen_rocket", builder -> builder
                    .persistent(ItemStackTemplate.CODEC)
                    .networkSynchronized(ItemStackTemplate.STREAM_CODEC));

    /** The one oil type in an alchemical container. POTION_CHARGES counts bottles, not weapon activations. */
    public static final Supplier<DataComponentType<OilType>> FLASK_OIL =
            COMPONENTS.registerComponentType("flask_oil", builder -> builder.persistent(OilType.CODEC)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8.map(OilType::valueOf, OilType::name)));

    public static final Supplier<DataComponentType<Unit>> FLASK_CONCENTRATED =
            COMPONENTS.registerComponentType("flask_concentrated", builder -> builder.persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    public static final Supplier<DataComponentType<Unit>> REINFORCED_STORAGE =
            COMPONENTS.registerComponentType("reinforced_storage", builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));

    public static final Supplier<DataComponentType<RestockSettings>> RESTOCK_SETTINGS =
            COMPONENTS.registerComponentType("restock_settings", builder -> builder
                    .persistent(RestockSettings.CODEC)
                    .networkSynchronized(RestockSettings.STREAM_CODEC));

    public static final Supplier<DataComponentType<ItemStackTemplate>> RESTOCK_SELECTED =
            COMPONENTS.registerComponentType("restock_selected", builder -> builder
                    .persistent(ItemStackTemplate.CODEC).networkSynchronized(ItemStackTemplate.STREAM_CODEC));

    /** Remaining weapon oil charges. Independent of leveling, durability and enchantments. */
    public static final Supplier<DataComponentType<OilData>> WEAPON_OIL =
            COMPONENTS.registerComponentType("weapon_oil", builder -> builder.persistent(OilData.CODEC).networkSynchronized(OilData.STREAM_CODEC));

    /** Quivers: separately selected special bolt, used only with active Sniper. */
    public static final Supplier<DataComponentType<ItemStackTemplate>> CHOSEN_SNIPER_BOLT =
            COMPONENTS.registerComponentType("chosen_sniper_bolt", builder -> builder
                    .persistent(ItemStackTemplate.CODEC)
                    .networkSynchronized(ItemStackTemplate.STREAM_CODEC));

    /** Manually selected flight duration in a Rocket Pouch. Missing = automatic lowest available. */
    public static final Supplier<DataComponentType<Integer>> ROCKET_POUCH_FLIGHT =
            COMPONENTS.registerComponentType("rocket_pouch_flight", builder -> builder
                    .persistent(Codec.intRange(1, 3)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Lunch Boxes: the food inside, the locks and the settings. */
    public static final Supplier<DataComponentType<LunchBoxData>> LUNCH_BOX =
            COMPONENTS.registerComponentType("lunch_box", builder -> builder
                    .persistent(LunchBoxData.CODEC)
                    .networkSynchronized(LunchBoxData.STREAM_CODEC));

    /** Tool Belts: the tools inside. */
    public static final Supplier<DataComponentType<ToolBeltData>> TOOL_BELT =
            COMPONENTS.registerComponentType("tool_belt", builder -> builder
                    .persistent(ToolBeltData.CODEC)
                    .networkSynchronized(ToolBeltData.STREAM_CODEC));

    /** A tool that came out of a Tool Belt: the belt slot it goes back to. Removed again when the tool goes back. */
    public static final Supplier<DataComponentType<Integer>> TOOL_BELT_SLOT =
            COMPONENTS.registerComponentType("tool_belt_slot", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /**
     * NOT USED any more: the first version of the Tool Belt marked tools with an ID. Keep this registered: tools saved
     * then still have it, and Minecraft can't load an item that has data it doesn't know.
     */
    public static final Supplier<DataComponentType<UUID>> OLD_TOOL_BELT_ID =
            COMPONENTS.registerComponentType("tool_belt_id", builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** Utility Toolkits: the installed workstations, the selected one and the condition of the Anvil. */
    public static final Supplier<DataComponentType<ToolkitData>> UTILITY_TOOLKIT =
            COMPONENTS.registerComponentType("utility_toolkit", builder -> builder
                    .persistent(ToolkitData.CODEC)
                    .networkSynchronized(ToolkitData.STREAM_CODEC));

    /** Tools with the 3x3 or 5x5 Mining upgrade: true = on, false = switched off (1x1). Missing = no upgrade. */
    public static final Supplier<DataComponentType<Boolean>> AREA_MINING =
            COMPONENTS.registerComponentType("area_mining", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Tools with the 5x5 Mining upgrade: true = the 5x5 pattern is chosen, false = the 3x3 one. Missing = no 5x5 card. See AreaMiningMode. */
    public static final Supplier<DataComponentType<Boolean>> AREA_MINING_5X5 =
            COMPONENTS.registerComponentType("area_mining_5x5", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Pickaxes and shovels: the shape chosen for Vein Miner. Missing = the default one (veinMinerDefaultShape in the config). */
    public static final Supplier<DataComponentType<VeinShape>> VEIN_SHAPE =
            COMPONENTS.registerComponentType("vein_shape", builder -> builder
                    .persistent(VeinShape.CODEC)
                    .networkSynchronized(VeinShape.STREAM_CODEC));

    /** Shovels: false = Vein Miner switched off in Tool Settings. Missing or true = on (once the shovel has unlocked it). */
    public static final Supplier<DataComponentType<Boolean>> SHOVEL_VEIN_MINER =
            COMPONENTS.registerComponentType("shovel_vein_miner", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Axes: false = Bark Stripper switched off in Tool Settings. Missing or true = on (once the axe has unlocked it). */
    public static final Supplier<DataComponentType<Boolean>> BARK_STRIPPER =
            COMPONENTS.registerComponentType("bark_stripper", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Shears: false = that perk is switched off in Tool Settings. Missing or true = on (once the shears have unlocked it). See ShearsPerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> MASS_SHEARING =
            COMPONENTS.registerComponentType("mass_shearing", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> HEDGE_TRIMMER =
            COMPONENTS.registerComponentType("hedge_trimmer", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> GENTLE_HARVEST =
            COMPONENTS.registerComponentType("gentle_harvest", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Shears with the Void Filter card: true = everything Hedge Trimmer cuts is destroyed. Missing or false = it drops. */
    public static final Supplier<DataComponentType<Boolean>> HEDGE_TRIMMER_VOID =
            COMPONENTS.registerComponentType("hedge_trimmer_void", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Shears: true = Hedge Trimmer breaks plants as if by hand (seeds, saplings). Missing or false = it shears them. */
    public static final Supplier<DataComponentType<Boolean>> HEDGE_TRIMMER_BREAK =
            COMPONENTS.registerComponentType("hedge_trimmer_break", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> MASTER_SHEARER =
            COMPONENTS.registerComponentType("master_shearer", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Tools with the Magnet card: true = on, false = switched off. Missing = no card. */
    public static final Supplier<DataComponentType<Boolean>> MAGNET =
            COMPONENTS.registerComponentType("magnet", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Spears: false = that perk is switched off in Tool Settings. Missing or true = on (once the spear has unlocked it). See SpearPerk. */
    public static final Supplier<DataComponentType<Boolean>> EXTENDED_REACH =
            COMPONENTS.registerComponentType("extended_reach", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> IMPALE =
            COMPONENTS.registerComponentType("impale", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> ARMOR_PIERCER =
            COMPONENTS.registerComponentType("armor_piercer", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> RELENTLESS_CHARGE =
            COMPONENTS.registerComponentType("relentless_charge", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Tridents: no longer used, because their perks are always active now. They must stay registered: without them, Minecraft can't load tridents that still have one. */
    public static final Supplier<DataComponentType<Boolean>> TIDAL_THRUST =
            COMPONENTS.registerComponentType("tidal_thrust", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> STORM_CHANNEL =
            COMPONENTS.registerComponentType("storm_channel", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> SWIFT_RETURN =
            COMPONENTS.registerComponentType("swift_return", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> TRIDENT_AQUA_AFFINITY =
            COMPONENTS.registerComponentType("trident_aqua_affinity", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> RIPTIDE_MASTERY =
            COMPONENTS.registerComponentType("riptide_mastery", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Bows: false = that perk is switched off in Tool Settings. Missing or true = on (once the bow has unlocked it). See BowPerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> STEADY_AIM =
            COMPONENTS.registerComponentType("steady_aim", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> MOBILE_ARCHER =
            COMPONENTS.registerComponentType("mobile_archer", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> LONGSHOT =
            COMPONENTS.registerComponentType("longshot", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> HUNTERS_MARK =
            COMPONENTS.registerComponentType("hunters_mark", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> QUICK_NOCK =
            COMPONENTS.registerComponentType("quick_nock", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> RICOCHET =
            COMPONENTS.registerComponentType("ricochet", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Axes: false = that perk is switched off in Tool Settings. Missing or true = on (once the axe has unlocked it). See AxePerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> TIMBER_SAVER =
            COMPONENTS.registerComponentType("timber_saver", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> SEED_COLLECTOR =
            COMPONENTS.registerComponentType("seed_collector", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> REFORESTATION =
            COMPONENTS.registerComponentType("reforestation", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> TIMBER_MASTER =
            COMPONENTS.registerComponentType("timber_master", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Pickaxes: false = that perk is switched off in Tool Settings. Missing or true = on (once the pickaxe has unlocked it). See PickaxePerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> STONE_SAVER =
            COMPONENTS.registerComponentType("stone_saver", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> PROSPECTOR =
            COMPONENTS.registerComponentType("prospector", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> MINERAL_RECOVERY =
            COMPONENTS.registerComponentType("mineral_recovery", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> DEEP_MINER =
            COMPONENTS.registerComponentType("deep_miner", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> MOTHERLODE =
            COMPONENTS.registerComponentType("motherlode", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Hoes: false = that perk is switched off in Tool Settings. Missing or true = on (once the hoe has unlocked it). See HoePerk. */
    public static final Supplier<DataComponentType<Boolean>> MASS_PLANTING =
            COMPONENTS.registerComponentType("mass_planting", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> CULTIVATOR =
            COMPONENTS.registerComponentType("cultivator", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> BOUNTIFUL_HARVEST =
            COMPONENTS.registerComponentType("bountiful_harvest", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Brushes: false = that perk is switched off in Tool Settings. Missing or true = on (once the brush has unlocked it). See BrushPerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> CAREFUL_EXCAVATION =
            COMPONENTS.registerComponentType("careful_excavation", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> ARCHAEOLOGISTS_EYE =
            COMPONENTS.registerComponentType("archaeologists_eye", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> HIDDEN_RELICS =
            COMPONENTS.registerComponentType("hidden_relics", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> ARTIFACT_HUNTER =
            COMPONENTS.registerComponentType("artifact_hunter", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> ANCIENT_DISCOVERY =
            COMPONENTS.registerComponentType("ancient_discovery", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Fishing rods: false = that perk is switched off in Tool Settings. Missing or true = on (once the rod has unlocked it). See FishingPerk.
     * The perks that are always active don't read theirs any more, but it must stay registered: without it, Minecraft can't load items that still have it. */
    public static final Supplier<DataComponentType<Boolean>> QUICK_CAST =
            COMPONENTS.registerComponentType("quick_cast", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> BOUNTIFUL_CATCH =
            COMPONENTS.registerComponentType("bountiful_catch", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> LURE_MASTER =
            COMPONENTS.registerComponentType("lure_master", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> DEEP_ANGLER =
            COMPONENTS.registerComponentType("deep_angler", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> TREASURE_SENSE =
            COMPONENTS.registerComponentType("treasure_sense", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> SHIPWRECK_TREASURE =
            COMPONENTS.registerComponentType("shipwreck_treasure", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Swords: false = that perk is switched off in Tool Settings. Missing or true = on (once the sword has unlocked it). See SwordPerk. */
    public static final Supplier<DataComponentType<Boolean>> WIDE_SWEEP =
            COMPONENTS.registerComponentType("wide_sweep", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> EXECUTIONER =
            COMPONENTS.registerComponentType("executioner", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> BATTLE_FRENZY =
            COMPONENTS.registerComponentType("battle_frenzy", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> FINISHING_BLOW =
            COMPONENTS.registerComponentType("finishing_blow", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> LIFESTEAL =
            COMPONENTS.registerComponentType("lifesteal", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * The old switches of three chestplate perks that are always active now. Nothing reads them any more, but they must stay
     * registered: a chestplate that saved one couldn't be loaded without it.
     */
    public static final Supplier<DataComponentType<Boolean>> ENVIRONMENTAL_PROTECTION =
            COMPONENTS.registerComponentType("environmental_protection", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> GUARDIAN =
            COMPONENTS.registerComponentType("guardian", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> LAST_STAND =
            COMPONENTS.registerComponentType("last_stand", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** The switch of a leggings perk that was only in test versions. Same reason: test items may have saved it. */
    public static final Supplier<DataComponentType<Boolean>> QUIET_STEPS =
            COMPONENTS.registerComponentType("quiet_steps", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Armor and shields: false = that perk is switched off in Gear Settings. Missing or true = on (once it is unlocked). */
    public static final Supplier<DataComponentType<Boolean>> SHOCKWAVE =
            COMPONENTS.registerComponentType("shockwave", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> DANGER_SENSE =
            COMPONENTS.registerComponentType("danger_sense", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> SWIFT_STRIDE =
            COMPONENTS.registerComponentType("swift_stride", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> SHIELD_BASH =
            COMPONENTS.registerComponentType("shield_bash", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> DEFLECTION =
            COMPONENTS.registerComponentType("deflection", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * Boots: false = that perk is switched off in Tool Settings. Missing or true = on (once the boots have unlocked it). See BootsPerk.
     * Soft Landing and Steady Footing are always active now, but their entries must stay: boots that saved one couldn't be loaded without it.
     */
    public static final Supplier<DataComponentType<Boolean>> SOFT_LANDING =
            COMPONENTS.registerComponentType("soft_landing", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> LIGHTFOOT =
            COMPONENTS.registerComponentType("lightfoot", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> STEADY_FOOTING =
            COMPONENTS.registerComponentType("steady_footing", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> AIR_STEP =
            COMPONENTS.registerComponentType("air_step", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Boolean>> WINDRUNNER =
            COMPONENTS.registerComponentType("windrunner", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Chestplates with the Elytra Flight card, while it is switched off. (Switched on, they have Minecraft's own "glider" data instead.) */
    public static final Supplier<DataComponentType<Unit>> FLIGHT_OFF =
            COMPONENTS.registerComponentType("flight_off", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Chestplates with the Creative Flight card: true = creative flight chosen, false = elytra. Missing = no card. */
    public static final Supplier<DataComponentType<Boolean>> CREATIVE_FLIGHT =
            COMPONENTS.registerComponentType("creative_flight", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final Supplier<DataComponentType<Unit>> TORCH_MODE =
            COMPONENTS.registerComponentType("torch_mode", builder -> builder
                    .persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));

    /** Pickaxes with the Torch card: right-click places a torch. Missing = no card. */
    public static final Supplier<DataComponentType<Unit>> TORCH_PLACING =
            COMPONENTS.registerComponentType("torch_placing", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Pickaxes and shovels with the Auto Smelt card: true = on, false = switched off. Missing = no card. */
    public static final Supplier<DataComponentType<Boolean>> AUTO_SMELT =
            COMPONENTS.registerComponentType("auto_smelt", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Tools with the Void Filter card: the on/off switch and the items to destroy. Missing = no card. */
    public static final Supplier<DataComponentType<VoidFilterData>> VOID_FILTER =
            COMPONENTS.registerComponentType("void_filter", builder -> builder
                    .persistent(VoidFilterData.CODEC)
                    .networkSynchronized(VoidFilterData.STREAM_CODEC));

    /** Crossbows with the Sniper card: straight arrows and a zoom. Missing = no card. */
    public static final Supplier<DataComponentType<Unit>> SNIPER =
            COMPONENTS.registerComponentType("sniper", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Crossbows with the Sniper card and Multishot: present = the player chose Multishot, missing = Sniper. */
    public static final Supplier<DataComponentType<Unit>> MULTISHOT_CHOSEN =
            COMPONENTS.registerComponentType("multishot_chosen", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    public static final Supplier<DataComponentType<Unit>> UNRAVELING =
            COMPONENTS.registerComponentType("unraveling", builder -> builder
                    .persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));

    /** Items with the Soulbound card: they stay with you when you die. Missing = no card. */
    public static final Supplier<DataComponentType<Unit>> SOULBOUND =
            COMPONENTS.registerComponentType("soulbound", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Helmets with the Crash Guard card. Missing = no card. */
    public static final Supplier<DataComponentType<Unit>> CRASH_GUARD =
            COMPONENTS.registerComponentType("crash_guard", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** The same with the Advanced Crash Guard card, which replaces the normal one. */
    public static final Supplier<DataComponentType<Unit>> ADVANCED_CRASH_GUARD =
            COMPONENTS.registerComponentType("advanced_crash_guard", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Helmets with the Ocean Card. Missing = no card. */
    public static final Supplier<DataComponentType<Unit>> OCEAN =
            COMPONENTS.registerComponentType("ocean", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(Unit.STREAM_CODEC));

    /** Helmets with the Diver's Lens: true = switched on, false = switched off, missing = no card. */
    public static final Supplier<DataComponentType<Boolean>> DIVERS_LENS =
            COMPONENTS.registerComponentType("divers_lens", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Pickaxes and shovels holding both Silk Touch and Fortune, tridents holding both Riptide and Loyalty: the one that is switched out right now (see EnchantSwitch). */
    public static final Supplier<DataComponentType<ItemEnchantments>> SPARE_ENCHANT =
            COMPONENTS.registerComponentType("spare_enchant", builder -> builder
                    .persistent(ItemEnchantments.CODEC)
                    .networkSynchronized(ItemEnchantments.STREAM_CODEC));

    /** Training Dummies you picked up: the settings they had. Missing = the normal settings. */
    public static final Supplier<DataComponentType<DummySettings>> TRAINING_DUMMY =
            COMPONENTS.registerComponentType("training_dummy", builder -> builder
                    .persistent(DummySettings.CODEC)
                    .networkSynchronized(DummySettings.STREAM_CODEC));
}
