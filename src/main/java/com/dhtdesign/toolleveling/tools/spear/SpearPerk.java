package com.dhtdesign.toolleveling.tools.spear;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The four special perks of spears. Each one has its own unlock level, its own switch in Tool Settings and its own icon.
 * What they do is in SpearEvents.
 */
public enum SpearPerk implements PerkSwitch {
    EXTENDED_REACH("Extended Reach", "extended_reach", ModComponents.EXTENDED_REACH),
    IMPALE("Impale", "impale", ModComponents.IMPALE),
    ARMOR_PIERCER("Armor Piercer", "armor_piercer", ModComponents.ARMOR_PIERCER),
    RELENTLESS_CHARGE("Relentless Charge", "relentless_charge", ModComponents.RELENTLESS_CHARGE);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the spear: false = switched off. Missing or true = on. */
    private final Supplier<DataComponentType<Boolean>> component;

    SpearPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case EXTENDED_REACH -> ToolConfig.EXTENDED_REACH_ENABLED.get();
            case IMPALE -> ToolConfig.IMPALE_ENABLED.get();
            case ARMOR_PIERCER -> ToolConfig.ARMOR_PIERCER_ENABLED.get();
            case RELENTLESS_CHARGE -> ToolConfig.RELENTLESS_CHARGE_ENABLED.get();
        };
    }

    /** The spear level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case EXTENDED_REACH -> firstLevel(ToolConfig.EXTENDED_REACH_LEVELS.get());
            case IMPALE -> firstLevel(ToolConfig.IMPALE_LEVELS.get());
            case ARMOR_PIERCER -> firstLevel(ToolConfig.ARMOR_PIERCER_LEVELS.get());
            case RELENTLESS_CHARGE -> ToolConfig.RELENTLESS_CHARGE_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isSpear(stack) && ToolConfig.isLoaded() && allowed()
                && ToolProgression.getLevel(stack) >= unlockLevel();
    }

    /** Unlocked and switched on. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && stack.getOrDefault(component.get(), true);
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the held spear. */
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

    /** Extended Reach: extra blocks of reach at this level. */
    public static double extraReach(int level) {
        return valueAt(level, ToolConfig.EXTENDED_REACH_LEVELS.get(), ToolConfig.EXTENDED_REACH_BLOCKS.get(), 0);
    }

    /** Impale: how many enemies in a row a stab can reach at this level, the ones within normal reach included. */
    public static int maxTargets(int level) {
        return (int) valueAt(level, ToolConfig.IMPALE_LEVELS.get(), ToolConfig.IMPALE_TARGETS.get(), 1);
    }

    /** Impale: share of the stab's damage for enemy number `position` in the row (2 = the second one). */
    public static double impaleDamage(int position) {
        List<?> shares = ToolConfig.IMPALE_DAMAGE.get();
        if (shares.isEmpty()) return 1;
        return Math.max(0, ((Number) shares.get(Math.clamp(position - 2, 0, shares.size() - 1))).doubleValue());
    }

    /** Armor Piercer: share of the enemy's armor protection that is ignored at this level. */
    public static double armorIgnored(int level) {
        return Math.min(1, valueAt(level, ToolConfig.ARMOR_PIERCER_LEVELS.get(), ToolConfig.ARMOR_PIERCER_SHARES.get(), 0));
    }

    /** The biggest value whose level is reached. (List<?> + Number: the config file may store numbers in different types.) */
    public static double valueAt(int level, List<?> levels, List<?> values, double start) {
        double result = start;
        for (int i = 0; i < Math.min(levels.size(), values.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) result = Math.max(result, ((Number) values.get(i)).doubleValue());
        }
        return result;
    }

    public static int firstLevel(List<?> levels) {
        return levels.stream().mapToInt(n -> ((Number) n).intValue()).min().orElse(0);
    }

    // ---------------- Texts ----------------

    /** 0.5 -> "0.5", 1.0 -> "1". */
    public static String number(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    public static String blocks(double value) {
        return number(value) + (value == 1 ? " block" : " blocks");
    }

    /** The number next to the icon, or nothing. */
    public String iconText(ItemStack stack) {
        int level = ToolProgression.getLevel(stack);
        return switch (this) {
            case EXTENDED_REACH -> "+" + number(extraReach(level));
            case IMPALE -> String.valueOf(maxTargets(level));
            case ARMOR_PIERCER -> ToolProgression.percent(armorIgnored(level));
            case RELENTLESS_CHARGE -> "";
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        return switch (this) {
            case EXTENDED_REACH -> "+" + blocks(extraReach(level)) + " reach for stabs and charges";
            case IMPALE -> "stabs drive on to enemies behind your target, up to " + maxTargets(level) + " in a row";
            case ARMOR_PIERCER -> "ignores " + ToolProgression.percent(armorIgnored(level)) + " of the enemy's armor protection";
            case RELENTLESS_CHARGE -> "a kill during a charge restarts it at full power";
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
            case EXTENDED_REACH -> extraReach(level) > extraReach(oldLevel) ? " Extended Reach: +" + blocks(extraReach(level)) + "!" : "";
            case IMPALE -> maxTargets(level) > maxTargets(oldLevel) ? " Impale: " + maxTargets(level) + " enemies!" : "";
            case ARMOR_PIERCER -> armorIgnored(level) > armorIgnored(oldLevel)
                    ? " Armor Piercer: " + ToolProgression.percent(armorIgnored(level)) + "!" : "";
            case RELENTLESS_CHARGE -> oldLevel < unlockLevel() && level >= unlockLevel() ? " Relentless Charge unlocked!" : "";
        };
    }
}
