package com.dhtdesign.toolleveling.tools.pick;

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
 * Five perks of pickaxes. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do:
 * - Stone Saver, Mineral Recovery, Deep Miner and Motherlode: MiningPerks
 * - Prospector: Prospector
 * The older pickaxe perk, Vein Miner, is not in this list: see VeinMiner and ToolProgression.
 */
public enum PickaxePerk implements PerkSwitch {
    STONE_SAVER("Stone Saver", "stone_saver"),
    PROSPECTOR("Prospector", "prospector", ModComponents.PROSPECTOR),
    MINERAL_RECOVERY("Mineral Recovery", "mineral_recovery", ModComponents.MINERAL_RECOVERY),
    DEEP_MINER("Deep Miner", "deep_miner"),
    MOTHERLODE("Motherlode", "motherlode", ModComponents.MOTHERLODE);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the pickaxe: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    PickaxePerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    PickaxePerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case STONE_SAVER -> ToolConfig.STONE_SAVER_ENABLED.get();
            case PROSPECTOR -> ToolConfig.PROSPECTOR_ENABLED.get();
            case MINERAL_RECOVERY -> ToolConfig.MINERAL_RECOVERY_ENABLED.get();
            case DEEP_MINER -> ToolConfig.DEEP_MINER_ENABLED.get();
            case MOTHERLODE -> ToolConfig.MOTHERLODE_ENABLED.get();
        };
    }

    /** The pickaxe level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case STONE_SAVER -> SpearPerk.firstLevel(ToolConfig.STONE_SAVER_LEVELS.get());
            case PROSPECTOR -> SpearPerk.firstLevel(ToolConfig.PROSPECTOR_LEVELS.get());
            case MINERAL_RECOVERY -> SpearPerk.firstLevel(ToolConfig.MINERAL_RECOVERY_LEVELS.get());
            case DEEP_MINER -> SpearPerk.firstLevel(ToolConfig.DEEP_MINER_LEVELS.get());
            case MOTHERLODE -> ToolConfig.MOTHERLODE_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isPickaxe(stack) && ToolConfig.isLoaded() && allowed()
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

    /** Called from the Tool Settings screen: switches this perk on/off on the held pickaxe. */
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

    /** The perk's number at a pickaxe level, from the config: Prospector's radius in blocks, for the others a share (0.10 = 10%). */
    private double valueAt(int level) {
        return switch (this) {
            case STONE_SAVER -> share(level, ToolConfig.STONE_SAVER_LEVELS.get(), ToolConfig.STONE_SAVER_CHANCE.get());
            case PROSPECTOR -> Math.min(Prospector.MAX_RADIUS,
                    SpearPerk.valueAt(level, ToolConfig.PROSPECTOR_LEVELS.get(), ToolConfig.PROSPECTOR_RADIUS.get(), 0));
            case MINERAL_RECOVERY -> share(level, ToolConfig.MINERAL_RECOVERY_LEVELS.get(), ToolConfig.MINERAL_RECOVERY_CHANCE.get());
            case DEEP_MINER -> share(level, ToolConfig.DEEP_MINER_LEVELS.get(), ToolConfig.DEEP_MINER_REDUCTION.get());
            case MOTHERLODE -> ToolConfig.MOTHERLODE_CHANCE.get();
        };
    }

    private static double share(int level, List<?> levels, List<?> shares) {
        return Math.min(1, SpearPerk.valueAt(level, levels, shares, 0));
    }

    /** The number for this pickaxe: 0 when the perk is locked or switched off, or the pickaxe is broken. */
    public double valueFor(ItemStack pickaxe) {
        return isOn(pickaxe) && !ToolProgression.isBroken(pickaxe) ? valueAt(ToolProgression.getLevel(pickaxe)) : 0;
    }

    // ---------------- Texts ----------------

    private String valueText(int level) {
        return this == PROSPECTOR ? SpearPerk.number(valueAt(level)) : ToolProgression.percent(valueAt(level));
    }

    /** The number next to the icon. */
    public String iconText(ItemStack stack) {
        return valueText(ToolProgression.getLevel(stack));
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        String value = valueText(level);
        return switch (this) {
            case STONE_SAVER -> value + " chance to use no durability on natural stone";
            case PROSPECTOR -> "press the Prospecting key to detect ores within " + value + " blocks";
            case MINERAL_RECOVERY -> value + " chance of a mineral from natural stone (Overworld)";
            case DEEP_MINER -> value + " less mining slowdown underwater and in the air";
            case MOTHERLODE -> value + " chance of treasure from natural deepslate at Y " + ToolConfig.MOTHERLODE_MAX_Y.get() + " or lower";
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
        return " " + displayName + ": " + valueText(level) + (this == PROSPECTOR ? " blocks!" : "!");
    }
}
