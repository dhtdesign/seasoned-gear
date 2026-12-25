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
 * Repair kit auto-repair. Only items whose durability left is at or below repairKitThreshold (10%) are repaired, as far
 * as the kit's points allow. There are two ways to carry a kit:
 * - Loose in your inventory: repairs worn armor, every repairKitCheckSeconds (20 s).
 * - In the accessory slot of the Tool Belt you use: repairs held items, worn armor and items in Curios slots, every
 *   repairKitCuriosCheckSeconds (30 s; the name is from when the kit had its own Curios slot).
 * Both also repair the tools inside that belt (toolBeltRepairStored). Broken items go first, then the ones that are low.
 * Other tools are repaired by hand (see RepairKitItem).
 */
@EventBusSubscriber(modid = "toolleveling")
public class RepairKitEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        int inventoryTicks = Math.max(1, ToolConfig.REPAIR_KIT_CHECK_SECONDS.get() * 20);
        if (player.tickCount % inventoryTicks == 0) {
            repairLowGear(player, findChargedKits(player.getInventory()), wornArmor(player));
        }

        int beltTicks = Math.max(1, ToolConfig.REPAIR_KIT_CURIOS_CHECK_SECONDS.get() * 20);
        if (player.tickCount % beltTicks == 0) useKitInToolBelt(player);
    }

    /** The kit in the accessory slot of the belt the player is using. */
    private static void useKitInToolBelt(ServerPlayer player) {
        ItemStack belt = ToolBelts.active(player);
        if (belt.isEmpty()) return;
        ItemStack kit = ToolBeltItem.data(belt).accessory(ToolBeltData.REPAIR_KIT); // a copy, so it must be put back
        int points = RepairKitItem.getPoints(kit);
        if (points <= 0) return;

        List<ItemStack> gear = new ArrayList<>(List.of(player.getMainHandItem(), player.getOffhandItem()));
        gear.addAll(wornArmor(player));
        if (ModCompat.curiosLoaded()) gear.addAll(CuriosCompat.findDamaged(player));
        repairLowGear(player, List.of(kit), gear);
        if (RepairKitItem.getPoints(kit) != points) {
            ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withAccessory(ToolBeltData.REPAIR_KIT, kit));
        }
    }

    private static List<ItemStack> wornArmor(ServerPlayer player) {
        return EquipmentSlot.VALUES.stream()
                .filter(slot -> slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                .map(player::getItemBySlot)
                .toList();
    }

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
        return broken ? ToolProgression.isBroken(item) : isLow(item);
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
