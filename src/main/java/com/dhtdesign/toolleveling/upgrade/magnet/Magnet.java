package com.dhtdesign.toolleveling.upgrade.magnet;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Magnet card (any pickaxe, axe, shovel, hoe, shears or sword). While it's on:
 * - blocks you break with the tool put their drops straight into your inventory, and their XP straight into you
 *   (this includes extra blocks from Vein Miner, 3x3 Mining, Lumberjack and Hedge Trimmer);
 * - mobs you kill with the tool (sword) do the same with their item drops.
 * - leveling shears do the same with wool, mushrooms and honeycomb (see ShearsEvents).
 * The Void Filter card also starts from the two events here, so it always goes first (see VoidFilter).
 * Anything that doesn't fit drops on the ground as normal. Switch it on/off in Tool Settings.
 */
@EventBusSubscriber(modid = "toolleveling")
public class Magnet {

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.MAGNET.get());
    }

    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.MAGNET.get(), false) && ToolConfig.MAGNET_ENABLED.get();
    }

    // Lowest priority: runs after our own XP counting (which reads the drops) and after other mods changed the drops.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.isCanceled() || !(event.getBreaker() instanceof ServerPlayer player)) return;
        VoidFilter.filterBlockDrops(player, event); // unwanted items must be gone before we pick up the rest
        if (!isOn(event.getTool())) return;
        collect(player, event.getDrops());
        int xp = event.getDroppedExperience();
        if (xp > 0) {
            // Orbs right on the player: picked up at once, and Mending gets its share like always.
            ExperienceOrb.award(player.level(), player.position(), xp);
            event.setDroppedExperience(0);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobDrops(LivingDropsEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        VoidFilter.filterMobDrops(event); // unwanted items must be gone before we pick up the rest
        if (!isOn(player.getMainHandItem())) return;
        collect(player, event.getDrops());
    }

    /** Moves each drop into the inventory; whatever doesn't fit stays in the list and drops normally. */
    private static void collect(ServerPlayer player, Collection<ItemEntity> drops) {
        Iterator<ItemEntity> it = drops.iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next().getItem();
            pickUp(player, stack);
            if (stack.isEmpty()) it.remove();
        }
    }

    /** Puts one stack into the inventory. The stack shrinks by what fit. */
    private static void pickUp(ServerPlayer player, ItemStack stack) {
        QuiverEvents.store(player, stack); // arrows go into a quiver first
        if (!stack.isEmpty()) player.getInventory().add(stack);
    }

    /** For drops that are not in the world yet (wool, honeycomb): both cards, in the right order. Returns what still has to drop. */
    public static List<ItemStack> collectItems(ServerPlayer player, ItemStack tool, List<ItemStack> drops) {
        List<ItemStack> wanted = VoidFilter.withoutSelected(tool, drops); // unwanted items must be gone before we pick up the rest
        if (!isOn(tool)) return wanted;
        for (ItemStack stack : wanted) pickUp(player, stack);
        return wanted.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload). */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) return;
        if (!ToolConfig.MAGNET_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Magnet is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !stack.getOrDefault(ModComponents.MAGNET.get(), false);
        stack.set(ModComponents.MAGNET.get(), nowOn);
        player.sendSystemMessage(Component.literal("Magnet: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
