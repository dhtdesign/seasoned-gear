package com.dhtdesign.toolleveling.tools.hoe;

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
 * Five perks of hoes. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do:
 * - Seed Saver and Bountiful Harvest: HoeEvents, as part of the harvest
 * - Mass Planting, Cultivator and Soil Keeper: FieldWork
 * The two older hoe perks, Area Harvest and Green Thumb, are not in this list: see HoeEvents and ToolProgression.
 */
public enum HoePerk implements PerkSwitch {
    SEED_SAVER("Seed Saver", "seed_saver"),
    MASS_PLANTING("Mass Planting", "mass_planting", ModComponents.MASS_PLANTING),
    SOIL_KEEPER("Soil Keeper", "soil_keeper"),
    CULTIVATOR("Cultivator", "cultivator", ModComponents.CULTIVATOR),
    BOUNTIFUL_HARVEST("Bountiful Harvest", "bountiful_harvest", ModComponents.BOUNTIFUL_HARVEST);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the hoe: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    HoePerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    HoePerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case SEED_SAVER -> ToolConfig.SEED_SAVER_ENABLED.get();
            case MASS_PLANTING -> ToolConfig.MASS_PLANTING_ENABLED.get();
            case SOIL_KEEPER -> ToolConfig.SOIL_KEEPER_ENABLED.get();
            case CULTIVATOR -> ToolConfig.CULTIVATOR_ENABLED.get();
            case BOUNTIFUL_HARVEST -> ToolConfig.BOUNTIFUL_HARVEST_ENABLED.get();
        };
    }

    /** The hoe level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case SEED_SAVER -> SpearPerk.firstLevel(ToolConfig.SEED_SAVER_LEVELS.get());
            case MASS_PLANTING -> SpearPerk.firstLevel(ToolConfig.MASS_PLANTING_LEVELS.get());
            case SOIL_KEEPER -> SpearPerk.firstLevel(ToolConfig.SOIL_KEEPER_LEVELS.get());
            case CULTIVATOR -> SpearPerk.firstLevel(ToolConfig.CULTIVATOR_LEVELS.get());
            case BOUNTIFUL_HARVEST -> ToolConfig.BOUNTIFUL_HARVEST_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isHoe(stack) && ToolConfig.isLoaded() && allowed()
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

    /** Called from the Tool Settings screen: switches this perk on/off on the held hoe. */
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

    /** Mass Planting and Cultivator work on a square, the others are a chance. */
    private boolean isArea() {
        return this == MASS_PLANTING || this == CULTIVATOR;
    }

    /** The perk's number at a hoe level, from the config: the width of the square, or a share (0.10 = 10%). */
    private double valueAt(int level) {
        return switch (this) {
            case SEED_SAVER -> share(level, ToolConfig.SEED_SAVER_LEVELS.get(), ToolConfig.SEED_SAVER_CHANCE.get());
            case MASS_PLANTING -> width(level, ToolConfig.MASS_PLANTING_LEVELS.get(), ToolConfig.MASS_PLANTING_SIZES.get());
            case SOIL_KEEPER -> share(level, ToolConfig.SOIL_KEEPER_LEVELS.get(), ToolConfig.SOIL_KEEPER_CHANCE.get());
            case CULTIVATOR -> width(level, ToolConfig.CULTIVATOR_LEVELS.get(), ToolConfig.CULTIVATOR_SIZES.get());
            case BOUNTIFUL_HARVEST -> ToolConfig.BOUNTIFUL_HARVEST_CHANCE.get();
        };
    }

    private static double share(int level, List<?> levels, List<?> shares) {
        return Math.min(1, SpearPerk.valueAt(level, levels, shares, 0));
    }

    /** The block you click is the middle, so the width is always odd. At most 15, whatever the config says. */
    private static int width(int level, List<?> levels, List<?> sizes) {
        return Math.min((int) SpearPerk.valueAt(level, levels, sizes, 1), 15) / 2 * 2 + 1;
    }

    /** The number for this hoe: 0 when the perk is locked or switched off, or the hoe is broken. */
    public double valueFor(ItemStack hoe) {
        return isOn(hoe) && !ToolProgression.isBroken(hoe) ? valueAt(ToolProgression.getLevel(hoe)) : 0;
    }

    // ---------------- Texts ----------------

    private String valueText(int level) {
        if (!isArea()) return ToolProgression.percent(valueAt(level));
        int size = (int) valueAt(level);
        return size + "x" + size;
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        String value = valueText(level);
        return switch (this) {
            case SEED_SAVER -> value + " chance per harvested crop to replant it without a seed (needs Mass Planting)";
            case MASS_PLANTING -> "replants the crops you harvest. Sneak + right-click farmland with seeds in your offhand to plant " + value;
            case SOIL_KEEPER -> value + " chance that you don't trample farmland, with the hoe in either hand";
            case CULTIVATOR -> "sneak + right-click a growing crop with bone meal in your offhand to fertilize " + value;
            case BOUNTIFUL_HARVEST -> value + " chance per ripe crop of one more";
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
        if (valueAt(level) <= valueAt(oldLevel)) return "";
        return " " + displayName + ": " + valueText(level) + "!";
    }
}
