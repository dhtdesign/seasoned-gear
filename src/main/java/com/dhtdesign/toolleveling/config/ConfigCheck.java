package com.dhtdesign.toolleveling.config;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.repair.RepairKitMaterials;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Writes a warning in the log for values that NeoForge accepts but that don't work, such as a misspelled item.
 * It only warns: the values stay as they are, and so does what they do.
 * New pair of lists (levels, and what each level gives)? Add it to check.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class ConfigCheck {

    /** What was already reported, so changing another value doesn't repeat it. */
    private static Set<String> reported = Set.of();

    private ConfigCheck() {}

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == ToolConfig.SPEC) report();
    }

    /** Also after /seasonedgear config set. */
    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == ToolConfig.SPEC) report();
    }

    @SubscribeEvent
    public static void onUnload(ModConfigEvent.Unloading event) {
        if (event.getConfig().getSpec() == ToolConfig.SPEC) forget();
    }

    private static synchronized void forget() {
        reported = Set.of();
    }

    // The file watcher has its own thread, so only one at a time.
    private static synchronized void report() {
        // A player on someone else's server gets its config too, but can't fix it.
        if (!ToolConfig.isLoaded() || ServerLifecycleHooks.getCurrentServer() == null) return;
        Set<String> warnings = check();
        for (String warning : warnings) {
            if (!reported.contains(warning)) ToolLeveling.LOGGER.warn("Seasoned Gear config: {}", warning);
        }
        reported = warnings;
    }

    private static Set<String> check() {
        Set<String> warnings = new LinkedHashSet<>();
        upgradeItem(warnings, ToolConfig.COPPER_UPGRADE_ITEM, ToolConfig.COPPER_UPGRADE_COUNT);
        upgradeItem(warnings, ToolConfig.IRON_UPGRADE_ITEM, ToolConfig.IRON_UPGRADE_COUNT);
        upgradeItem(warnings, ToolConfig.DIAMOND_UPGRADE_ITEM, ToolConfig.DIAMOND_UPGRADE_COUNT);
        upgradeItem(warnings, ToolConfig.NETHERITE_UPGRADE_ITEM, ToolConfig.NETHERITE_UPGRADE_COUNT);
        for (String entry : ToolConfig.REPAIR_KIT_MATERIALS.get()) repairMaterial(warnings, entry);

        int levels = ToolConfig.SALVAGE_LEVELS.get().size();
        int fragments = ToolConfig.SALVAGE_FRAGMENTS.get().size();
        if (levels != fragments) {
            warnings.add(name(ToolConfig.SALVAGE_LEVELS) + " has " + levels + " values and " + name(ToolConfig.SALVAGE_FRAGMENTS)
                    + " has " + fragments + ". They need the same number, and until then salvaging gives nothing.");
        }

        pair(warnings, ToolConfig.VEIN_MINER_LEVELS, ToolConfig.VEIN_MINER_SIZES);
        pair(warnings, ToolConfig.BARK_STRIPPER_LEVELS, ToolConfig.BARK_STRIPPER_SIZES);
        pair(warnings, ToolConfig.TIMBER_SAVER_LEVELS, ToolConfig.TIMBER_SAVER_CHANCE);
        pair(warnings, ToolConfig.SEED_COLLECTOR_LEVELS, ToolConfig.SEED_COLLECTOR_CHANCE);
        pair(warnings, ToolConfig.STONE_SAVER_LEVELS, ToolConfig.STONE_SAVER_CHANCE);
        pair(warnings, ToolConfig.PROSPECTOR_LEVELS, ToolConfig.PROSPECTOR_RADIUS);
        pair(warnings, ToolConfig.MINERAL_RECOVERY_LEVELS, ToolConfig.MINERAL_RECOVERY_CHANCE);
        pair(warnings, ToolConfig.DEEP_MINER_LEVELS, ToolConfig.DEEP_MINER_REDUCTION);
        pair(warnings, ToolConfig.SEED_SAVER_LEVELS, ToolConfig.SEED_SAVER_CHANCE);
        pair(warnings, ToolConfig.SOIL_KEEPER_LEVELS, ToolConfig.SOIL_KEEPER_CHANCE);
        pair(warnings, ToolConfig.WIDE_SWEEP_LEVELS, ToolConfig.WIDE_SWEEP_BLOCKS);
        pair(warnings, ToolConfig.EXECUTIONER_LEVELS, ToolConfig.EXECUTIONER_DAMAGE);
        pair(warnings, ToolConfig.EXTENDED_REACH_LEVELS, ToolConfig.EXTENDED_REACH_BLOCKS);
        pair(warnings, ToolConfig.IMPALE_LEVELS, ToolConfig.IMPALE_TARGETS);
        pair(warnings, ToolConfig.ARMOR_PIERCER_LEVELS, ToolConfig.ARMOR_PIERCER_SHARES);
        pair(warnings, ToolConfig.TIDAL_THRUST_LEVELS, ToolConfig.TIDAL_THRUST_SPEED);
        pair(warnings, ToolConfig.STORM_CHANNEL_LEVELS, ToolConfig.STORM_CHANNEL_DAMAGE);
        pair(warnings, ToolConfig.SWIFT_RETURN_LEVELS, ToolConfig.SWIFT_RETURN_REDUCTION);
        pair(warnings, ToolConfig.STEADY_AIM_LEVELS, ToolConfig.STEADY_AIM_REDUCTION);
        pair(warnings, ToolConfig.MOBILE_ARCHER_LEVELS, ToolConfig.MOBILE_ARCHER_SPEED);
        pair(warnings, ToolConfig.LONGSHOT_LEVELS, ToolConfig.LONGSHOT_DAMAGE);
        pair(warnings, ToolConfig.HUNTERS_MARK_LEVELS, ToolConfig.HUNTERS_MARK_SECONDS);
        pair(warnings, ToolConfig.QUICK_CAST_LEVELS, ToolConfig.QUICK_CAST_REDUCTION);
        pair(warnings, ToolConfig.BOUNTIFUL_CATCH_LEVELS, ToolConfig.BOUNTIFUL_CATCH_CHANCE);
        pair(warnings, ToolConfig.LURE_MASTER_LEVELS, ToolConfig.LURE_MASTER_BONUS);
        pair(warnings, ToolConfig.DEEP_ANGLER_LEVELS, ToolConfig.DEEP_ANGLER_DEPTH);
        pair(warnings, ToolConfig.DEEP_ANGLER_LEVELS, ToolConfig.DEEP_ANGLER_RETRIEVAL_SPEED);
        pair(warnings, ToolConfig.TREASURE_SENSE_LEVELS, ToolConfig.TREASURE_SENSE_BONUS);
        pair(warnings, ToolConfig.MASS_SHEARING_LEVELS, ToolConfig.MASS_SHEARING_SIZES);
        pair(warnings, ToolConfig.HEDGE_TRIMMER_LEVELS, ToolConfig.HEDGE_TRIMMER_SIZES);
        pair(warnings, ToolConfig.CAREFUL_EXCAVATION_LEVELS, ToolConfig.CAREFUL_EXCAVATION_CHANCE);
        pair(warnings, ToolConfig.ARCHAEOLOGISTS_EYE_LEVELS, ToolConfig.ARCHAEOLOGISTS_EYE_RANGES);
        pair(warnings, ToolConfig.HIDDEN_RELICS_LEVELS, ToolConfig.HIDDEN_RELICS_CHANCE);
        pair(warnings, ToolConfig.ARTIFACT_HUNTER_LEVELS, ToolConfig.ARTIFACT_HUNTER_BONUS);
        pair(warnings, ToolConfig.AREA_HARVEST_LEVELS, ToolConfig.AREA_HARVEST_SIZES);
        pair(warnings, ToolConfig.MASS_PLANTING_LEVELS, ToolConfig.MASS_PLANTING_SIZES);
        pair(warnings, ToolConfig.CULTIVATOR_LEVELS, ToolConfig.CULTIVATOR_SIZES);
        pair(warnings, ToolConfig.MASS_SHEARING_LEVELS, ToolConfig.MASS_SHEARING_RADII);
        pair(warnings, ToolConfig.ARMOR_HEALTH_LEVELS, ToolConfig.ARMOR_HEALTH_STEPS);
        return warnings;
    }

    private static String name(ModConfigSpec.ConfigValue<?> value) {
        return value.getPath().getLast();
    }

    private static boolean isItem(Identifier id) {
        return id != null && BuiltInRegistries.ITEM.containsKey(id) && BuiltInRegistries.ITEM.getValue(id) != Items.AIR;
    }

    private static void upgradeItem(Set<String> warnings, ModConfigSpec.ConfigValue<String> item, ModConfigSpec.IntValue count) {
        if (count.get() <= 0 || isItem(Identifier.tryParse(item.get()))) return; // 0 = free, the item doesn't matter
        warnings.add(name(item) + " is \"" + item.get() + "\", but there is no such item. Nobody can upgrade to that tier until you fix it.");
    }

    private static void repairMaterial(Set<String> warnings, String entry) {
        String start = name(ToolConfig.REPAIR_KIT_MATERIALS) + " has \"" + entry + "\", but ";
        String text = RepairKitMaterials.entryId(entry);
        Identifier id = text.isEmpty() ? null : Identifier.tryParse(text);
        if (id == null || !id.toString().equals(text)) {
            warnings.add(start + "it should look like minecraft:iron_ingot=100. This entry does nothing.");
            return;
        }
        // An item of a mod that isn't installed is no mistake: a modpack may have left the mod out.
        boolean installed = id.getNamespace().equals("minecraft") || ModList.get().isLoaded(id.getNamespace());
        if (!isItem(id) && installed) {
            warnings.add(start + "there is no such item. This entry does nothing.");
        } else if (!RepairKitMaterials.hasValidNumber(entry)) {
            warnings.add(start + "the part after = isn't a whole number from 0 to " + ToolConfig.MAX_REPAIR_KIT_CAPACITY
                    + ". Check this entry, it doesn't give what it says.");
        }
    }

    /** Values that belong together by their place in two lists. The rest of the longer list is never used. */
    private static void pair(Set<String> warnings, ModConfigSpec.ConfigValue<? extends List<?>> levels, ModConfigSpec.ConfigValue<? extends List<?>> values) {
        int first = levels.get().size();
        int second = values.get().size();
        if (first == second) return;
        warnings.add(name(levels) + " has " + first + " values and " + name(values) + " has " + second
                + ". They belong together, so only the first " + Math.min(first, second) + " of each are used.");
    }
}
