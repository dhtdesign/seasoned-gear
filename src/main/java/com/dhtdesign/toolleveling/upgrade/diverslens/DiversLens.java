package com.dhtdesign.toolleveling.upgrade.diverslens;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Diver's Lens (an upgrade card for any helmet, also from other mods): no fog underwater. The fog itself is changed in
 * client/helmet/DiversLensClient, so only the wearer sees it. Switched on and off in Gear Settings; the setting is stored on the helmet.
 */
public class DiversLens {

    /** What the card does. Used under Ctrl and in Gear Settings. */
    public static final String TEXT = "removes the fog underwater";

    /** Every item Minecraft or a mod counts as a helmet. */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.HEAD_ARMOR);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.DIVERS_LENS.get());
    }

    /** Card installed, switched on and allowed by the config. */
    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.DIVERS_LENS.get(), false) && ToolConfig.DIVERS_LENS_ENABLED.get();
    }

    /** Is the player wearing a helmet with the lens, not broken and switched on? */
    public static boolean isActive(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.HEAD);
        return hasUpgrade(worn) && ToolConfig.isLoaded() && isOn(worn)
                && !(ToolProgression.isLevelingTool(worn) && ToolProgression.isBroken(worn));
    }

    /** Called from Gear Settings: the helmet in your hand, or the worn one when that hand is empty. */
    public static void toggleSetting(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        ItemStack helmet = held.isEmpty() ? player.getItemBySlot(EquipmentSlot.HEAD) : held;
        if (!hasUpgrade(helmet) || !ToolConfig.DIVERS_LENS_ENABLED.get()) return; // Gear Settings shows it as locked
        boolean nowOn = !helmet.getOrDefault(ModComponents.DIVERS_LENS.get(), false);
        helmet.set(ModComponents.DIVERS_LENS.get(), nowOn);
        player.sendSystemMessage(Component.literal("Diver's Lens: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
