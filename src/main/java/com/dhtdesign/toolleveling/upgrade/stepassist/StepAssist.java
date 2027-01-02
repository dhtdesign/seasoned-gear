package com.dhtdesign.toolleveling.upgrade.stepassist;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * Step Assist card (any boots, also from other mods): walk straight up full blocks without jumping.
 * Uses Minecraft's own step height attribute, so it's smooth and works the same on client and server.
 * Switch it on/off with the Step Assist key (N by default) while wearing the boots; the setting is stored on them.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class StepAssist {

    /** The id of our step height bonus (StatsTooltip hides its text line, the icon shows it instead). */
    public static final Identifier MODIFIER_ID = ToolLeveling.id("step_assist");

    /** Every item Minecraft or a mod counts as boots. */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.FOOT_ARMOR);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.STEP_ASSIST.get());
    }

    /** Card installed, switched on and allowed by the config. */
    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.STEP_ASSIST.get(), false) && ToolConfig.STEP_ASSIST_ENABLED.get();
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!hasUpgrade(stack) || !ToolConfig.isLoaded() || !isOn(stack)) return;
        if (ToolProgression.isLevelingTool(stack) && ToolProgression.isBroken(stack)) return;
        // Normal step height is 0.6 blocks; raise it to stepHeight (1.0 = a full block).
        double extra = ToolConfig.STEP_HEIGHT.get() - Attributes.STEP_HEIGHT.value().getDefaultValue();
        if (extra <= 0) return;
        event.addModifier(Attributes.STEP_HEIGHT,
                new AttributeModifier(MODIFIER_ID, extra, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.FEET);
    }

    /** Called by the Step Assist key (see ToggleStepAssistPayload): turns it on/off on the worn boots. */
    public static void toggle(ServerPlayer player) {
        toggle(player, player.getItemBySlot(EquipmentSlot.FEET));
    }

    /** Called from the Tool Settings screen: the boots in your hand, or the worn ones when that hand is empty. */
    public static void toggleSetting(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        toggle(player, held.isEmpty() ? player.getItemBySlot(EquipmentSlot.FEET) : held);
    }

    private static void toggle(ServerPlayer player, ItemStack boots) {
        if (!ToolConfig.STEP_ASSIST_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Step Assist is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!hasUpgrade(boots)) {
            player.sendSystemMessage(Component.literal("Wear boots with the Step Assist Card (smithing table).")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !boots.getOrDefault(ModComponents.STEP_ASSIST.get(), false);
        boots.set(ModComponents.STEP_ASSIST.get(), nowOn);
        player.sendSystemMessage(Component.literal("Step Assist: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
