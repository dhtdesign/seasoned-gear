package com.dhtdesign.toolleveling.upgrade.soulbound;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.advancement.ModAdvancement;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Soulbound card (any gear, and any item that fits a Curios slot): the item stays with you when you die.
 *
 * How it works for the normal inventory (armor and offhand included):
 * 1. You die: we remember which slot each soulbound item was in.
 * 2. Minecraft drops everything: we take the soulbound items out of the drops and put them back in the dead
 *    player's slots. They are saved with the player, so leaving the game on the death screen is safe.
 * 3. You respawn: the items move to the same slots of the new player.
 *
 * Items in Curios slots are kept by Curios itself (see CuriosCompat.registerSoulbound).
 * Curse of Vanishing still wins: a cursed item is destroyed, soulbound or not.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Soulbound {

    /** Player ID -> the slot each soulbound item was in when they died. Only used between steps 1 and 2. */
    private static final Map<UUID, Map<ItemStack, Integer>> SLOTS_AT_DEATH = new HashMap<>();

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.SOULBOUND.get());
    }

    /** True if this item must stay with the player when they die. */
    public static boolean staysOnDeath(ItemStack stack) {
        return hasUpgrade(stack) && ToolConfig.SOULBOUND_ENABLED.get()
                && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP); // Curse of Vanishing
    }

    /** Which items the card fits on: tools, weapons, armor, anything with durability, the Utility Toolkit, the accessories of the Tool Belt, and Curios items of any mod. */
    public static boolean fits(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (isCurio(stack) || UtilityToolkitItem.isToolkit(stack) || ToolBeltItem.isKitOrBasket(stack)) return true;
        if (stack.getMaxStackSize() > 1) return false;
        if (stack.has(DataComponents.MAX_DAMAGE) || stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON)) return true;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    /** Curios decides what fits its slots with item tags named curios:back, curios:ring and so on. */
    private static boolean isCurio(ItemStack stack) {
        return stack.tags().anyMatch(tag -> tag.location().getNamespace().equals("curios"));
    }

    // Step 1. Lowest priority: another mod may still cancel the death before us.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Map<ItemStack, Integer> slots = new IdentityHashMap<>(); // looks for the exact same item, not an equal one
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (staysOnDeath(stack)) slots.put(stack, slot);
        }
        SLOTS_AT_DEATH.put(player.getUUID(), slots);
    }

    // Step 2. Highest priority: take our items out before a gravestone mod or another player's Magnet gets them.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Map<ItemStack, Integer> slots = SLOTS_AT_DEATH.remove(player.getUUID());
        if (slots == null) return;

        Inventory inventory = player.getInventory();
        Iterator<ItemEntity> drops = event.getDrops().iterator();
        while (drops.hasNext()) {
            ItemStack stack = drops.next().getItem();
            Integer slot = slots.get(stack);
            if (slot == null || !inventory.getItem(slot).isEmpty()) continue;
            inventory.setItem(slot, stack);
            drops.remove();
        }
    }

    // Step 3. With the keepInventory game rule on, Minecraft already moved everything and the slots are full.
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return; // coming back from the End: nothing was lost
        Inventory from = event.getOriginal().getInventory();
        Inventory to = event.getEntity().getInventory();
        for (int slot = 0; slot < from.getContainerSize(); slot++) {
            ItemStack stack = from.getItem(slot);
            if (hasUpgrade(stack) && to.getItem(slot).isEmpty()) {
                to.setItem(slot, stack.copy());
                if (event.getEntity() instanceof ServerPlayer player) ModAdvancement.NEVER_LETTING_GO.award(player);
            }
        }
    }

    /** Tooltip line on the card itself: it can also be found, so say where to look. */
    public static Component cardHint() {
        return Component.literal("Crafted, or found in Ancient City chests").withStyle(ChatFormatting.DARK_AQUA);
    }
}
