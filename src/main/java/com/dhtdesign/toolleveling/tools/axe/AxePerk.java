package com.dhtdesign.toolleveling.tools.axe;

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
 * The four forestry perks of axes. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do:
 * - Timber Saver, Seed Collector and Timber Master: Forestry
 * - Reforestation: Reforestation
 * The two older axe perks, Bark Stripper and Lumberjack, are not in this list: see BarkStripper, Lumberjack and ToolProgression.
 */
public enum AxePerk implements PerkSwitch {
    TIMBER_SAVER("Timber Saver", "timber_saver"),
    SEED_COLLECTOR("Seed Collector", "seed_collector"),
    REFORESTATION("Reforestation", "reforestation", ModComponents.REFORESTATION),
    TIMBER_MASTER("Timber Master", "timber_master");

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the axe: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    AxePerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    AxePerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case TIMBER_SAVER -> ToolConfig.TIMBER_SAVER_ENABLED.get();
            case SEED_COLLECTOR -> ToolConfig.SEED_COLLECTOR_ENABLED.get();
            case REFORESTATION -> ToolConfig.REFORESTATION_ENABLED.get();
            case TIMBER_MASTER -> ToolConfig.TIMBER_MASTER_ENABLED.get();
        };
    }

    /** The axe level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case TIMBER_SAVER -> SpearPerk.firstLevel(ToolConfig.TIMBER_SAVER_LEVELS.get());
            case SEED_COLLECTOR -> SpearPerk.firstLevel(ToolConfig.SEED_COLLECTOR_LEVELS.get());
            case REFORESTATION -> ToolConfig.REFORESTATION_LEVEL.get();
            case TIMBER_MASTER -> ToolConfig.TIMBER_MASTER_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isAxe(stack) && ToolConfig.isLoaded() && allowed()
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

    /** Called from the Tool Settings screen: switches this perk on/off on the held axe. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Chances ----------------

    /** This perk's chance at an axe level, from the config (0.10 = 10%). Reforestation has no chance: it always works. */
    private double chanceAt(int level) {
        return switch (this) {
            case TIMBER_SAVER -> chance(level, ToolConfig.TIMBER_SAVER_LEVELS.get(), ToolConfig.TIMBER_SAVER_CHANCE.get());
            case SEED_COLLECTOR -> chance(level, ToolConfig.SEED_COLLECTOR_LEVELS.get(), ToolConfig.SEED_COLLECTOR_CHANCE.get());
            case REFORESTATION -> 1;
            case TIMBER_MASTER -> ToolConfig.TIMBER_MASTER_CHANCE.get();
        };
    }

    private static double chance(int level, List<?> levels, List<?> chances) {
        return Math.min(1, SpearPerk.valueAt(level, levels, chances, 0));
    }

    /** The chance for this axe: 0 when the perk is locked or switched off. */
    public double chanceFor(ItemStack axe) {
        return isOn(axe) ? chanceAt(ToolProgression.getLevel(axe)) : 0;
    }

    // ---------------- Texts ----------------

    /** The number next to the icon, or nothing. */
    public String iconText(ItemStack stack) {
        return this == REFORESTATION ? "" : ToolProgression.percent(chanceAt(ToolProgression.getLevel(stack)));
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        String chance = ToolProgression.percent(chanceAt(level));
        return switch (this) {
            case TIMBER_SAVER -> chance + " chance to use no durability on natural logs";
            case SEED_COLLECTOR -> chance + " chance of a second sapling when leaves drop one";
            case REFORESTATION -> "replants trees felled with Lumberjack";
            case TIMBER_MASTER -> chance + " chance of an additional log from natural logs";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed() || level < unlockLevel()) return "";
        if (oldLevel < unlockLevel()) return " " + displayName + " unlocked!";
        return chanceAt(level) > chanceAt(oldLevel) ? " " + displayName + ": " + ToolProgression.percent(chanceAt(level)) + "!" : "";
    }
}
