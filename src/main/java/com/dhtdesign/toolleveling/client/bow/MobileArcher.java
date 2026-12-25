package com.dhtdesign.toolleveling.client.bow;

import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import java.lang.reflect.Field;
import net.minecraft.client.player.ClientInput;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

/**
 * Mobile Archer: you walk faster while you draw the bow. Each player's own game decides how they move, so this is client code.
 * Minecraft slows you to 20% right after this event, so we make the movement keys count more first: 0.35 / 0.20 = 1.75 times.
 * Sprinting stays blocked, and sneaking and speed bonuses work as always.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class MobileArcher {

    /** Minecraft's protected movement direction. Looked up on first use. */
    private static Field moveVector;

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        if (!player.isUsingItem() || player.isPassenger()) return;
        ItemStack bow = player.getUseItem();
        double wanted = BowPerk.MOBILE_ARCHER.valueFor(bow);
        float normal = bow.getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT).speedMultiplier();
        if (normal <= 0 || wanted <= normal) return;
        scale(event.getInput(), (float) (wanted / normal));
    }

    private static void scale(ClientInput input, float factor) {
        try {
            if (moveVector == null) moveVector = ObfuscationReflectionHelper.findField(ClientInput.class, "moveVector");
            moveVector.set(input, input.getMoveVector().scale(factor)); // Minecraft works it out again every tick
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Can't change the movement while drawing a bow", e);
        }
    }
}
