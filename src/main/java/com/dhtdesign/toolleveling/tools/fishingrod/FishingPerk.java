package com.dhtdesign.toolleveling.tools.fishingrod;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The six special perks of fishing rods. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do:
 * - Quick Cast and the depth of Deep Angler: FishingBobber
 * - Bountiful Catch, Shipwreck Treasure and the faster retrieval of Deep Angler: FishingEvents
 * - Lure Master: LureMasterLoot
 * - Treasure Sense: SpecialFishingLoot
 */
public enum FishingPerk implements PerkSwitch {
    QUICK_CAST("Quick Cast", "quick_cast"),
    BOUNTIFUL_CATCH("Bountiful Catch", "bountiful_catch"),
    LURE_MASTER("Lure Master", "lure_master"),
    DEEP_ANGLER("Deep Angler", "deep_angler", ModComponents.DEEP_ANGLER),
    TREASURE_SENSE("Treasure Sense", "treasure_sense"),
    SHIPWRECK_TREASURE("Shipwreck Treasure", "shipwreck_treasure");

    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    /** The deepest a bobber can go, whatever the config says. */
    static final int MAX_DEPTH = 16;

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the rod: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    FishingPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    FishingPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case QUICK_CAST -> ToolConfig.QUICK_CAST_ENABLED.get();
            case BOUNTIFUL_CATCH -> ToolConfig.BOUNTIFUL_CATCH_ENABLED.get();
            case LURE_MASTER -> ToolConfig.LURE_MASTER_ENABLED.get();
            case DEEP_ANGLER -> ToolConfig.DEEP_ANGLER_ENABLED.get();
            case TREASURE_SENSE -> ToolConfig.TREASURE_SENSE_ENABLED.get();
            case SHIPWRECK_TREASURE -> ToolConfig.FISHING_SHIPWRECK_CHANCE.get() > 0;
        };
    }

    /** The levels at which it unlocks and gets better. Shipwreck Treasure has just one: the rod's top level. */
    private List<?> levels() {
        return switch (this) {
            case QUICK_CAST -> ToolConfig.QUICK_CAST_LEVELS.get();
            case BOUNTIFUL_CATCH -> ToolConfig.BOUNTIFUL_CATCH_LEVELS.get();
            case LURE_MASTER -> ToolConfig.LURE_MASTER_LEVELS.get();
            case DEEP_ANGLER -> ToolConfig.DEEP_ANGLER_LEVELS.get();
            case TREASURE_SENSE -> ToolConfig.TREASURE_SENSE_LEVELS.get();
            case SHIPWRECK_TREASURE -> List.of(ToolConfig.FISHING_ROD_MAX_LEVEL.get());
        };
    }

    /** The rod level that unlocks it. */
    public int unlockLevel() {
        return SpearPerk.firstLevel(levels());
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isFishingRod(stack) && ToolConfig.isLoaded() && allowed()
                && ToolProgression.getLevel(stack) >= unlockLevel();
    }

    /** Does it have a switch in Tool Settings? If not, it is always active once unlocked. */
    public boolean canSwitch() {
        return component != null;
    }

    /** Unlocked, and not switched off. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && (!canSwitch() || stack.getOrDefault(component.get(), true));
    }

    /** On, and the rod isn't broken: the perk does its work. */
    public boolean works(ItemStack stack) {
        return isOn(stack) && !ToolProgression.isBroken(stack);
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the held rod. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Numbers that grow with the level ----------------

    /** This perk's main number at a rod level, from the config. */
    private double value(int level) {
        return switch (this) {
            case QUICK_CAST -> SpearPerk.valueAt(level, levels(), ToolConfig.QUICK_CAST_REDUCTION.get(), 0);
            case BOUNTIFUL_CATCH -> SpearPerk.valueAt(level, levels(), ToolConfig.BOUNTIFUL_CATCH_CHANCE.get(), 0);
            case LURE_MASTER -> SpearPerk.valueAt(level, levels(), ToolConfig.LURE_MASTER_BONUS.get(), 0);
            case DEEP_ANGLER -> Math.min(MAX_DEPTH, SpearPerk.valueAt(level, levels(), ToolConfig.DEEP_ANGLER_DEPTH.get(), 0));
            case TREASURE_SENSE -> SpearPerk.valueAt(level, levels(), ToolConfig.TREASURE_SENSE_BONUS.get(), 0);
            case SHIPWRECK_TREASURE -> ToolConfig.FISHING_SHIPWRECK_CHANCE.get();
        };
    }

    private static double retrievalSpeedAt(int level) {
        return SpearPerk.valueAt(level, ToolConfig.DEEP_ANGLER_LEVELS.get(), ToolConfig.DEEP_ANGLER_RETRIEVAL_SPEED.get(), 0);
    }

    /** The perk's main number for this rod: 0 when it's locked, switched off or the rod is broken. */
    public double valueFor(ItemStack rod) {
        return works(rod) ? value(ToolProgression.getLevel(rod)) : 0;
    }

    /** Deep Angler: how fast catches fly to the player (1.0 = normal). */
    public static double retrievalSpeed(ItemStack rod) {
        return DEEP_ANGLER.works(rod) ? 1.0 + retrievalSpeedAt(ToolProgression.getLevel(rod)) : 1.0;
    }

    /** How much likelier Treasure Sense makes special loot (1.0 = normal). */
    public static double specialLootMultiplier(ItemStack rod) {
        return 1.0 + TREASURE_SENSE.valueFor(rod);
    }

    /** "IV" for the fourth step of the perk. Nothing for a perk with only one step. */
    private String rank(int level) {
        if (levels().size() < 2) return "";
        int rank = (int) levels().stream().filter(step -> level >= ((Number) step).intValue()).count();
        return " " + (rank < ROMAN.length ? ROMAN[rank] : String.valueOf(rank));
    }

    // ---------------- Texts ----------------

    /** The number next to the icon. */
    public String iconText(ItemStack stack) {
        double value = value(ToolProgression.getLevel(stack));
        return switch (this) {
            case QUICK_CAST -> "-" + ToolProgression.percent(value);
            case BOUNTIFUL_CATCH -> ToolProgression.percent(value);
            case LURE_MASTER, TREASURE_SENSE -> "+" + ToolProgression.percent(value);
            case DEEP_ANGLER -> SpearPerk.number(value);
            case SHIPWRECK_TREASURE -> ToolProgression.percent(value * specialLootMultiplier(stack));
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(ItemStack stack, int level) {
        double value = value(level);
        return switch (this) {
            case QUICK_CAST -> "the bobber reaches the water in " + ToolProgression.percent(value) + " less time";
            case BOUNTIFUL_CATCH -> ToolProgression.percent(value) + " chance to catch an additional fish";
            case LURE_MASTER -> "treasure chance x" + SpearPerk.number(Math.round((1 + value) * 100) / 100.0) + " in open water";
            case DEEP_ANGLER -> "fishes up to " + SpearPerk.blocks(value) + " deep, catches fly to you "
                    + ToolProgression.percent(retrievalSpeedAt(level)) + " faster";
            case TREASURE_SENSE -> "finds special loot, with a " + ToolProgression.percent(value) + " better chance";
            case SHIPWRECK_TREASURE -> ToolProgression.percent(value * specialLootMultiplier(stack))
                    + " chance of an extra item from a shipwreck";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(stack, ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + rank(ToolProgression.getLevel(stack)) + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed() || level < unlockLevel()) return "";
        if (oldLevel < unlockLevel()) return " " + displayName + " unlocked!";
        return rank(level).equals(rank(oldLevel)) ? "" : " " + displayName + rank(level) + "!";
    }
}
