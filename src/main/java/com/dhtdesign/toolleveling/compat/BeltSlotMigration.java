package com.dhtdesign.toolleveling.compat;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * The Repair Kit and the Picnic Basket used to be worn in Curios belt slots. Those slots are gone, the items now go in the
 * Tool Belt. This gives items that are still in there back to the player when they join.
 *
 * Curios has its own code for items whose slot is gone, but in version 17.0.2 that isn't safe: it opens a NeoForge
 * transaction and never closes it. The next item then crashes the game, and with a full inventory the item is lost.
 * So we take the items out first: Curios loads a player's slots in OnDatapackSyncEvent, and we listen with a higher priority.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class BeltSlotMigration {

    /** What each joining player got back, between the two events below. Both happen in the same tick. */
    private record Returned(List<Component> names, List<ItemStack> noRoom) {
    }

    private static final Map<UUID, Returned> RETURNED = new HashMap<>();

    /** Step 1: take the items out of the slots and put them in the inventory. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeCurios(OnDatapackSyncEvent event) {
        ServerPlayer player = event.getPlayer(); // null when /reload is used: nothing to do then
        if (player == null || !ModCompat.curiosLoaded()) return;
        List<ItemStack> items = CuriosCompat.takeFromOldBeltSlots(player);
        if (items.isEmpty()) return;

        Returned returned = new Returned(new ArrayList<>(), new ArrayList<>());
        for (ItemStack item : items) {
            returned.names.add(item.getHoverName());
            // Not without a free slot: in Creative, Minecraft then deletes the item. And a player on the death screen loses
            // their inventory when they respawn, so those items go on the ground too.
            if (player.isAlive() && player.getInventory().getFreeSlot() >= 0) player.getInventory().add(item);
            if (!item.isEmpty()) returned.noRoom.add(item);
        }
        RETURNED.put(player.getUUID(), returned);
    }

    /** Step 2: the player is in the world now. Drop what didn't fit, and tell them. */
    @SubscribeEvent
    public static void onJoined(PlayerEvent.PlayerLoggedInEvent event) {
        Returned returned = RETURNED.remove(event.getEntity().getUUID());
        if (returned == null || !(event.getEntity() instanceof ServerPlayer player)) return;
        for (ItemStack item : returned.noRoom) {
            ItemEntity dropped = player.drop(item, false, Prediction.SERVER_ONLY);
            if (dropped != null) dropped.setUnlimitedLifetime();
        }
        for (Component name : returned.names) {
            player.sendSystemMessage(Component.translatable("toolleveling.tool_belt.message.returned", name)
                    .withStyle(ChatFormatting.YELLOW));
        }
        if (!returned.noRoom.isEmpty()) {
            player.sendSystemMessage(Component.translatable("toolleveling.tool_belt.message.returned_dropped")
                    .withStyle(ChatFormatting.YELLOW));
        }
    }
}
