package com.dhtdesign.toolleveling.client.shield;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.network.shield.ShieldBashPayload;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Shield Bash: notices the attack button while you block. Minecraft throws those clicks away, so we look at them just before it does.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class ShieldBashClient {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() != null || !mc.player.isUsingItem()
                || !ShieldPerk.SHIELD_BASH.worksForBlocking(mc.player)) return;
        boolean clicked = false;
        while (mc.options.keyAttack.consumeClick()) clicked = true;
        if (clicked) ClientPacketDistributor.sendToServer(new ShieldBashPayload());
    }
}
