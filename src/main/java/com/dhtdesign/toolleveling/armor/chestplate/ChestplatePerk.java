package com.dhtdesign.toolleveling.armor.chestplate;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The five special perks of chestplates, in the order they unlock. Only Shockwave has a switch in Gear Settings.
 * What they do is in ChestplateEvents, except Purity: that is in ShorterEffects.
 */
public enum ChestplatePerk implements PerkSwitch {
    /** Has two stages, see environmentalStage. The short name is for the Tool Settings row, where the full name doesn't fit. */
    ENVIRONMENTAL_PROTECTION("Environmental Protection", "Env. Protection", "environmental_protection"),
    PURITY("Purity", "Purity", "purity"),
    GUARDIAN("Guardian", "Guardian", "guardian"),
    SHOCKWAVE("Shockwave", "Shockwave", "shockwave", ModComponents.SHOCKWAVE),
    LAST_STAND("Last Stand", "Last Stand", "last_stand");

    public final String displayName;
    public final String shortName;
    /** The icon in the tooltip and in Tool Settings is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the chestplate: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Gear Settings. */
    ChestplatePerk(String displayName, String shortName, String icon) {
        this(displayName, shortName, icon, null);
    }

    /** A perk with a switch in Gear Settings. */
    ChestplatePerk(String displayName, String shortName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.shortName = shortName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case ENVIRONMENTAL_PROTECTION -> ToolConfig.ENVIRONMENTAL_PROTECTION_ENABLED.get();
            case PURITY -> ToolConfig.PURITY_ENABLED.get();
            case GUARDIAN -> ToolConfig.GUARDIAN_ENABLED.get();
            case SHOCKWAVE -> ToolConfig.SHOCKWAVE_ENABLED.get();
            case LAST_STAND -> ToolConfig.LAST_STAND_ENABLED.get();
        };
    }

    /** The chestplate level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case ENVIRONMENTAL_PROTECTION -> Math.min(ToolConfig.ENVIRONMENTAL_FIRST_LEVEL.get(), ToolConfig.ENVIRONMENTAL_PROTECTION_LEVEL.get());
            case PURITY -> ToolConfig.PURITY_LEVEL.get();
            case GUARDIAN -> ToolConfig.GUARDIAN_LEVEL.get();
            case SHOCKWAVE -> ToolConfig.SHOCKWAVE_LEVEL.get();
            case LAST_STAND -> ToolConfig.LAST_STAND_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return isChestplate(stack) && ToolConfig.isLoaded() && allowed()
                && ToolProgression.getLevel(stack) >= unlockLevel();
    }

    /** Does it have a switch in Gear Settings? If not, it is always active once unlocked. */
    public boolean canSwitch() {
        return component != null;
    }

    /** Unlocked, and not switched off. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && (!canSwitch() || stack.getOrDefault(component.get(), true));
    }

    /** Is the player wearing a chestplate with this perk, switched on and not broken? */
    public boolean worksFor(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        return isOn(worn) && !ToolProgression.isBroken(worn);
    }

    /** Environmental Protection at this level: 0 = nothing, 1 = weaker, only cactus, berry bushes and freezing, 2 = everything. */
    public static int environmentalStage(int level) {
        if (level >= ToolConfig.ENVIRONMENTAL_PROTECTION_LEVEL.get()) return 2;
        return level >= ToolConfig.ENVIRONMENTAL_FIRST_LEVEL.get() ? 1 : 0;
    }

    // ---------------- Tool Settings ----------------

    public static boolean isChestplate(ItemStack stack) {
        return ArmorPiece.of(stack) == Chestplate.INSTANCE;
    }

    /**
     * The item Tool Settings is about: the one in your main hand, or the chestplate you wear when that hand is empty.
     * The screen and the server both ask this, so they always mean the same item.
     */
    public static ItemStack settingsItem(Player player) {
        ItemStack held = player.getMainHandItem();
        return held.isEmpty() ? player.getItemBySlot(EquipmentSlot.CHEST) : held;
    }

    /** True for items that show the chestplate rows in Tool Settings. */
    public static boolean hasSettings(ItemStack stack) {
        return isChestplate(stack) || FlightEvents.hasFlight(stack);
    }

    /** Called from the Tool Settings screen: switches this perk on/off. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack stack = settingsItem(player);
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Texts ----------------

    /** 3.0 -> "3", 2.5 -> "2.5". */
    private static String number(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private static String hearts() {
        double hearts = ToolConfig.GUARDIAN_ABSORPTION.get() / 2.0;
        return number(hearts) + (hearts == 1 ? " heart" : " hearts");
    }

    /** The number next to the icon in the tooltip, or nothing. */
    String iconText() {
        return switch (this) {
            case ENVIRONMENTAL_PROTECTION, PURITY, SHOCKWAVE -> "";
            case GUARDIAN -> number(ToolConfig.GUARDIAN_ABSORPTION.get() / 2.0); // hearts
            case LAST_STAND -> "-" + ToolProgression.percent(ToolConfig.LAST_STAND_DAMAGE_REDUCTION.get());
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl lines, and for the hover text in Tool Settings. */
    public String description(int level) {
        return switch (this) {
            case ENVIRONMENTAL_PROTECTION -> environmentalStage(level) == 1
                    ? ToolProgression.percent(ToolConfig.ENVIRONMENTAL_FIRST_REDUCTION.get()) + " less damage from cactus, berry bushes and freezing"
                    : "no damage from magma, cactus, berry bushes and freezing";
            case PURITY -> "Poison and Wither end " + ToolProgression.percent(ToolConfig.PURITY_REDUCTION.get()) + " sooner";
            case GUARDIAN -> "a barrier absorbs " + hearts() + ", back after " + ToolConfig.GUARDIAN_RECHARGE_TIME.get() + "s without damage";
            case SHOCKWAVE -> "when an attack breaks the Guardian barrier, mobs within " + SpearPerk.blocks(ToolConfig.SHOCKWAVE_RADIUS.get()) + " are knocked back";
            case LAST_STAND -> "under " + ToolProgression.percent(ToolConfig.LAST_STAND_HEALTH_THRESHOLD.get())
                    + " health, take " + ToolProgression.percent(ToolConfig.LAST_STAND_DAMAGE_REDUCTION.get()) + " less damage for "
                    + ToolConfig.LAST_STAND_DURATION.get() + "s (every " + ToolConfig.LAST_STAND_COOLDOWN.get() + "s)";
        };
    }

    /** A second line for Environmental Protection once it is complete, for the others nothing. */
    public String extraDescription(int level) {
        if (this != ENVIRONMENTAL_PROTECTION || environmentalStage(level) != 2) return "";
        return "Fire -" + ToolProgression.percent(ToolConfig.ENVIRONMENTAL_FIRE_REDUCTION.get())
                + ", lava -" + ToolProgression.percent(ToolConfig.ENVIRONMENTAL_LAVA_REDUCTION.get())
                + ", burning time -" + ToolProgression.percent(ToolConfig.ENVIRONMENTAL_BURN_TIME_REDUCTION.get());
    }

    /** The Ctrl lines in the tooltip. */
    public void addTooltip(ItemStack stack, List<Component> lines) {
        if (!isUnlocked(stack)) return;
        boolean on = isOn(stack);
        ChatFormatting color = on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY;
        int level = ToolProgression.getLevel(stack);
        lines.add(Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + description(level)).withStyle(color));
        String extra = extraDescription(level);
        if (!extra.isEmpty()) lines.add(Component.literal("  " + extra).withStyle(color));
    }

    /** What a level-up message adds for this perk, or nothing. */
    String levelUpMessage(int oldLevel, int level) {
        if (!allowed()) return "";
        if (this == ENVIRONMENTAL_PROTECTION && environmentalStage(oldLevel) == 1 && environmentalStage(level) == 2) {
            return " Environmental Protection improved!";
        }
        return oldLevel < unlockLevel() && level >= unlockLevel() ? " " + displayName + " unlocked!" : "";
    }
}
