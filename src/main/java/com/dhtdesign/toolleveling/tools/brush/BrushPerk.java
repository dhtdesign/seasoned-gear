package com.dhtdesign.toolleveling.tools.brush;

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
 * The five special perks of brushes. Each one has its own unlock level and its own icon.
 * The ones you may want to turn off have a switch in Tool Settings, the others are always active.
 * What they do:
 * - Careful Excavation, Hidden Relics and Ancient Discovery: BrushEvents
 * - Artifact Hunter: ArtifactHunterLoot
 * - Archaeologist's Eye: client/brush/ArchaeologistsEye
 */
public enum BrushPerk implements PerkSwitch {
    CAREFUL_EXCAVATION("Careful Excavation", "careful_excavation"),
    ARCHAEOLOGISTS_EYE("Archaeologist's Eye", "archaeologists_eye", ModComponents.ARCHAEOLOGISTS_EYE),
    HIDDEN_RELICS("Hidden Relics", "hidden_relics"),
    ARTIFACT_HUNTER("Artifact Hunter", "artifact_hunter"),
    ANCIENT_DISCOVERY("Ancient Discovery", "ancient_discovery");

    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    public final String displayName;
    /** The icon is icon_on / icon_off in textures/gui/sprites/tooltip. */
    public final String icon;
    /** Saved on the brush: false = switched off. Missing or true = on. Null for a perk without a switch: that one is always active. */
    private final Supplier<DataComponentType<Boolean>> component;

    /** A perk that is always active once it is unlocked: it has no switch in Tool Settings. */
    BrushPerk(String displayName, String icon) {
        this(displayName, icon, null);
    }

    /** A perk with a switch in Tool Settings. */
    BrushPerk(String displayName, String icon, Supplier<DataComponentType<Boolean>> component) {
        this.displayName = displayName;
        this.icon = icon;
        this.component = component;
    }

    /** False when it's turned off in the config. */
    public boolean allowed() {
        return switch (this) {
            case CAREFUL_EXCAVATION -> ToolConfig.CAREFUL_EXCAVATION_ENABLED.get();
            case ARCHAEOLOGISTS_EYE -> ToolConfig.ARCHAEOLOGISTS_EYE_ENABLED.get();
            case HIDDEN_RELICS -> ToolConfig.HIDDEN_RELICS_ENABLED.get();
            case ARTIFACT_HUNTER -> ToolConfig.ARTIFACT_HUNTER_ENABLED.get();
            case ANCIENT_DISCOVERY -> ToolConfig.ANCIENT_DISCOVERY_ENABLED.get();
        };
    }

    /** The levels at which it unlocks and gets better. */
    private List<?> levels() {
        return switch (this) {
            case CAREFUL_EXCAVATION -> ToolConfig.CAREFUL_EXCAVATION_LEVELS.get();
            case ARCHAEOLOGISTS_EYE -> ToolConfig.ARCHAEOLOGISTS_EYE_LEVELS.get();
            case HIDDEN_RELICS -> ToolConfig.HIDDEN_RELICS_LEVELS.get();
            case ARTIFACT_HUNTER -> ToolConfig.ARTIFACT_HUNTER_LEVELS.get();
            case ANCIENT_DISCOVERY -> List.of(ToolConfig.ANCIENT_DISCOVERY_LEVEL.get());
        };
    }

    /** The brush level that unlocks it. */
    public int unlockLevel() {
        return SpearPerk.firstLevel(levels());
    }

    public boolean isUnlocked(ItemStack stack) {
        return ToolProgression.isBrush(stack) && ToolConfig.isLoaded() && allowed()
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

    /** On, and the brush isn't broken: the perk does its work. */
    public boolean works(ItemStack stack) {
        return isOn(stack) && !ToolProgression.isBroken(stack);
    }

    /** Called from the Tool Settings screen: switches this perk on/off on the held brush. */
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

    /** This perk's number at a brush level, from the config. A chance (0.10 = 10%), or blocks for Archaeologist's Eye. */
    double value(int level) {
        return switch (this) {
            case CAREFUL_EXCAVATION -> SpearPerk.valueAt(level, levels(), ToolConfig.CAREFUL_EXCAVATION_CHANCE.get(), 0);
            case ARCHAEOLOGISTS_EYE -> SpearPerk.valueAt(level, levels(), ToolConfig.ARCHAEOLOGISTS_EYE_RANGES.get(), 0);
            case HIDDEN_RELICS -> SpearPerk.valueAt(level, levels(), ToolConfig.HIDDEN_RELICS_CHANCE.get(), 0);
            case ARTIFACT_HUNTER -> SpearPerk.valueAt(level, levels(), ToolConfig.ARTIFACT_HUNTER_BONUS.get(), 0);
            case ANCIENT_DISCOVERY -> ToolConfig.ANCIENT_DISCOVERY_CHANCE.get();
        };
    }

    /** The perk's number for this brush: 0 when it's locked, switched off or the brush is broken. */
    public double valueFor(ItemStack brush) {
        return works(brush) ? value(ToolProgression.getLevel(brush)) : 0;
    }

    /** "IV" for the fourth step of the perk. Nothing for a perk with only one step. */
    private String rank(int level) {
        if (levels().size() < 2) return "";
        int rank = (int) levels().stream().filter(step -> level >= ((Number) step).intValue()).count();
        return " " + (rank < ROMAN.length ? ROMAN[rank] : String.valueOf(rank));
    }

    // ---------------- Texts ----------------

    /** The number next to the icon. */
    public String iconText(ItemStack stack) {
        double value = value(ToolProgression.getLevel(stack));
        return switch (this) {
            case CAREFUL_EXCAVATION, HIDDEN_RELICS, ANCIENT_DISCOVERY -> ToolProgression.percent(value);
            case ARCHAEOLOGISTS_EYE -> SpearPerk.number(value);
            case ARTIFACT_HUNTER -> "+" + ToolProgression.percent(value);
        };
    }

    /** What it does at a level, with its numbers. For the Ctrl line, and for the hover text in Tool Settings. */
    public String description(int level) {
        double value = value(level);
        return switch (this) {
            case CAREFUL_EXCAVATION -> ToolProgression.percent(value) + " chance to use no durability";
            case ARCHAEOLOGISTS_EYE -> "outlines suspicious blocks within " + SpearPerk.blocks(value);
            case HIDDEN_RELICS -> ToolProgression.percent(value) + " chance of an additional item";
            case ARTIFACT_HUNTER -> ToolProgression.percent(value) + " better chance of rare artifacts";
            case ANCIENT_DISCOVERY -> ToolProgression.percent(value) + " chance of an exclusive treasure";
        };
    }

    /** The Ctrl line in the tooltip. */
    public Component tooltipLine(ItemStack stack) {
        String what = description(ToolProgression.getLevel(stack));
        boolean on = isOn(stack);
        return Component.literal(displayName + rank(ToolProgression.getLevel(stack)) + (!canSwitch() ? ": " : on ? " (ON): " : " (OFF): ") + what)
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    /** What a level-up message adds for this perk, or nothing. */
    public String levelUpMessage(int oldLevel, int level) {
        if (!allowed() || level < unlockLevel()) return "";
        if (oldLevel < unlockLevel()) return " " + displayName + " unlocked!";
        return rank(level).equals(rank(oldLevel)) ? "" : " " + displayName + rank(level) + "!";
    }
}
