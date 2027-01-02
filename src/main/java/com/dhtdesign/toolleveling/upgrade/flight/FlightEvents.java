package com.dhtdesign.toolleveling.upgrade.flight;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Elytra Flight card on chestplates. Minecraft does the flying itself (the chestplate gets the "glider" component,
 * like an elytra): jump while falling to glide, fireworks boost, and it uses durability while gliding.
 * Switched off in Tool Settings, the glider component is taken off and FLIGHT_OFF remembers that the card is there.
 * This class also stops the flight when:
 * - the server turned the perk off (flightEnabled), or
 * - a leveling chestplate is about to reach its broken point, so gliding never destroys it.
 *
 * Creative Flight card: goes on a chestplate that already has Elytra Flight, and adds a choice between the two ways to fly.
 * CREATIVE_FLIGHT remembers the choice. In creative mode the glider component is off, so double-tapping jump never starts a glide,
 * and the chestplate has NeoForge's creative_flight attribute, which does the flying. It costs no durability.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class FlightEvents {

    /** The id of the creative flight attribute (StatsTooltip hides its text line, the Ctrl text explains it). */
    public static final Identifier CREATIVE_FLIGHT_ID = ToolLeveling.id("creative_flight");

    /** Has the Elytra Flight card, switched on or off. */
    public static boolean hasFlight(ItemStack stack) {
        return glides(stack) || stack.has(ModComponents.FLIGHT_OFF.get()) || hasCreativeFlight(stack);
    }

    /** Has the card and it is switched on, whichever way of flying is chosen. */
    public static boolean isOn(ItemStack stack) {
        return hasFlight(stack) && !stack.has(ModComponents.FLIGHT_OFF.get());
    }

    /** Has the Creative Flight card too. */
    public static boolean hasCreativeFlight(ItemStack stack) {
        return stack.has(ModComponents.CREATIVE_FLIGHT.get());
    }

    /** Has the Creative Flight card, and creative flight is chosen instead of the elytra. */
    public static boolean isCreativeMode(ItemStack stack) {
        return stack.getOrDefault(ModComponents.CREATIVE_FLIGHT.get(), false);
    }

    /** Flies like an elytra right now. */
    private static boolean glides(ItemStack stack) {
        return stack.has(DataComponents.GLIDER) && !stack.is(Items.ELYTRA);
    }

    /** Puts the Creative Flight card on: flight is switched on, in creative mode. */
    public static void installCreativeFlight(ItemStack stack) {
        stack.set(ModComponents.CREATIVE_FLIGHT.get(), true);
        setOn(stack, true);
    }

    /** The Card Station takes the Elytra Flight card off. */
    public static void takeOffFlight(ItemStack stack) {
        stack.remove(DataComponents.GLIDER);
        stack.remove(ModComponents.FLIGHT_OFF.get());
    }

    /** The Card Station takes the Creative Flight card off. Elytra Flight stays, switched on or off like before. */
    public static void takeOffCreativeFlight(ItemStack stack) {
        boolean on = isOn(stack);
        stack.remove(ModComponents.CREATIVE_FLIGHT.get());
        setOn(stack, on);
    }

    /** Switches flight on or off. The glider component is only there while the elytra way is on. */
    private static void setOn(ItemStack stack, boolean on) {
        if (on) stack.remove(ModComponents.FLIGHT_OFF.get());
        else stack.set(ModComponents.FLIGHT_OFF.get(), Unit.INSTANCE);
        if (on && !isCreativeMode(stack)) stack.set(DataComponents.GLIDER, Unit.INSTANCE);
        else stack.remove(DataComponents.GLIDER);
    }

    /** Can the player choose? With creative flight turned off on the server you can still go back to the elytra. */
    public static boolean canSwitchMode(ItemStack stack) {
        return hasCreativeFlight(stack) && ToolConfig.FLIGHT_ENABLED.get()
                && (ToolConfig.CREATIVE_FLIGHT_ENABLED.get() || isCreativeMode(stack));
    }

    /** Called from the Tool Settings screen: elytra or creative flight. */
    public static void toggleMode(ServerPlayer player) {
        ItemStack stack = ChestplatePerk.settingsItem(player);
        if (!canSwitchMode(stack)) return;
        boolean on = isOn(stack);
        boolean creative = !isCreativeMode(stack);
        stack.set(ModComponents.CREATIVE_FLIGHT.get(), creative);
        setOn(stack, on);
        player.sendSystemMessage(Component.literal("Flight mode: " + (creative ? "Creative" : "Elytra"))
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    /** Creative flight itself: NeoForge lets a player with this attribute fly. It is only there while the chestplate is worn. */
    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isCreativeMode(stack) || !isOn(stack) || !ToolConfig.isLoaded()) return;
        if (!ToolConfig.FLIGHT_ENABLED.get() || !ToolConfig.CREATIVE_FLIGHT_ENABLED.get()) return;
        if (ToolProgression.isLevelingTool(stack) && ToolProgression.isBroken(stack)) return;
        event.addModifier(NeoForgeMod.CREATIVE_FLIGHT,
                new AttributeModifier(CREATIVE_FLIGHT_ID, 1, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.CHEST);
    }

    /** Called from the Tool Settings screen. */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = ChestplatePerk.settingsItem(player);
        if (!hasFlight(stack) || !ToolConfig.FLIGHT_ENABLED.get()) return;
        boolean nowOn = !isOn(stack);
        setOn(stack, nowOn);
        player.sendSystemMessage(Component.literal("Elytra Flight: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isFallFlying()) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!glides(chest)) return;

        if (!ToolConfig.FLIGHT_ENABLED.get()) {
            player.stopFallFlying();
            player.sendSystemMessage(Component.literal("Elytra Flight is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        // Gliding wears the chestplate 1 point per second; stop one point before the broken state.
        if (ToolProgression.isLevelingTool(chest) && chest.isDamageableItem()
                && ToolProgression.usesLeft(chest) <= ToolProgression.brokenAt() + 1) {
            player.stopFallFlying();
            player.sendSystemMessage(Component.literal("Your chestplate is too damaged to fly. Repair it first.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }
}
