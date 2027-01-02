package com.dhtdesign.toolleveling.armor.boots;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The five special perks of boots. Lightfoot, Air Step and Windrunner have a switch in Gear Settings,
 * Soft Landing and Steady Footing are always active.
 * The first three grow at more than one level (see steps). They are attributes, see Boots.
 * Air Step and Windrunner are moves: client/boots/BootsMovement does the moving, BootsMoves is the server's part.
 */
public enum BootsPerk implements PerkSwitch {
    SOFT_LANDING("Soft Landing", "soft_landing"),
    LIGHTFOOT("Lightfoot", "lightfoot", ModComponents.LIGHTFOOT),
    STEADY_FOOTING("Steady Footing", "steady_footing"),
    AIR_STEP("Air Step", "air_step", ModComponents.AIR_STEP),
    WINDRUNNER("Windrunner", "windrunner", ModComponents.WINDRUNNER);

    public final String displayName;
    /** The icon in the tooltip and in Tool Settings is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the boots: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Gear Settings. */
    BootsPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Gear Settings. */
    BootsPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case SOFT_LANDING -> ToolConfig.SOFT_LANDING_ENABLED.get();
            case LIGHTFOOT -> ToolConfig.LIGHTFOOT_ENABLED.get();
            case STEADY_FOOTING -> ToolConfig.STEADY_FOOTING_ENABLED.get();
            case AIR_STEP -> ToolConfig.AIR_STEP_ENABLED.get();
            case WINDRUNNER -> ToolConfig.WINDRUNNER_ENABLED.get();
        };
    }

    /** The boots levels where this perk unlocks and gets stronger. */
    private List<?> levels() {
        return switch (this) {
            case SOFT_LANDING -> ToolConfig.SOFT_LANDING_LEVELS.get();
            case LIGHTFOOT -> ToolConfig.LIGHTFOOT_LEVELS.get();
            case STEADY_FOOTING -> ToolConfig.STEADY_FOOTING_LEVELS.get();
            case AIR_STEP -> List.of(ToolConfig.AIR_STEP_LEVEL.get());
            case WINDRUNNER -> List.of(ToolConfig.WINDRUNNER_LEVEL.get());
        };
    }

    /** How many of those levels are reached: 0 = still locked. */
    private int steps(int level) {
        int steps = 0;
        // The config file can hold any kind of number, so each one is read as a Number.
        for (Object needed : levels()) {
            if (level >= ((Number) needed).intValue()) steps++;
        }
        return steps;
    }

    /** The boots level that unlocks it. */
    public int unlockLevel() {
        int lowest = Integer.MAX_VALUE;
        for (Object level : levels()) lowest = Math.min(lowest, ((Number) level).intValue());
        return lowest;
    }

    public boolean isUnlocked(ItemStack stack) {
        return isBoots(stack) && ToolConfig.isLoaded() && allowed() && steps(ToolProgression.getLevel(stack)) > 0;
    }

    /** Does it have a switch in Gear Settings? If not, it is always active once unlocked. */
    public boolean canSwitch() {
        return component != null;
    }

    /** Unlocked, and not switched off. */
    public boolean isOn(ItemStack stack) {
        return isUnlocked(stack) && (!canSwitch() || stack.getOrDefault(component.get(), true));
    }

    /** Is the player wearing boots with this perk, switched on and not broken? */
    public boolean worksFor(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.FEET);
        return isOn(worn) && !ToolProgression.isBroken(worn);
    }

    /** Soft Landing, Lightfoot and Steady Footing: how much they do at this item's level. 0.15 = 15%. */
    public double amount(ItemStack stack) {
        return amountAt(ToolProgression.getLevel(stack));
    }

    private double amountAt(int level) {
        double perStep = switch (this) {
            case SOFT_LANDING -> ToolConfig.SOFT_LANDING_REDUCTION.get();
            case LIGHTFOOT -> ToolConfig.LIGHTFOOT_JUMP_HEIGHT.get();
            case STEADY_FOOTING -> ToolConfig.STEADY_FOOTING_RESISTANCE.get();
            case AIR_STEP, WINDRUNNER -> 0.0;
        };
        double amount = perStep * steps(level);
        return this == LIGHTFOOT ? amount : Math.min(1, amount); // nothing can be reduced by more than 100%
    }

    // ---------------- Tool Settings ----------------

    public static boolean isBoots(ItemStack stack) {
        return ArmorPiece.of(stack) == Boots.INSTANCE;
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the boots in your hand, or on the worn ones when that hand is empty. */
    @Override
    public void toggle(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        ItemStack stack = held.isEmpty() ? player.getItemBySlot(EquipmentSlot.FEET) : held;
        if (!canSwitch() || !isUnlocked(stack)) return;
        boolean nowOn = !isOn(stack);
        stack.set(component.get(), nowOn);
        player.sendSystemMessage(Component.literal(displayName + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    // ---------------- Texts ----------------

    /** The number next to the icon in the tooltip, or nothing. */
    String iconText(ItemStack stack) {
        return switch (this) {
            case SOFT_LANDING, STEADY_FOOTING -> "-" + ToolProgression.percent(amount(stack));
            case LIGHTFOOT -> "+" + ToolProgression.percent(amount(stack));
            case AIR_STEP, WINDRUNNER -> "";
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        return switch (this) {
            case SOFT_LANDING -> ToolProgression.percent(amountAt(level)) + " less fall damage";
            case LIGHTFOOT -> "jump " + ToolProgression.percent(amountAt(level)) + " higher";
            case STEADY_FOOTING -> ToolProgression.percent(amountAt(level)) + " less knockback";
            case AIR_STEP -> "press " + key("key.jump") + " in the air to jump again";
            case WINDRUNNER -> "press " + key("key.toolleveling.windrunner") + " in the air to dash, or to speed up an elytra (every "
                    + ToolConfig.WINDRUNNER_COOLDOWN.get() + "s)";
        };
    }

    /** The name of the button this key is set to, for example "Space". */
    private static String key(String name) {
        return Component.keybind(name).getString();
    }

    /** The Ctrl line in the tooltip. */
    public void addTooltip(ItemStack stack, List<Component> lines) {
        if (!isUnlocked(stack)) return;
        boolean on = isOn(stack);
        lines.add(Component.literal(displayName + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + description(ToolProgression.getLevel(stack)))
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }

    /** What a level-up message adds for this perk, or nothing. */
    String levelUpMessage(int oldLevel, int level) {
        if (!allowed()) return "";
        int before = steps(oldLevel);
        if (steps(level) <= before) return "";
        return " " + displayName + (before == 0 ? " unlocked!" : " improved!");
    }
}
