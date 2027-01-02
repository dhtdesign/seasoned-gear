package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Repair kit auto-repair. Only items whose durability left is at or below a threshold are repaired, as far as the
 * durability stored in the kit allows. For the normal kit that is repairKitThreshold (10%). The player sets up the
 * Advanced Repair Kit, see RepairKitSettings and smartRepair. There are two ways to carry a kit:
 * - Loose in your inventory: repairs worn armor, every repairKitInventoryCheckSeconds (30 s).
 * - In the accessory slot of the Tool Belt you use: repairs held items, worn armor and items in Curios slots, every
 *   repairKitCuriosCheckSeconds (30 s; the name is from when the kit had its own Curios slot). The advanced kit: every advancedRepairKitIntervalTicks (10 s).
 * Both also repair the tools inside that belt (toolBeltRepairStored). Broken items go first, then the ones that are low.
 * Other tools are repaired by hand (see RepairKitItem).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class RepairKitEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        int inventoryTicks = Math.max(1, ToolConfig.REPAIR_KIT_CHECK_SECONDS.get() * 20);
        if (player.tickCount % inventoryTicks == 0) {
            repairLowGear(player, findKits(player.getInventory(), false), wornArmor(player));
            for (ItemStack kit : findKits(player.getInventory(), true)) smartRepair(player, kit, false);
        }

        int beltTicks = Math.max(1, ToolConfig.REPAIR_KIT_CURIOS_CHECK_SECONDS.get() * 20);
        int advancedTicks = Math.max(1, ToolConfig.ADVANCED_REPAIR_KIT_INTERVAL_TICKS.get());
        boolean normalTurn = player.tickCount % beltTicks == 0;
        boolean advancedTurn = player.tickCount % advancedTicks == 0;
        if (normalTurn || advancedTurn) useKitInToolBelt(player, normalTurn, advancedTurn);
    }

    /** The kit in the accessory slot of the belt the player is using, if it is the turn of that kind of kit. */
    private static void useKitInToolBelt(ServerPlayer player, boolean normalTurn, boolean advancedTurn) {
        ItemStack belt = ToolBelts.active(player);
        if (belt.isEmpty()) return;
        CarriedKit carried = CarriedKit.inBelt(belt);
        ItemStack kit = carried.get(); // a copy, so it must be put back
        boolean advanced = RepairKitItem.isAdvanced(kit);
        if (!(advanced ? advancedTurn : normalTurn)) return;
        int stored = RepairKitItem.getStored(kit);
        if (!RepairKitItem.usable(kit)) return;
        int credit = RepairKitItem.credit(kit);

        if (advanced) {
            smartRepair(player, kit, true);
        } else {
            List<ItemStack> gear = new ArrayList<>(heldItems(player));
            gear.addAll(wornArmor(player));
            gear.addAll(curios(player));
            repairLowGear(player, List.of(kit), gear);
        }
        if (RepairKitItem.getStored(kit) != stored || RepairKitItem.credit(kit) != credit) carried.save(kit);
    }

    // ---------------- The Advanced Repair Kit ----------------

    /**
     * One round of automatic repairs with the player's own settings: first everything that is broken, then everything that
     * is at or below the threshold of its category. Both in the player's order. Only broken items may use the reserve.
     * A loose kit skips held items and Curios items, like the normal kit.
     */
    static void smartRepair(ServerPlayer player, ItemStack kit, boolean inToolBelt) {
        RepairKitSettings settings = RepairKitItem.settings(kit);
        int before = RepairKitItem.getStored(kit);
        if (!settings.auto() || !RepairKitItem.usable(kit)) return;
        for (boolean broken : new boolean[] {true, false}) {
            if (!broken && settings.mode() == RepairKitSettings.Mode.EMERGENCY) break;
            int reserve = broken ? 0 : settings.reserve();
            for (RepairKitSettings.Rule rule : settings.rules()) {
                if (rule.on()) repairCategory(player, kit, rule, settings, broken, reserve, inToolBelt);
            }
        }
        warn(player, kit, settings, before);
    }

    private static void repairCategory(ServerPlayer player, ItemStack kit, RepairKitSettings.Rule rule, RepairKitSettings settings,
                                       boolean broken, int reserve, boolean inToolBelt) {
        double threshold = rule.threshold() / 100.0;
        double target = switch (settings.mode()) {
            case FULL -> 1.0;
            case MAINTENANCE -> threshold + ToolConfig.ADVANCED_REPAIR_KIT_MAINTENANCE_INCREASE.get();
            case EMERGENCY -> ToolConfig.ADVANCED_REPAIR_KIT_EMERGENCY_TARGET.get();
        };
        // Returns true if it repaired something.
        Predicate<ItemStack> repair = item -> {
            if (!(broken ? ToolProgression.isBroken(item) : isLow(item, threshold))) return false;
            int restored = RepairKitItem.repairUpTo(item, kit, target, RepairKitItem.getStored(kit) - reserve);
            if (restored > 0 && settings.messages() == RepairKitSettings.Messages.ALL) {
                notifyPlayer(player, "repaired", ChatFormatting.GREEN, item.getHoverName(), RepairKitItem.number(restored));
            }
            return restored > 0;
        };
        switch (rule.category()) {
            case ARMOR -> {
                wornArmor(player).forEach(repair::test);
                if (inToolBelt) curios(player).forEach(repair::test);
            }
            case HELD -> {
                if (inToolBelt) heldItems(player).forEach(repair::test);
            }
            case TOOL_BELT -> {
                ItemStack belt = ToolBelts.active(player);
                if (belt.isEmpty() || !ToolConfig.TOOL_BELT_REPAIR_STORED.get()) return;
                for (int slot = 0; slot < ToolBeltData.MAX_SLOTS; slot++) {
                    ItemStack tool = ToolBeltItem.data(belt).get(slot); // a copy, so it must be put back
                    if (repair.test(tool)) ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withTool(slot, tool));
                }
            }
        }
    }

    /** Warns once when the kit drops below advancedRepairKitLowWarning (10%), when it reaches the reserve, and when it is empty. */
    private static void warn(ServerPlayer player, ItemStack kit, RepairKitSettings settings, int before) {
        if (settings.messages() == RepairKitSettings.Messages.OFF) return;
        int now = RepairKitItem.getStored(kit);
        if (now == before) return;
        if (now <= 0) {
            notifyPlayer(player, "empty", ChatFormatting.RED);
            return;
        }
        double warning = ToolConfig.ADVANCED_REPAIR_KIT_LOW_WARNING.get();
        double low = RepairKitItem.capacity(kit) * warning;
        if (before >= low && now < low) notifyPlayer(player, "low", ChatFormatting.YELLOW, Math.round(warning * 100));
        if (before > settings.reserve() && now <= settings.reserve()) notifyPlayer(player, "reserve", ChatFormatting.GOLD);
    }

    /** A chat message that starts with [Repair Kit]. The texts are toolleveling.repair_kit.notify.... */
    private static void notifyPlayer(ServerPlayer player, String key, ChatFormatting color, Object... values) {
        player.sendSystemMessage(Component.translatable("toolleveling.repair_kit.notify." + key, values).withStyle(color), false);
    }

    // ---------------- The player's gear ----------------

    private static List<ItemStack> heldItems(ServerPlayer player) {
        return List.of(player.getMainHandItem(), player.getOffhandItem());
    }

    private static List<ItemStack> curios(ServerPlayer player) {
        return ModCompat.curiosLoaded() ? CuriosCompat.findDamaged(player) : List.of();
    }

    private static List<ItemStack> wornArmor(ServerPlayer player) {
        return EquipmentSlot.VALUES.stream()
                .filter(slot -> slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                .map(player::getItemBySlot)
                .toList();
    }

    // ---------------- The normal Repair Kit ----------------

    /** Repairs this gear and the tools in the Tool Belt: first everything that is broken, then everything that is low. */
    private static void repairLowGear(ServerPlayer player, List<ItemStack> kits, List<ItemStack> gear) {
        if (kits.isEmpty()) return;
        for (boolean broken : new boolean[] {true, false}) {
            for (ItemStack item : gear) {
                if (needsRepair(item, broken) && repair(player, item, kits) && kitsAreEmpty(player, kits)) return;
            }
            if (ToolConfig.TOOL_BELT_REPAIR_STORED.get() && repairToolBelt(player, kits, broken)) return;
        }
    }

    /** The tools inside the active Tool Belt. Returns true if the kits are empty now. */
    private static boolean repairToolBelt(ServerPlayer player, List<ItemStack> kits, boolean broken) {
        ItemStack belt = ToolBelts.active(player);
        if (belt.isEmpty()) return false;
        for (int slot = 0; slot < ToolBeltData.MAX_SLOTS; slot++) {
            ItemStack tool = ToolBeltItem.data(belt).get(slot); // a copy, so it must be put back
            if (!needsRepair(tool, broken) || !repair(player, tool, kits)) continue;
            ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withTool(slot, tool));
            if (kitsAreEmpty(player, kits)) return true;
        }
        return false;
    }

    private static boolean needsRepair(ItemStack item, boolean broken) {
        return broken ? ToolProgression.isBroken(item) : isLow(item, ToolConfig.REPAIR_KIT_THRESHOLD.get());
    }

    /** True if the durability left is at or below this share. 0.10 = 10%. */
    private static boolean isLow(ItemStack gear, double threshold) {
        if (!gear.isDamageableItem() || !gear.isDamaged()) return false;
        int max = gear.getMaxDamage();
        return max - gear.getDamageValue() <= max * threshold;
    }

    private static boolean repair(ServerPlayer player, ItemStack gear, List<ItemStack> kits) {
        int repaired = RepairKitItem.repair(gear, kits);
        if (repaired <= 0) return false;
        tellRepaired(player, gear, repaired);
        return true;
    }

    private static void tellRepaired(ServerPlayer player, ItemStack gear, int repaired) {
        player.sendSystemMessage(Component.literal("Repair kit fixed ")
                .append(gear.getHoverName())
                .append(Component.literal(" (+" + repaired + " durability)"))
                .withStyle(ChatFormatting.AQUA), true);
    }

    private static boolean kitsAreEmpty(ServerPlayer player, List<ItemStack> kits) {
        if (kits.stream().anyMatch(RepairKitItem::usable)) return false;
        tellEmpty(player);
        return true;
    }

    private static void tellEmpty(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("Your repair kit is empty.").withStyle(ChatFormatting.YELLOW), true);
    }

    /** Loose kits that aren't empty: the normal ones, or the advanced ones. */
    private static List<ItemStack> findKits(Inventory inventory, boolean advanced) {
        List<ItemStack> kits = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!RepairKitItem.isAutomatic(stack) || RepairKitItem.isAdvanced(stack) != advanced) continue;
            if (RepairKitItem.usable(stack)) kits.add(stack);
        }
        return kits;
    }
}
