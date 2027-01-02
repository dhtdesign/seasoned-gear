package com.dhtdesign.toolleveling.tools.shears;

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
 * The four special perks of shears. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do is in ShearsEvents (sheep and beehives) and HedgeTrimmer (leaves, vines, cobwebs and small plants).
 */
public enum ShearsPerk implements PerkSwitch {
    MASS_SHEARING("Mass Shearing", "mass_shearing", ModComponents.MASS_SHEARING),
    HEDGE_TRIMMER("Hedge Trimmer", "hedge_trimmer", ModComponents.HEDGE_TRIMMER),
    GENTLE_HARVEST("Gentle Harvest", "gentle_harvest", ModComponents.GENTLE_HARVEST),
    MASTER_SHEARER("Master Shearer", "master_shearer");

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the shears: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    ShearsPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    ShearsPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case MASS_SHEARING -> ToolConfig.MASS_SHEARING_ENABLED.get();
            case HEDGE_TRIMMER -> ToolConfig.HEDGE_TRIMMER_ENABLED.get();
            case GENTLE_HARVEST -> ToolConfig.GENTLE_HARVEST_ENABLED.get();
            case MASTER_SHEARER -> ToolConfig.MASTER_SHEARER_ENABLED.get();
        };
    }

    /** The shears level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case MASS_SHEARING -> firstLevel(ToolConfig.MASS_SHEARING_LEVELS.get());
            case HEDGE_TRIMMER -> firstLevel(ToolConfig.HEDGE_TRIMMER_LEVELS.get());
            case GENTLE_HARVEST -> ToolConfig.GENTLE_HARVEST_LEVEL.get();
            case MASTER_SHEARER -> ToolConfig.MASTER_SHEARER_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isShears(stack) && ToolConfig.isLoaded() && allowed()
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

    /** Called from the Tool Settings screen: switches this perk on/off on the held shears. */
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

    /** Most sheep one sneak + right-click shears at this level, the clicked one included. */
    public static int maxSheep(int level) {
        return valueAt(level, ToolConfig.MASS_SHEARING_LEVELS.get(), ToolConfig.MASS_SHEARING_SIZES.get(), 1);
    }

    /** How many blocks around the clicked sheep the others may be. */
    public static int sheepRadius(int level) {
        return Math.min(valueAt(level, ToolConfig.MASS_SHEARING_LEVELS.get(), ToolConfig.MASS_SHEARING_RADII.get(), 0), 32);
    }

    /** Most blocks Hedge Trimmer cuts at once at this level, the one you cut included. */
    public static int maxBlocks(int level) {
        // At most 1024 whatever the config says, so one cut can't freeze the game.
        return Math.min(valueAt(level, ToolConfig.HEDGE_TRIMMER_LEVELS.get(), ToolConfig.HEDGE_TRIMMER_SIZES.get(), 1), 1024);
    }

    /** The same for these shears: fewer while Hedge Trimmer is on Void. */
    public static int maxBlocks(ItemStack shears) {
        return maxBlocks(shears, ToolProgression.getLevel(shears));
    }

    private static int maxBlocks(ItemStack shears, int level) {
        int blocks = maxBlocks(level);
        return HedgeTrimmer.voidsDrops(shears) ? Math.min(blocks, ToolConfig.HEDGE_TRIMMER_VOID_MAX_BLOCKS.get()) : blocks;
    }

    /** The biggest value whose level is reached. (List<?> + Number: the config file may store numbers as Integer or Long.) */
    private static int valueAt(int level, List<?> levels, List<?> values, int start) {
        int result = start;
        for (int i = 0; i < Math.min(levels.size(), values.size()); i++) {
            if (level >= ((Number) levels.get(i)).intValue()) result = Math.max(result, ((Number) values.get(i)).intValue());
        }
        return result;
    }

    private static int firstLevel(List<?> levels) {
        return levels.stream().mapToInt(n -> ((Number) n).intValue()).min().orElse(0);
    }

    // ---------------- Texts ----------------

    /** The number next to the icon, or nothing. */
    public String iconText(ItemStack stack) {
        int level = ToolProgression.getLevel(stack);
        return switch (this) {
            case MASS_SHEARING -> String.valueOf(maxSheep(level));
            case HEDGE_TRIMMER -> String.valueOf(maxBlocks(stack));
            default -> "";
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(ItemStack stack, int level) {
        return switch (this) {
            case MASS_SHEARING -> "sneak + right-click shears up to " + maxSheep(level) + " sheep within " + sheepRadius(level) + " blocks";
            case HEDGE_TRIMMER -> "cuts up to " + maxBlocks(stack, level) + " connected leaves, vines or plants (hold Vein Miner key)";
            case GENTLE_HARVEST -> "take honeycomb without angering the bees";
            case MASTER_SHEARER -> "+" + extraWoolText() + " wool per sheep";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(stack, ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    private static String extraWoolText() {
        int min = ToolConfig.MASTER_SHEARER_EXTRA_WOOL_MIN.get();
        int max = Math.max(min, ToolConfig.MASTER_SHEARER_EXTRA_WOOL_MAX.get());
        return min == max ? String.valueOf(min) : min + " to " + max;
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed()) return "";
        return switch (this) {
            case MASS_SHEARING -> maxSheep(level) > maxSheep(oldLevel) ? " Mass Shearing: " + maxSheep(level) + " sheep!" : "";
            case HEDGE_TRIMMER -> maxBlocks(level) > maxBlocks(oldLevel) ? " Hedge Trimmer: " + maxBlocks(level) + " blocks!" : "";
            default -> oldLevel < unlockLevel() && level >= unlockLevel() ? " " + displayName + " unlocked!" : "";
        };
    }
}
