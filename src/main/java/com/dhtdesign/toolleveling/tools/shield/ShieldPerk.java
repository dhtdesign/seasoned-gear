package com.dhtdesign.toolleveling.tools.shield;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The five special perks of shields, in the order they unlock. What they do:
 * - Quick Guard, Unshaken, Thorns: ShieldEvents
 * - Shield Bash: ShieldBash
 * - Deflection: Deflection
 */
public enum ShieldPerk implements PerkSwitch {
    QUICK_GUARD("Quick Guard", "quick_guard"),
    UNSHAKEN("Unshaken", "unshaken"),
    THORNS("Thorns", "thorns"),
    SHIELD_BASH("Shield Bash", "shield_bash", ModComponents.SHIELD_BASH),
    DEFLECTION("Deflection", "deflection", ModComponents.DEFLECTION);

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the shield: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Gear Settings. */
    ShieldPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Gear Settings. */
    ShieldPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case QUICK_GUARD -> ToolConfig.QUICK_GUARD_ENABLED.get();
            case UNSHAKEN -> ToolConfig.UNSHAKEN_ENABLED.get();
            case THORNS -> ToolConfig.SHIELD_THORNS_ENABLED.get();
            case SHIELD_BASH -> ToolConfig.SHIELD_BASH_ENABLED.get();
            case DEFLECTION -> ToolConfig.DEFLECTION_ENABLED.get();
        };
    }

    /** The shield level that unlocks it. */
    public int unlockLevel() {
        return switch (this) {
            case QUICK_GUARD -> ToolConfig.QUICK_GUARD_LEVEL.get();
            case UNSHAKEN -> ToolConfig.UNSHAKEN_LEVEL.get();
            case THORNS -> ToolConfig.SHIELD_THORNS_LEVEL.get();
            case SHIELD_BASH -> ToolConfig.SHIELD_BASH_LEVEL.get();
            case DEFLECTION -> ToolConfig.DEFLECTION_LEVEL.get();
        };
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isShield(stack) && ToolConfig.isLoaded() && allowed()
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

    /** On, and the shield isn't broken. */
    public boolean works(ItemStack stack) {
        return isOn(stack) && !ToolProgression.isBroken(stack);
    }

    /** Is the player blocking right now with a shield that has this perk? */
    public boolean worksForBlocking(Player player) {
        ItemStack shield = player.getItemBlockingWith();
        return shield != null && works(shield);
    }

    /** Called from the Gear Settings screen: the shield in the main hand, or the offhand one when that hand is empty. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        ItemStack stack = held.isEmpty() ? player.getOffhandItem() : held;
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Texts ----------------

    /** What it does, with its numbers. For the Ctrl line, and for the hover text in Gear Settings. */
    public String description() {
        return switch (this) {
            case QUICK_GUARD -> "blocks the moment you raise it, without the short delay";
            case UNSHAKEN -> "axes disable it for " + ToolProgression.percent(ToolConfig.UNSHAKEN_REDUCTION.get()) + " less time";
            case THORNS -> "blocked attacks deal " + ToolProgression.percent(ToolConfig.SHIELD_THORNS_SHARE.get()) + " back to the attacker";
            case SHIELD_BASH -> "attack while blocking to knock mobs in front of you back (every "
                    + SpearPerk.number(ToolConfig.SHIELD_BASH_COOLDOWN.get()) + "s)";
            case DEFLECTION -> "blocked arrows, fireballs and other shots fly back at the shooter";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        boolean on = isOn(stack);
        return Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + description())
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        return allowed() && oldLevel < unlockLevel() && level >= unlockLevel() ? " " + displayName + " unlocked!" : "";
    }
}
