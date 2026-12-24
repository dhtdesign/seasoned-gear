package com.dhtdesign.toolleveling.tools.trident;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * The five special perks of tridents. Each one has its own unlock level, its own switch in Tool Settings and its own icon.
 * What they do is in TridentEvents.
 */
public enum TridentPerk {
    TIDAL_THRUST("Tidal Thrust", "tidal_thrust", ModComponents.TIDAL_THRUST),
    STORM_CHANNEL("Storm Channel", "storm_channel", ModComponents.STORM_CHANNEL),
    SWIFT_RETURN("Swift Return", "swift_return", ModComponents.SWIFT_RETURN),
    /** Not Minecraft's enchantment with the same name: that one is for helmets and mining. */
    AQUA_AFFINITY("Aqua Affinity", "aqua_affinity", ModComponents.TRIDENT_AQUA_AFFINITY),
    RIPTIDE_MASTERY("Riptide Mastery", "riptide_mastery", ModComponents.RIPTIDE_MASTERY);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the trident: false = switched off. Missing or true = on. */
    private final Supplier<DataComponentType<Boolean>> component;

    TridentPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case TIDAL_THRUST -> ToolConfig.TIDAL_THRUST_ENABLED.get();
            case STORM_CHANNEL -> ToolConfig.STORM_CHANNEL_ENABLED.get();
            case SWIFT_RETURN -> ToolConfig.SWIFT_RETURN_ENABLED.get();
            case AQUA_AFFINITY -> ToolConfig.AQUA_AFFINITY_ENABLED.get();
            case RIPTIDE_MASTERY -> ToolConfig.RIPTIDE_MASTERY_ENABLED.get();
        };
    }

    /** The trident level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case TIDAL_THRUST -> SpearPerk.firstLevel(ToolConfig.TIDAL_THRUST_LEVELS.get());
            case STORM_CHANNEL -> SpearPerk.firstLevel(ToolConfig.STORM_CHANNEL_LEVELS.get());
            case SWIFT_RETURN -> SpearPerk.firstLevel(ToolConfig.SWIFT_RETURN_LEVELS.get());
            case AQUA_AFFINITY -> ToolConfig.AQUA_AFFINITY_LEVEL.get();
            case RIPTIDE_MASTERY -> ToolConfig.RIPTIDE_MASTERY_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isTrident(stack) && ToolConfig.isLoaded() && allowed()
                && ToolProgression.getLevel(stack) >= unlockLevel();
    }

    /** Unlocked and switched on. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && stack.getOrDefault(component.get(), true);
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the held trident. */
    public void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /**
     * Swift Return needs Loyalty and Riptide Mastery needs Riptide. Those two never work at the same time, so at most one of
     * these perks does. This says what to do about it ("needs Loyalty", "switch to Loyalty"), or is empty when nothing is missing.
     * Looks at what the active enchantments do, so one from another mod that works like Loyalty or Riptide counts too.
     */
    public String missing(ItemStack stack) {
        return switch (this) {
            case SWIFT_RETURN -> missing(stack, EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, Enchantments.LOYALTY, "Loyalty");
            case RIPTIDE_MASTERY -> missing(stack, EnchantmentEffectComponents.TRIDENT_SPIN_ATTACK_STRENGTH, Enchantments.RIPTIDE, "Riptide");
            default -> "";
        };
    }

    private static String missing(ItemStack stack, DataComponentType<?> effect, ResourceKey<Enchantment> enchantment, String name) {
        if (EnchantmentHelper.has(stack, effect)) return "";
        return (EnchantSwitch.isSpare(stack, enchantment) ? "switch to " : "needs ") + name;
    }

    /** Switched on, and the trident has the active enchantment for it. The icon is colored then. */
    public boolean isReady(ItemStack stack) {
        return isOn(stack) && missing(stack).isEmpty();
    }

    // ---------------- Numbers ----------------

    /**
     * This perk's main number at a trident level, from the config, as a share (0.10 = 10%): swimming speed, damage,
     * return time saved, damage and Riptide distance. 0 below the unlock level.
     */
    double value(int level) {
        return switch (this) {
            case TIDAL_THRUST -> steps(level, ToolConfig.TIDAL_THRUST_LEVELS.get(), ToolConfig.TIDAL_THRUST_SPEED.get());
            case STORM_CHANNEL -> steps(level, ToolConfig.STORM_CHANNEL_LEVELS.get(), ToolConfig.STORM_CHANNEL_DAMAGE.get());
            // Never more than 90%, whatever the config says: that is already 10 times as fast.
            case SWIFT_RETURN -> Math.min(0.9, steps(level, ToolConfig.SWIFT_RETURN_LEVELS.get(), ToolConfig.SWIFT_RETURN_REDUCTION.get()));
            case AQUA_AFFINITY -> level >= unlockLevel() ? ToolConfig.AQUA_AFFINITY_DAMAGE.get() : 0;
            case RIPTIDE_MASTERY -> level >= unlockLevel() ? ToolConfig.RIPTIDE_MASTERY_DISTANCE.get() : 0;
        };
    }

    private static double steps(int level, List<?> levels, List<?> values) {
        return SpearPerk.valueAt(level, levels, values, 0);
    }

    /** The perk's number for this trident: 0 when it's locked or switched off. */
    public double valueFor(ItemStack trident) {
        return isOn(trident) ? value(ToolProgression.getLevel(trident)) : 0;
    }

    // ---------------- Texts ----------------

    /** The number next to the icon. */
    public String iconText(ItemStack stack) {
        String number = ToolProgression.percent(value(ToolProgression.getLevel(stack)));
        return (this == SWIFT_RETURN ? "-" : "+") + number;
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String number = ToolProgression.percent(value(ToolProgression.getLevel(stack)));
        String what = switch (this) {
            case TIDAL_THRUST -> "+" + number + " swimming speed";
            case STORM_CHANNEL -> "+" + number + " damage while rain falls on you";
            case SWIFT_RETURN -> "returns in " + number + " less time";
            case AQUA_AFFINITY -> "+" + ToolProgression.percent(ToolConfig.AQUA_AFFINITY_ATTACK_SPEED.get())
                    + " attack speed and +" + number + " damage underwater";
            case RIPTIDE_MASTERY -> "+" + number + " Riptide power, " + ToolProgression.percent(ToolConfig.RIPTIDE_MASTERY_DURABILITY_SAVING.get())
                    + " chance to use no durability";
        };
        String missing = missing(stack);
        if (!missing.isEmpty()) what += " (" + missing + ")";
        boolean on = isOn(stack);
        return Component.literal(displayName + (on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on && missing.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed() || level < unlockLevel()) return "";
        if (oldLevel < unlockLevel()) return " " + displayName + " unlocked!";
        return value(level) > value(oldLevel)
                ? " " + displayName + ": " + (this == SWIFT_RETURN ? "-" : "+") + ToolProgression.percent(value(level)) + "!" : "";
    }
}
