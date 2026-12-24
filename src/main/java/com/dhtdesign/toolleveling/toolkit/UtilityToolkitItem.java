package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Utility Toolkit: opens the windows of up to 8 vanilla workstations without placing a block.
 * - Right-click opens the selected workstation: ToolkitMenus.
 * - Sneak + right-click opens the selection window: client/toolkit/UtilityToolkitScreen.
 * - Scrolling over it in the inventory selects the next one: client/toolkit/UtilityToolkitClient.
 * New workstations are installed in a smithing table: UpgradeCards.
 */
public class UtilityToolkitItem extends Item {

    public UtilityToolkitItem(Properties properties) {
        super(properties);
    }

    public static boolean isToolkit(ItemStack stack) {
        return stack.getItem() instanceof UtilityToolkitItem;
    }

    public static ToolkitData data(ItemStack toolkit) {
        return toolkit.getOrDefault(ModComponents.UTILITY_TOOLKIT.get(), ToolkitData.EMPTY);
    }

    public static void setData(ItemStack toolkit, ToolkitData data) {
        toolkit.set(ModComponents.UTILITY_TOOLKIT.get(), data);
    }

    /** True if this workstation is installed and not turned off in the config. */
    public static boolean canUse(ItemStack toolkit, Workstation station) {
        return isToolkit(toolkit) && data(toolkit).has(station) && station.isEnabled();
    }

    /** Every workstation the player can choose right now. */
    public static List<Workstation> usable(ItemStack toolkit) {
        return Arrays.stream(Workstation.values()).filter(station -> canUse(toolkit, station)).toList();
    }

    /** The workstation right-click opens. The Crafting Table, if the chosen one was turned off in the config. */
    public static Workstation selected(ItemStack toolkit) {
        Workstation selected = data(toolkit).selected();
        return canUse(toolkit, selected) ? selected : Workstation.CRAFTING_TABLE;
    }

    /** Selects a workstation. Does nothing if the Toolkit doesn't have it. Used on both sides. */
    public static void select(ItemStack toolkit, Workstation station) {
        if (canUse(toolkit, station)) setData(toolkit, data(toolkit).withSelected(station));
    }

    // ---------------- Installing (smithing table) ----------------

    public static void install(ItemStack toolkit, Workstation station) {
        setData(toolkit, data(toolkit).withInstalled(station));
    }

    // ---------------- Using it ----------------

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!Workstation.CRAFTING_TABLE.isEnabled()) { // the whole Toolkit is turned off
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("toolleveling.utility_toolkit.turned_off")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResult.FAIL;
        }
        // Sneaking: the player's own game opens the selection window (client/toolkit/UtilityToolkitClient).
        if (!player.isSecondaryUseActive() && player instanceof ServerPlayer serverPlayer) {
            ToolkitMenus.open(serverPlayer, player.getItemInHand(hand));
        }
        return InteractionResult.SUCCESS;
    }

    /** "Utility Toolkit (Loom)". A name from an anvil replaces all of it, like on every item. */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("toolleveling.utility_toolkit.name", super.getName(stack), selected(stack).displayName());
    }

    /** Selecting another workstation must not play the "new item in hand" animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
