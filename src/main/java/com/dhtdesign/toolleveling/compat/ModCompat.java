package com.dhtdesign.toolleveling.compat;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Checks which optional mods are installed. This class must never import another mod's code:
 * Java only loads CuriosCompat (which does) after curiosLoaded() said yes, so nothing crashes without Curios.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ModCompat {

    public static boolean curiosLoaded() {
        return ModList.get().isLoaded("curios");
    }

    /** Runs once while the game starts. */
    @SubscribeEvent
    public static void onSetup(FMLCommonSetupEvent event) {
        if (curiosLoaded()) CuriosCompat.registerSoulbound();
    }
}
