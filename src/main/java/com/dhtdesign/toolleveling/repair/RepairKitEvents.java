package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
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
 * Repair kit auto-repair (armor only): every repairKitCheckSeconds (20 s), if a charged kit is anywhere in your
 * inventory, every worn armor piece whose durability left is at or below repairKitThreshold (10%) is repaired as far
 * as the kit's points allow. Tools are repaired by hand instead (see RepairKitItem).
 * Curios (optional): a kit in a Curios slot also repairs held tools, every repairKitCuriosCheckSeconds (30 s),
 * again only items at or below the threshold.
 * Tool Belt (toolBeltRepairStored): both also repair the tools inside your Tool Belt, with the points that are left.
 * Order: held items, worn armor, broken tools in the belt, low tools in the belt.
 */
@EventBusSubscriber(modid = "toolleveling")
public class RepairKitEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        // Kits in the normal inventory: worn armor only.
        int inventoryTicks = Math.max(1, ToolConfig.REPAIR_KIT_CHECK_SECONDS.get() * 20);
        if (player.tickCount % inventoryTicks == 0) {
            repairLowGear(player, findChargedKits(player.getInventory()), false);
        }

        // Kits in a Curios slot (only if Curios is installed): worn armor and held tools.
        int curiosTicks = Math.max(1, ToolConfig.REPAIR_KIT_CURIOS_CHECK_SECONDS.get() * 20);
        if (player.tickCount % curiosTicks == 0 && ModCompat.curiosLoaded()) {
            repairLowGear(player, CuriosCompat.findChargedKits(player), true);
        }
    }

    /** Repairs every worn (and, if includeHands, held) item at or below the threshold, using the given kits. */
    private static void repairLowGear(ServerPlayer player, List<ItemStack> kits, boolean includeHands) {
        if (kits.isEmpty()) return;
        // The game lists the hands first, then the armor.
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            boolean armor = slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
            boolean hand = slot.getType() == EquipmentSlot.Type.HAND;
            if (!armor && !(hand && includeHands)) continue;
            ItemStack gear = player.getItemBySlot(slot);
            if (!isLow(gear)) continue;
            repair(player, gear, kits);
            if (kitsAreEmpty(player, kits)) return;
        }
        if (ToolConfig.TOOL_BELT_REPAIR_STORED.get()) repairToolBelt(player, kits);
    }

    /** The tools inside the active Tool Belt: broken ones first, then the ones that are low. */
    private static void repairToolBelt(ServerPlayer player, List<ItemStack> kits) {
        ItemStack belt = ToolBelts.active(player);
        if (belt.isEmpty()) return;
        for (boolean broken : new boolean[] {true, false}) {
            for (int slot = 0; slot < ToolBeltData.MAX_SLOTS; slot++) {
                ItemStack tool = ToolBeltItem.data(belt).get(slot); // a copy, so it must be put back
                if (broken ? !ToolProgression.isBroken(tool) : !isLow(tool)) continue;
                if (!repair(player, tool, kits)) continue;
                ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withTool(slot, tool));
                if (kitsAreEmpty(player, kits)) return;
            }
        }
    }

    /** True if the durability left is at or below repairKitThreshold (10%). */
    private static boolean isLow(ItemStack gear) {
        if (!gear.isDamageableItem() || !gear.isDamaged()) return false;
        int max = gear.getMaxDamage();
        return max - gear.getDamageValue() <= max * ToolConfig.REPAIR_KIT_THRESHOLD.get();
    }

    private static boolean repair(ServerPlayer player, ItemStack gear, List<ItemStack> kits) {
        int repaired = RepairKitItem.repair(gear, kits);
        if (repaired <= 0) return false;
        player.sendSystemMessage(Component.literal("Repair kit fixed ")
                .append(gear.getHoverName())
                .append(Component.literal(" (+" + repaired + " durability)"))
                .withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    private static boolean kitsAreEmpty(ServerPlayer player, List<ItemStack> kits) {
        if (kits.stream().anyMatch(kit -> RepairKitItem.getPoints(kit) > 0)) return false;
        player.sendSystemMessage(Component.literal("Your repair kit is empty.").withStyle(ChatFormatting.YELLOW), true);
        return true;
    }

    private static List<ItemStack> findChargedKits(Inventory inventory) {
        List<ItemStack> kits = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ModItems.REPAIR_KIT.get()) && RepairKitItem.getPoints(stack) > 0) kits.add(stack);
        }
        return kits;
    }
}
