package com.dhtdesign.toolleveling.client.shield;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * First person: holds the offhand shield lower while you don't block, so it covers less of the screen (offhandShieldLowering).
 * Blocking looks the same as in vanilla.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class ShieldPosition {

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.OFF_HAND || !(event.getItemStack().getItem() instanceof ShieldItem)) return;
        if (!ToolConfig.isLoaded()) return;
        AvatarRenderState player = event.getPlayerState().avatarRenderState;
        if (player == null || (player.isUsingItem && player.useItemHand == InteractionHand.OFF_HAND)) return;
        // The offhand is drawn last, so moving the pose here can't move the main hand.
        event.getPoseStack().translate(0.0, -ToolConfig.OFFHAND_SHIELD_LOWERING.get(), 0.0);
    }
}
