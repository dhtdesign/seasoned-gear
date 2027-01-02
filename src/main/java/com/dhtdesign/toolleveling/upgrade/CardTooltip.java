package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.crashguard.CrashGuard;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.ocean.OceanCard;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.TridentItem;

/**
 * The text for every upgrade card installed on an item: its name and what it does, so players can tell what the
 * card icons mean. Shown while Ctrl is held, together with the perks, on any item that can hold a card.
 * The lines are in the same order as the icons (see StatsTooltip.addCards). New card: add a line here too.
 */
public class CardTooltip {

    /** The heading "Upgrades:" and then one line per installed card (Void Filter has more). Empty if the item has none. */
    public static List<Component> lines(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        if (!ToolConfig.isLoaded()) return lines; // no world loaded yet: config not available

        if (AreaMiner.hasUpgrade(stack)) {
            lines.add(AreaMiner.has5x5Upgrade(stack) ? areaMiningLine(stack) : toggleLine("3x3 Mining", AreaMiningMode.THREE.isAllowed(),
                    AreaMiningMode.of(stack) != AreaMiningMode.ONE,
                    (stack.is(ItemTags.HOES) ? "tills and mines a " : stack.getItem() instanceof ShearsItem ? "cuts a " : "mines a ")
                            + AreaMiningMode.THREE.label() + " square"));
        }
        if (UnravelingRecipe.installed(stack))
            lines.add(line("Unraveling", ToolConfig.UNRAVELING_ENABLED.get(), "recycle textiles in the crafting grid"));
        if (TorchPlacer.hasUpgrade(stack)) {
            int cost = ToolConfig.TORCH_DURABILITY_COST.get();
            lines.add(line("Torch", ToolConfig.TORCH_ENABLED.get(),
                    stack.is(net.minecraft.world.item.Items.BOW) ? "Select torches in the ammo wheel and shoot to place one" : "right-click to place a torch" + (cost > 0 ? " (costs " + cost + " durability)" : "")));
        }
        if (AutoSmelt.hasUpgrade(stack)) {
            int blocks = ToolConfig.AUTO_SMELT_BLOCKS_PER_DURABILITY.get();
            String what = stack.is(ItemTags.PICKAXES) ? "stone" : "sand"; // the card only fits pickaxes and shovels
            lines.add(toggleLine("Auto Smelt", ToolConfig.AUTO_SMELT_ENABLED.get(), AutoSmelt.isOn(stack),
                    "smelts what you mine (not with Silk Touch)" + (blocks > 0 ? ", 1 extra durability per " + (blocks > 1 ? blocks + " " : "") + what : "")));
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
                        + (FlightEvents.canSwitchMode(stack) ? " (creative flight: see Gear Settings)" : "")));
            }
        }
        if (CrashGuard.hasUpgrade(stack)) {
            lines.add(line(CrashGuard.name(stack), ToolConfig.CRASH_GUARD_ENABLED.get(), CrashGuard.text(stack)));
        }
        if (OceanCard.hasUpgrade(stack)) {
            lines.add(line("Ocean Card", ToolConfig.OCEAN_CARD_ENABLED.get(), OceanCard.text()));
        }
        if (DiversLens.hasUpgrade(stack)) {
            lines.add(toggleLine("Diver's Lens", ToolConfig.DIVERS_LENS_ENABLED.get(), DiversLens.isOn(stack), DiversLens.TEXT));
        }
        if (MagmaWalker.installed(stack)) {
            lines.add(toggleLine("Magma Walker", ToolConfig.MAGMA_WALKER_ENABLED.get(), MagmaWalker.isOn(stack),
                    MagmaWalker.frostLevel(stack) == 0 ? "requires Frost Walker on these boots" : "walk on temporary lava crust"));
        }
        if (MagmaWalker.frostLevel(stack) > 0) {
            lines.add(toggleLine("Frost Walker", true, MagmaWalker.frostOn(stack), "freeze water while walking"));
        }
        if (StepAssist.hasUpgrade(stack)) {
            lines.add(toggleLine("Step Assist", ToolConfig.STEP_ASSIST_ENABLED.get(), StepAssist.isOn(stack),
                    "walk up full blocks without jumping"));
        }
        if (Magnet.hasUpgrade(stack)) {
            lines.add(toggleLine("Magnet", ToolConfig.MAGNET_ENABLED.get(), Magnet.isOn(stack),
                    magnetText(stack)));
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
        if (!lines.isEmpty()) lines.addFirst(Component.literal("Upgrades:").withStyle(ChatFormatting.GOLD));
        return lines;
    }

    /** Tools with the 5x5 card: "Area Mining (ON) - 3x3 - (Press Z to change size)", with the key you have set. 1x1 counts as off. */
    private static Component areaMiningLine(ItemStack stack) {
        if (!AreaMiningMode.FIVE.isAllowed() && !AreaMiningMode.THREE.isAllowed()) return turnedOff("Area Mining");
        AreaMiningMode mode = AreaMiningMode.of(stack);
        boolean on = mode != AreaMiningMode.ONE;
        return Component.literal("Area Mining " + (on ? "(ON)" : "(OFF)") + " - " + mode.label() + " - (Press ")
                .append(Component.keybind("key.toolleveling.area_mining")).append(" to change size)")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What the Magnet card does on this item. Also used in Tool Settings. */
    public static String magnetText(ItemStack stack) {
        boolean instant = ToolConfig.MAGNET_RANGED_INSTANT_PICKUP.get();
        if (stack.getItem() instanceof TridentItem && instant) return "loot flies to you, and goes into your inventory when thrown";
        if (stack.getItem() instanceof ProjectileWeaponItem && instant) return "loot goes into your inventory" + (ToolConfig.MAGNET_RANGED_UNLIMITED_RANGE.get() ? " from any distance" : "");
        return "drops fly to you";
    }

    /** A card that always works, e.g. "Soulbound: stays with you when you die". */
    private static Component line(String name, boolean allowed, String what) {
        if (!allowed) return turnedOff(name);
        return Component.literal(name + ": " + what).withStyle(ChatFormatting.GREEN);
    }

    /** A card you can switch on and off, e.g. "Magnet (ON): drops fly to you". Gray when off. */
    private static Component toggleLine(String name, boolean allowed, boolean on, String what) {
        if (!allowed) return turnedOff(name);
        return Component.literal(name + (on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    private static Component turnedOff(String name) {
        return Component.literal(name + ": turned off on this server").withStyle(ChatFormatting.DARK_GRAY);
    }
}
