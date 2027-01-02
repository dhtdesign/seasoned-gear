package com.dhtdesign.toolleveling.tools.bow;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The six special perks of bows. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * Crossbows don't get these. What they do is in BowPerkEvents (faster draw of Quick Nock: BowEvents, walking speed of
 * Mobile Archer: client/bow/MobileArcher).
 */
public enum BowPerk implements PerkSwitch {
    STEADY_AIM("Steady Aim", "steady_aim"),
    MOBILE_ARCHER("Mobile Archer", "mobile_archer"),
    LONGSHOT("Longshot", "longshot"),
    HUNTERS_MARK("Hunter's Mark", "hunters_mark", ModComponents.HUNTERS_MARK),
    QUICK_NOCK("Quick Nock", "quick_nock"),
    RICOCHET("Ricochet", "ricochet", ModComponents.RICOCHET);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the bow: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    BowPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    BowPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case STEADY_AIM -> ToolConfig.STEADY_AIM_ENABLED.get();
            case MOBILE_ARCHER -> ToolConfig.MOBILE_ARCHER_ENABLED.get();
            case LONGSHOT -> ToolConfig.LONGSHOT_ENABLED.get();
            case HUNTERS_MARK -> ToolConfig.HUNTERS_MARK_ENABLED.get();
            case QUICK_NOCK -> ToolConfig.QUICK_NOCK_ENABLED.get();
            case RICOCHET -> ToolConfig.RICOCHET_ENABLED.get();
        };
    }

    /** The bow level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case STEADY_AIM -> SpearPerk.firstLevel(ToolConfig.STEADY_AIM_LEVELS.get());
            case MOBILE_ARCHER -> SpearPerk.firstLevel(ToolConfig.MOBILE_ARCHER_LEVELS.get());
            case LONGSHOT -> SpearPerk.firstLevel(ToolConfig.LONGSHOT_LEVELS.get());
            case HUNTERS_MARK -> SpearPerk.firstLevel(ToolConfig.HUNTERS_MARK_LEVELS.get());
            case QUICK_NOCK -> ToolConfig.QUICK_NOCK_LEVEL.get();
            case RICOCHET -> ToolConfig.RICOCHET_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isNormalBow(stack) && ToolConfig.isLoaded() && allowed()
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

    /** Called from the Tool Settings screen: switches this perk on/off on the held bow. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Numbers ----------------

    /**
     * This perk's main number at a bow level, from the config: spread taken away (0.10 = 10%), share of the walking speed you keep,
     * most extra damage, seconds of highlight, share of the draw time saved and chance to bounce. 0 below the unlock level.
     */
    private double value(int level) {
        return switch (this) {
            case STEADY_AIM -> Math.min(1, steps(level, ToolConfig.STEADY_AIM_LEVELS.get(), ToolConfig.STEADY_AIM_REDUCTION.get()));
            case MOBILE_ARCHER -> Math.min(1, steps(level, ToolConfig.MOBILE_ARCHER_LEVELS.get(), ToolConfig.MOBILE_ARCHER_SPEED.get()));
            case LONGSHOT -> steps(level, ToolConfig.LONGSHOT_LEVELS.get(), ToolConfig.LONGSHOT_DAMAGE.get());
            case HUNTERS_MARK -> steps(level, ToolConfig.HUNTERS_MARK_LEVELS.get(), ToolConfig.HUNTERS_MARK_SECONDS.get());
            case QUICK_NOCK -> level >= unlockLevel() ? ToolConfig.QUICK_NOCK_REDUCTION.get() : 0;
            case RICOCHET -> level >= unlockLevel() ? ToolConfig.RICOCHET_CHANCE.get() : 0;
        };
    }

    private static double steps(int level, List<?> levels, List<?> values) {
        return SpearPerk.valueAt(level, levels, values, 0);
    }

    /** The perk's number for this bow: 0 when it's locked or switched off. */
    public double valueFor(ItemStack bow) {
        return isOn(bow) ? value(ToolProgression.getLevel(bow)) : 0;
    }

    // ---------------- Texts ----------------

    /** The number next to the icon. */
    public String iconText(ItemStack stack) {
        return valueText(ToolProgression.getLevel(stack));
    }

    private String valueText(int level) {
        double value = value(level);
        return switch (this) {
            case STEADY_AIM, QUICK_NOCK -> "-" + ToolProgression.percent(value);
            case MOBILE_ARCHER, RICOCHET -> ToolProgression.percent(value);
            case LONGSHOT -> "+" + ToolProgression.percent(value);
            case HUNTERS_MARK -> SpearPerk.number(value) + "s";
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        double value = value(level);
        String percent = ToolProgression.percent(value);
        return switch (this) {
            case STEADY_AIM -> percent + " less arrow spread at full draw";
            case MOBILE_ARCHER -> "you keep " + percent + " of your speed while drawing";
            case LONGSHOT -> "up to +" + percent + " damage at " + SpearPerk.number(ToolConfig.LONGSHOT_MAX_DISTANCE.get()) + " blocks, at full draw";
            case HUNTERS_MARK -> "fully drawn hits outline hostile mobs for " + SpearPerk.number(value) + " seconds, only for you";
            case QUICK_NOCK -> "killing a hostile mob makes your next draw " + percent + " shorter";
            case RICOCHET -> percent + " chance that a fully drawn hit bounces to another hostile mob";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /**
     * What a level-up message adds for all perks together. At level 45 five of them change at once, which wouldn't fit on
     * the screen: from three on, the ones that only got better are counted instead of named.
     */
    public static String levelUpMessages(int oldLevel, int level) {
        StringBuilder message = new StringBuilder();
        List<BowPerk> better = new ArrayList<>();
        for (BowPerk perk : values()) {
            if (!perk.allowed() || level < perk.unlockLevel()) continue;
            if (oldLevel < perk.unlockLevel()) message.append(" ").append(perk.displayName).append(" unlocked!");
            else if (perk.value(level) > perk.value(oldLevel)) better.add(perk);
        }
        if (better.size() > 2) return message + " " + better.size() + " bow perks improved!";
        for (BowPerk perk : better) message.append(" ").append(perk.displayName).append(": ").append(perk.valueText(level)).append("!");
        return message.toString();
    }
}
