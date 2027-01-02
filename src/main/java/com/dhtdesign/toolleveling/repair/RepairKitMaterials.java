package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

/** Shared material lookup and config updates for repair kit charging and commands. */
public final class RepairKitMaterials {

    /** Storage block -> the item it is made of. A block gives 9 times that item's durability, so this follows the config. */
    private static final Map<String, String> STORAGE_BLOCKS = Map.of(
            "minecraft:copper_block", "minecraft:copper_ingot",
            "minecraft:waxed_copper_block", "minecraft:copper_ingot",
            "minecraft:iron_block", "minecraft:iron_ingot",
            "minecraft:gold_block", "minecraft:gold_ingot",
            "minecraft:emerald_block", "minecraft:emerald",
            "minecraft:diamond_block", "minecraft:diamond",
            "minecraft:netherite_block", "minecraft:netherite_ingot");
    private static final Map<String, String> FOUR_ITEM_BLOCKS = Map.of(
            "minecraft:quartz_block", "minecraft:quartz",
            "minecraft:amethyst_block", "minecraft:amethyst_shard");

    private RepairKitMaterials() {}

    /** Direct entries override automatic block values, including an explicit value of zero. */
    public static int durabilityFor(String id) {
        if (!ToolConfig.isLoaded()) return 0;
        return durabilityFor(id, ToolConfig.REPAIR_KIT_MATERIALS.get());
    }

    private static int durabilityFor(String id, List<? extends String> entries) {
        Identifier key = Identifier.tryParse(id);
        if (key == null || !isMaterial(key)) return 0;
        if (blacklisted(key)) return 0;
        int durability = configuredDurability(id, entries);
        if (durability >= 0) return durability;
        String madeOf = STORAGE_BLOCKS.get(id);
        if (madeOf != null) return durabilityFor(madeOf, entries) * 9;
        madeOf = FOUR_ITEM_BLOCKS.get(id);
        if (madeOf != null) return durabilityFor(madeOf, entries) * 4;
        int iron = Math.max(0, configuredDurability("minecraft:iron_ingot", entries));
        int fallback = Math.min(iron, ToolConfig.REPAIR_KIT_MODDED_INGOT_VALUE.get());
        var stack = BuiltInRegistries.ITEM.getValue(key).getDefaultInstance();
        if (tagged(stack, "toolleveling:repair_kit_materials")) return fallback;
        if ("minecraft".equals(key.getNamespace()) || !ToolConfig.REPAIR_KIT_ACCEPT_MODDED_INGOTS.get()) return 0;
        if (tagged(stack, "c:ingots")) return fallback;
        if (!ToolConfig.REPAIR_KIT_ACCEPT_MODDED_BLOCKS.get()) return 0;
        String ingot = com.dhtdesign.toolleveling.network.repair.RepairBlocksPayload.ingot(id);
        return ingot == null ? 0 : 9 * Math.min(iron, durabilityFor(ingot, entries));
    }

    public static boolean blacklisted(Identifier key) {
        return tagged(BuiltInRegistries.ITEM.getValue(key).getDefaultInstance(), "toolleveling:repair_kit_blacklist");
    }

    private static boolean tagged(net.minecraft.world.item.ItemStack stack, String id) {
        return stack.tags().anyMatch(tag -> tag.location().toString().equals(id));
    }

    /** The item ID in front of the =, or empty if there is none. */
    public static String entryId(String entry) {
        int split = entry.lastIndexOf('=');
        return split <= 0 ? "" : entry.substring(0, split).trim();
    }

    /** Whether the part after the = is a number that can be used as it is. */
    public static boolean hasValidNumber(String entry) {
        try {
            int durability = Integer.parseInt(entry.substring(entry.lastIndexOf('=') + 1).trim());
            return durability >= 0 && durability <= ToolConfig.MAX_REPAIR_KIT_CAPACITY;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Returns -1 if the item is not listed, or zero for a disabled/invalid value. */
    private static int configuredDurability(String id, List<? extends String> entries) {
        for (String entry : entries) {
            if (!entryId(entry).equals(id)) continue;
            try {
                return Mth.clamp(Integer.parseInt(entry.substring(entry.lastIndexOf('=') + 1).trim()),
                        0, ToolConfig.MAX_REPAIR_KIT_CAPACITY);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return -1;
    }

    /** Effective positive values, including the automatically calculated storage blocks. */
    public static Map<String, Integer> acceptedMaterials() {
        Map<String, Integer> materials = new TreeMap<>();
        if (!ToolConfig.isLoaded()) return materials;
        List<? extends String> entries = ToolConfig.REPAIR_KIT_MATERIALS.get();
        Set<String> ids = new TreeSet<>(STORAGE_BLOCKS.keySet());
        ids.addAll(FOUR_ITEM_BLOCKS.keySet());
        BuiltInRegistries.ITEM.keySet().forEach(key -> ids.add(key.toString()));
        for (String entry : entries) ids.add(entryId(entry));
        for (String id : ids) {
            Identifier key = Identifier.tryParse(id);
            if (key == null || !key.toString().equals(id) || !isMaterial(key)) continue;
            int durability = durabilityFor(id, entries);
            if (durability > 0) materials.put(id, durability);
        }
        return materials;
    }

    /** A registered item that can be used as a material in both charging methods. */
    public static boolean isMaterial(Identifier id) {
        var item = BuiltInRegistries.ITEM.getValue(id);
        return BuiltInRegistries.ITEM.containsKey(id)
                && item != Items.AIR && !(item instanceof RepairKitItem);
    }

    /** Removes duplicate entries for this ID while keeping all other custom entries intact. */
    public static void setValue(String id, int durability) {
        List<String> entries = new ArrayList<>(ToolConfig.REPAIR_KIT_MATERIALS.get());
        entries.removeIf(entry -> entryId(entry).equals(id));
        if (durability > 0 || durabilityFor(id, entries) > 0 || STORAGE_BLOCKS.containsKey(id) || FOUR_ITEM_BLOCKS.containsKey(id)) {
            // A removed automatic block needs an explicit zero so its formula cannot re-enable it.
            entries.add(id + "=" + durability);
        }
        ToolConfig.REPAIR_KIT_MATERIALS.set(entries);
        ToolConfig.SPEC.save();
    }

    public static void reset() {
        ToolConfig.REPAIR_KIT_MATERIALS.set(ToolConfig.REPAIR_KIT_MATERIALS.getDefault());
        ToolConfig.SPEC.save();
    }
}
