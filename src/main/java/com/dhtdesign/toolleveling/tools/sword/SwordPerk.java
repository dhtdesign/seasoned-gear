package com.dhtdesign.toolleveling.tools.sword;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The special perks of swords: four that unlock at a level, and Lifesteal, which every netherite sword has.
 * Each one has its own switch in Tool Settings and its own icon. Spears don't get these (they have SpearPerk).
 * What they do is in SwordPerkEvents (Lifesteal: SwordEvents).
 */
public enum SwordPerk implements PerkSwitch {
    WIDE_SWEEP("Wide Sweep", "wide_sweep", ModComponents.WIDE_SWEEP),
    EXECUTIONER("Executioner", "executioner", ModComponents.EXECUTIONER),
    BATTLE_FRENZY("Battle Frenzy", "battle_frenzy", ModComponents.BATTLE_FRENZY),
    FINISHING_BLOW("Finishing Blow", "finishing_blow", ModComponents.FINISHING_BLOW),
    LIFESTEAL("Lifesteal", "lifesteal", ModComponents.LIFESTEAL);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the sword: false = switched off. Missing or true = on. */
    private final Supplier<DataComponentType<Boolean>> component;

    SwordPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case WIDE_SWEEP -> ToolConfig.WIDE_SWEEP_ENABLED.get();
            case EXECUTIONER -> ToolConfig.EXECUTIONER_ENABLED.get();
            case BATTLE_FRENZY -> ToolConfig.BATTLE_FRENZY_ENABLED.get();
            case FINISHING_BLOW -> ToolConfig.FINISHING_BLOW_ENABLED.get();
            case LIFESTEAL -> ToolConfig.LIFESTEAL_ENABLED.get() && ToolConfig.SWORD_LIFESTEAL.get() > 0;
        };
    }

    /** The sword level that unlocks it. Lifesteal needs no level, only a netherite sword. */
    public int unlockLevel() {
        return switch (this) {
            case WIDE_SWEEP -> SpearPerk.firstLevel(ToolConfig.WIDE_SWEEP_LEVELS.get());
            case EXECUTIONER -> SpearPerk.firstLevel(ToolConfig.EXECUTIONER_LEVELS.get());
            case BATTLE_FRENZY -> ToolConfig.BATTLE_FRENZY_LEVEL.get();
            case FINISHING_BLOW -> ToolConfig.FINISHING_BLOW_LEVEL.get();
            case LIFESTEAL -> 0;
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        if (!ToolProgression.isSword(stack) || !ToolConfig.isLoaded() || !allowed()) return false;
        return this == LIFESTEAL ? ToolProgression.hasLifesteal(stack) : ToolProgression.getLevel(stack) >= unlockLevel();
    }

    /** Unlocked and switched on. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && stack.getOrDefault(component.get(), true);
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the held sword. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Numbers that grow with the level ----------------

    /** Wide Sweep: extra blocks around the target at this level. */
    public static double extraSweep(int level) {
        return SpearPerk.valueAt(level, ToolConfig.WIDE_SWEEP_LEVELS.get(), ToolConfig.WIDE_SWEEP_BLOCKS.get(), 0);
    }

    /** Executioner: extra damage against weakened enemies at this level, 0.15 = +15%. */
    public static double executionerDamage(int level) {
        return SpearPerk.valueAt(level, ToolConfig.EXECUTIONER_LEVELS.get(), ToolConfig.EXECUTIONER_DAMAGE.get(), 0);
    }

    // ---------------- Texts ----------------

    /** Why the row in Tool Settings is locked. */
    public String lockedHint() {
        if (!allowed()) return "Turned off on this server.";
        return this == LIFESTEAL ? "Needs a netherite sword." : "Unlocks at sword level " + unlockLevel() + ".";
    }

    /** The number next to the icon, or nothing. */
    public String iconText(ItemStack stack) {
        int level = ToolProgression.getLevel(stack);
        return switch (this) {
            case WIDE_SWEEP -> "+" + SpearPerk.number(extraSweep(level));
            case EXECUTIONER -> "+" + ToolProgression.percent(executionerDamage(level));
            case BATTLE_FRENZY, FINISHING_BLOW -> "";
            case LIFESTEAL -> ToolProgression.percent(ToolConfig.SWORD_LIFESTEAL.get());
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        return switch (this) {
            case WIDE_SWEEP -> "sweep attacks reach " + SpearPerk.blocks(extraSweep(level)) + " further";
            case EXECUTIONER -> "+" + ToolProgression.percent(executionerDamage(level)) + " damage to enemies below "
                    + ToolProgression.percent(ToolConfig.EXECUTIONER_HEALTH.get()) + " health";
            case BATTLE_FRENZY -> "each hostile mob you kill gives +" + ToolProgression.percent(ToolConfig.BATTLE_FRENZY_SPEED.get())
                    + " attack speed for " + SpearPerk.number(ToolConfig.BATTLE_FRENZY_SECONDS.get()) + " seconds, up to +"
                    + ToolProgression.percent(ToolConfig.BATTLE_FRENZY_SPEED.get() * ToolConfig.BATTLE_FRENZY_MAX_STACKS.get());
            case FINISHING_BLOW -> "killing a hostile mob with a fully charged attack recharges the sword at once";
            case LIFESTEAL -> "heals " + ToolProgression.percent(ToolConfig.SWORD_LIFESTEAL.get()) + " of damage dealt";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + (on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed()) return "";
        return switch (this) {
            case WIDE_SWEEP -> extraSweep(level) > extraSweep(oldLevel) ? " Wide Sweep: +" + SpearPerk.blocks(extraSweep(level)) + "!" : "";
            case EXECUTIONER -> executionerDamage(level) > executionerDamage(oldLevel)
                    ? " Executioner: +" + ToolProgression.percent(executionerDamage(level)) + "!" : "";
            case BATTLE_FRENZY, FINISHING_BLOW -> oldLevel < unlockLevel() && level >= unlockLevel() ? " " + displayName + " unlocked!" : "";
            case LIFESTEAL -> "";
        };
    }
}
