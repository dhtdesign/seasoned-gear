package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.fletching.FletchingEntry;
import com.dhtdesign.toolleveling.fletching.FletchingFill;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.network.fletching.FletchingFillPayload;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** What the JEI and the EMI plugin share, and the way from the arrow in the Fletching Table window to their recipe page. */
public final class FletchingPage {
    private FletchingPage() {}

    /** Set by the plugins. They are null without that mod. With both mods EMI wins, because it takes JEI's place on the screen. */
    static volatile Runnable openJei, openEmi;

    public static boolean available() {
        return openJei != null || openEmi != null;
    }

    public static void open() {
        Runnable page = openEmi != null ? openEmi : openJei;
        if (page != null) page.run();
    }

    /** Why the "+" button is gray, or null if it works. */
    static Component problem(FletchingEntry entry, FletchingFill.Plan plan) {
        if (!plan.missing().isEmpty()) return entry.missingText(plan);
        return plan.full() ? Component.translatable("toolleveling.fletching.inventory_full") : null;
    }

    static void fill(FletchingMenu menu, FletchingEntry entry, boolean max) {
        ClientPacketDistributor.sendToServer(new FletchingFillPayload(menu.containerId, entry.id(), max));
    }
}
