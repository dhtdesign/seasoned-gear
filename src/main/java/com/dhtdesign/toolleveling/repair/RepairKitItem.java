package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The repair kit. It stores repair points (toolleveling:repair_points), shown as a bar under the item.
 * - Charge it in a crafting grid: kit + ingots/gems (RepairKitChargeRecipe). Points per item: repairKitPoints in the config.
 *   Their storage blocks work too and give 9 times the points (STORAGE_BLOCKS).
 * - Tools (any damaged item): pick up the kit and right-click it onto the item in your inventory, or pick up the
 *   item and right-click it onto the kit. Repairs as much as the points allow.
 * - Armor: while the kit is anywhere in your inventory, worn armor that gets low is repaired (RepairKitEvents).
 * - With Curios: a kit in the belt slot also auto-repairs held tools that get low.
 *
 * The Crude Repair Kit is the same item class with crude = true: it holds fewer points (crudeRepairKitMaxPoints, 100)
 * and only works by hand. RepairKitEvents and CuriosCompat look for the normal kit only, and the crude kit is not in
 * the Curios belt tag, so it never repairs anything by itself.
 */
public class RepairKitItem extends Item {

    /** Storage block -> the item it is made of. A block gives 9 times that item's points, so this follows the config. */
    private static final Map<String, String> STORAGE_BLOCKS = Map.of(
            "minecraft:copper_block", "minecraft:copper_ingot",
            "minecraft:waxed_copper_block", "minecraft:copper_ingot",
            "minecraft:iron_block", "minecraft:iron_ingot",
            "minecraft:gold_block", "minecraft:gold_ingot",
            "minecraft:emerald_block", "minecraft:emerald",
            "minecraft:diamond_block", "minecraft:diamond",
            "minecraft:netherite_block", "minecraft:netherite_ingot");
    private static final int ITEMS_PER_BLOCK = 9;

    private final boolean crude;

    public RepairKitItem(Properties properties, boolean crude) {
        super(properties);
        this.crude = crude;
    }

    /** True for the Crude Repair Kit. */
    public static boolean isCrude(ItemStack kit) {
        return kit.getItem() instanceof RepairKitItem item && item.crude;
    }

    // ---------------- Points ----------------

    public static int getPoints(ItemStack kit) {
        return kit.getOrDefault(ModComponents.REPAIR_POINTS.get(), 0);
    }

    public static void setPoints(ItemStack kit, int points) {
        kit.set(ModComponents.REPAIR_POINTS.get(), Mth.clamp(points, 0, maxPoints(kit)));
    }

    /** Most points this kit can hold: 1000 for the normal kit, 100 for the crude one (both in the config). */
    public static int maxPoints(ItemStack kit) {
        if (isCrude(kit)) return ToolConfig.isLoaded() ? ToolConfig.CRUDE_REPAIR_KIT_MAX_POINTS.get() : 100;
        return ToolConfig.isLoaded() ? ToolConfig.REPAIR_KIT_MAX_POINTS.get() : 1000;
    }

    /**
     * Repair points one item gives when charging (0 = can't be used). Storage blocks give 9 times their item's points,
     * unless the block has its own entry in the repairKitPoints list.
     */
    public static int pointsFor(ItemStack stack) {
        if (stack.isEmpty() || !ToolConfig.isLoaded()) return 0;
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String id = key.toString();
        int points = configuredPoints(id);
        if (points >= 0) return points;
        String madeOf = STORAGE_BLOCKS.get(id);
        return madeOf == null ? 0 : Math.max(0, configuredPoints(madeOf)) * ITEMS_PER_BLOCK;
    }

    /** Looks an item ID up in the repairKitPoints list, e.g. "minecraft:diamond=8". Returns -1 if it isn't listed. */
    private static int configuredPoints(String id) {
        for (String entry : ToolConfig.REPAIR_KIT_POINTS.get()) {
            int split = entry.lastIndexOf('=');
            if (split <= 0) continue;
            if (!entry.substring(0, split).trim().equals(id)) continue;
            try {
                return Math.max(0, Integer.parseInt(entry.substring(split + 1).trim()));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return -1;
    }

    /** Repairs as much of the item's damage as the kits can pay for. Returns the durability restored. */
    public static int repair(ItemStack gear, List<ItemStack> kits) {
        if (!gear.isDamageableItem() || !gear.isDamaged()) return 0;
        int perPoint = ToolConfig.isLoaded() ? ToolConfig.REPAIR_KIT_DURABILITY_PER_POINT.get() : 25;
        int damage = gear.getDamageValue();
        int pointsNeeded = (damage + perPoint - 1) / perPoint; // round up so the item ends fully repaired
        int pointsPaid = 0;
        for (ItemStack kit : kits) {
            if (pointsPaid >= pointsNeeded) break;
            int take = Math.min(getPoints(kit), pointsNeeded - pointsPaid);
            setPoints(kit, getPoints(kit) - take);
            pointsPaid += take;
        }
        int restored = Math.min(damage, pointsPaid * perPoint);
        gear.setDamageValue(damage - restored);
        return restored;
    }

    // ---------------- Manual repair in the inventory ----------------

    /** Holding the kit on the cursor and right-clicking an item in a slot repairs that item. */
    @Override
    public boolean overrideStackedOnOther(ItemStack kit, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        return manualRepair(kit, slot.getItem(), player);
    }

    /** Holding an item on the cursor and right-clicking the kit repairs the held item. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack kit, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY) return false;
        return manualRepair(kit, other, player);
    }

    private static boolean manualRepair(ItemStack kit, ItemStack gear, Player player) {
        if (gear.isEmpty() || !gear.isDamageableItem() || !gear.isDamaged() || getPoints(kit) <= 0) return false;
        if (repair(gear, List.of(kit)) > 0) {
            player.playSound(SoundEvents.ANVIL_USE, 0.4f, 1.4f);
        }
        return true;
    }

    // ---------------- Bar under the item ----------------

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * Math.min(1f, getPoints(stack) / (float) maxPoints(stack)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55CCFF; // light blue, so it doesn't look like durability
    }

    // ---------------- Tooltip ----------------

    /**
     * The kit's tooltip lines. Called from ClientEvents (ItemTooltipEvent) instead of overriding
     * Item.appendHoverText, which Minecraft marks as deprecated.
     */
    public static void addTooltip(ItemStack stack, Consumer<Component> tooltip) {
        tooltip.accept(Component.literal("Repair points: " + getPoints(stack) + " / " + maxPoints(stack))
                .withStyle(ChatFormatting.AQUA));
        if (isCrude(stack)) {
            tooltip.accept(Component.literal("Right-click it onto tools or armor in your inventory")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.literal("Manual use only, no auto-repair")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.literal("Charge: craft with ingots, gems or their blocks")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.accept(Component.literal("Only takes what fits, so no points are lost")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        int percent = ToolConfig.isLoaded() ? (int) Math.round(ToolConfig.REPAIR_KIT_THRESHOLD.get() * 100) : 10;
        tooltip.accept(Component.literal("Auto-repairs worn armor at " + percent + "% durability")
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal("Tools: right-click the kit onto them in your inventory")
                .withStyle(ChatFormatting.GRAY));
        if (com.dhtdesign.toolleveling.compat.ModCompat.curiosLoaded()) {
            tooltip.accept(Component.literal("In a Curios belt slot it also repairs held tools")
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.literal("Charge: craft with ingots, gems or their blocks")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.literal("Only takes what fits, so no points are lost")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
