package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

/**
 * The text for every upgrade card installed on an item: its name and what it does, so players can tell what the
 * card icons mean. Shown while Ctrl is held, together with the perks, on any item that can hold a card.
 * The lines are in the same order as the icons (see StatsTooltip.addCards). New card: add a line here too.
 */
public class CardTooltip {

    /** One line per installed card (Void Filter has more). Empty if the item has none. */
    public static List<Component> lines(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        if (!ToolConfig.isLoaded()) return lines; // no world loaded yet: config not available

        if (AreaMiner.hasUpgrade(stack)) {
            // One line for both cards, like the one icon: with the 5x5 card it shows the chosen pattern.
            AreaMiningMode mode = AreaMiningMode.of(stack);
            AreaMiningMode biggest = AreaMiner.has5x5Upgrade(stack) ? AreaMiningMode.FIVE : AreaMiningMode.THREE;
            AreaMiningMode shown = mode == AreaMiningMode.ONE ? biggest : mode;
            lines.add(toggleLine(biggest.label() + " Mining", biggest.isAllowed() || AreaMiningMode.THREE.isAllowed(), mode != AreaMiningMode.ONE,
                    (stack.is(ItemTags.HOES) ? "tills and mines a " : stack.getItem() instanceof ShearsItem ? "cuts a " : "mines a ")
                            + shown.label() + " square"));
        }
        if (TorchPlacer.hasUpgrade(stack)) {
            int cost = ToolConfig.TORCH_DURABILITY_COST.get();
            lines.add(line("Torch", ToolConfig.TORCH_ENABLED.get(),
                    "right-click to place a torch" + (cost > 0 ? " (costs " + cost + " durability)" : "")));
        }
        if (AutoSmelt.hasUpgrade(stack)) {
            lines.add(toggleLine("Auto Smelt", ToolConfig.AUTO_SMELT_ENABLED.get(), AutoSmelt.isOn(stack),
                    "smelts what you mine (not with Silk Touch)"));
        }
        if (VoidFilter.hasUpgrade(stack)) {
            if (ToolConfig.VOID_FILTER_ENABLED.get()) lines.addAll(VoidFilter.tooltip(stack)); // more than one line: also lists the items
            else lines.add(turnedOff("Void Filter"));
        }
        if (FlightEvents.hasFlight(stack)) {
            // One line, like the one icon: it shows the chosen way to fly.
            if (FlightEvents.isCreativeMode(stack)) {
                lines.add(toggleLine("Creative Flight", ToolConfig.FLIGHT_ENABLED.get() && ToolConfig.CREATIVE_FLIGHT_ENABLED.get(),
                        FlightEvents.isOn(stack), "double-tap jump to fly like in creative mode"));
            } else {
                lines.add(toggleLine("Elytra Flight", ToolConfig.FLIGHT_ENABLED.get(), FlightEvents.isOn(stack), "glide like an elytra"
                        + (FlightEvents.canSwitchMode(stack) ? " (creative flight: see Tool Settings)" : "")));
            }
        }
        if (StepAssist.hasUpgrade(stack)) {
            lines.add(toggleLine("Step Assist", ToolConfig.STEP_ASSIST_ENABLED.get(), StepAssist.isOn(stack),
                    "walk up full blocks without jumping"));
        }
        if (Magnet.hasUpgrade(stack)) {
            lines.add(toggleLine("Magnet", ToolConfig.MAGNET_ENABLED.get(), Magnet.isOn(stack),
                    "drops go into your inventory"));
        }
        if (Sniper.hasUpgrade(stack)) {
            String what = "arrows fly straight; when loaded, left-click shoots and right-click zooms";
            // ON or OFF only matters with Multishot: then only one of the two works.
            lines.add(Sniper.canSwitch(stack) ? toggleLine("Sniper", true, Sniper.isActive(stack), what)
                    : line("Sniper", ToolConfig.SNIPER_ENABLED.get(), what));
        }
        if (Soulbound.hasUpgrade(stack)) {
            lines.add(line("Soulbound", ToolConfig.SOULBOUND_ENABLED.get(), "stays with you when you die"));
        }
        return lines;
    }

    /** A card that always works, e.g. "Soulbound: stays with you when you die". */
    private static Component line(String name, boolean allowed, String what) {
        if (!allowed) return turnedOff(name);
        return Component.literal(name + ": " + what).withStyle(ChatFormatting.GREEN);
    }

    /** A card you can switch on and off, e.g. "Magnet (ON): drops go into your inventory". Gray when off. */
    private static Component toggleLine(String name, boolean allowed, boolean on, String what) {
        if (!allowed) return turnedOff(name);
        return Component.literal(name + (on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    private static Component turnedOff(String name) {
        return Component.literal(name + ": turned off on this server").withStyle(ChatFormatting.DARK_GRAY);
    }
}
