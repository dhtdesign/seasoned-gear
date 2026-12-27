package com.dhtdesign.toolleveling.armor;

import com.dhtdesign.toolleveling.armor.boots.Boots;
import com.dhtdesign.toolleveling.armor.chestplate.Chestplate;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.config.ToolConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * What every leveling armor piece has in common. Each piece (Helmet, Chestplate, Leggings, Boots)
 * has its own file that extends this one, so it can get its own perks later.
 *
 * Shared rules (see ArmorEvents): XP from damage taken and from mobs you kill, the durability perk at
 * levels ending in 5, +armor/toughness at levels ending in 0, and the same tiers and upgrade as tools.
 */
public abstract class ArmorPiece {

    /** Upgrade order: copper, iron, diamond, netherite (gold skipped, like tools). */
    public abstract List<Item> tiers();

    /** Where the piece is worn. */
    public abstract EquipmentSlot slot();

    /** Short lowercase name, used for ids ("helmet"). */
    public abstract String name();

    // ---------- Hooks for piece-only perks. They do nothing unless a piece overrides them. ----------

    /** Extra attribute bonuses only this piece gets (e.g. more health, faster walking). */
    public void addSpecialModifiers(ItemAttributeModifierEvent event, ItemStack stack, ToolProgress progress) {
    }

    /** Extra tooltip lines for this piece's own perks. They show with the other perks while Ctrl is held. */
    public void addSpecialTooltip(ItemStack stack, ToolProgress progress, List<Component> lines) {
    }

    /**
     * The icons of this piece's unlocked perks, for the row under the item name (see client/StatsTooltip).
     * Call icons.accept(name, text) for each one: the name of its picture in textures/gui/sprites/tooltip, and the number next to it (or "").
     */
    public void addPerkIcons(ItemStack stack, BiConsumer<String, String> icons) {
    }

    /** A perk that is always active, for Tool Settings: icon is the name of its picture, allowed is false when the config turned it off. */
    public record PassivePerk(String name, String icon, int level, boolean allowed, String description) {
    }

    /** This piece's own perks that have no switch, locked ones too. */
    public List<PassivePerk> passivePerks() {
        return List.of();
    }

    /**
     * A perk with a switch in Gear Settings. icon: its picture is icon_on / icon_off in textures/gui/sprites/tooltip.
     * component is saved on the item: false = switched off, missing or true = on.
     */
    public record SwitchPerk(String name, String icon, Supplier<DataComponentType<Boolean>> component,
                             Supplier<Integer> level, Supplier<Boolean> allowed, Supplier<String> description) {
    }

    /** This piece's own perks with a switch, locked ones too. (Chestplate, boots and Night Vision have their own way.) */
    public List<SwitchPerk> switchPerks() {
        return List.of();
    }

    /** Extra text for the level-up message, e.g. " Night vision unlocked!". Empty = nothing. */
    public String specialLevelUpMessage(ItemStack stack, int oldLevel, int newLevel) {
        return "";
    }

    // ---------- Helpers for those perks ----------

    /** Has this item reached the level a perk needs? (Used for the tooltip: a broken piece still lists its perks.) */
    protected boolean unlocked(ItemStack stack, int perkLevel) {
        return of(stack) == this && ToolConfig.isLoaded() && ToolProgression.getLevel(stack) >= perkLevel;
    }

    /** Is the player wearing this piece, not broken, at the level the perk needs? */
    protected boolean perkWorks(Player player, int perkLevel) {
        ItemStack worn = player.getItemBySlot(slot());
        return unlocked(worn, perkLevel) && !ToolProgression.isBroken(worn);
    }

    /** Unlocked on this item and allowed by the config. */
    public boolean isUnlocked(ItemStack stack, SwitchPerk perk) {
        return unlocked(stack, perk.level().get()) && perk.allowed().get();
    }

    /** Unlocked, and not switched off. */
    public boolean isOn(ItemStack stack, SwitchPerk perk) {
        return isUnlocked(stack, perk) && stack.getOrDefault(perk.component().get(), true);
    }

    /** Is the player wearing this piece with the perk on, and is it not broken? */
    protected boolean worksFor(Player player, SwitchPerk perk) {
        ItemStack worn = player.getItemBySlot(slot());
        return isOn(worn, perk) && !ToolProgression.isBroken(worn);
    }

    /** Called from the Gear Settings screen: the item in your hand, or the worn piece when that hand is empty. */
    public void toggle(ServerPlayer player, SwitchPerk perk) {
        ItemStack held = player.getMainHandItem();
        ItemStack stack = held.isEmpty() ? player.getItemBySlot(slot()) : held;
        if (!isUnlocked(stack, perk)) return;
        boolean nowOn = !isOn(stack, perk);
        stack.set(perk.component().get(), nowOn);
        player.sendSystemMessage(Component.literal(perk.name() + ": " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /** Its icon for addPerkIcons, colored or gray. */
    protected void addIcon(ItemStack stack, SwitchPerk perk, BiConsumer<String, String> icons) {
        if (isUnlocked(stack, perk)) icons.accept(perk.icon() + (isOn(stack, perk) ? "_on" : "_off"), "");
    }

    /** Its line for addSpecialTooltip. */
    protected void addLine(ItemStack stack, SwitchPerk perk, List<Component> lines) {
        if (!isUnlocked(stack, perk)) return;
        boolean on = isOn(stack, perk);
        lines.add(Component.literal(perk.name() + (on ? " (ON): " : " (OFF): ") + perk.description().get())
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }

    /** Did this level-up just reach perkLevel? */
    protected static boolean justReached(int perkLevel, int oldLevel, int newLevel) {
        return oldLevel < perkLevel && newLevel >= perkLevel;
    }

    // ---------- Lookup ----------

    /** All four pieces. (A method, not a field, so the classes can load in any order.) */
    public static List<ArmorPiece> all() {
        return List.of(Helmet.INSTANCE, Chestplate.INSTANCE, Leggings.INSTANCE, Boots.INSTANCE);
    }

    /** Every armor item with its piece, so forItem doesn't have to search. Made the first time it's needed. */
    private static class Pieces {
        private static final Map<Item, ArmorPiece> BY_ITEM = new HashMap<>();

        static {
            for (ArmorPiece piece : all()) {
                for (Item item : piece.tiers()) BY_ITEM.put(item, piece);
            }
        }
    }

    /** The piece this item belongs to, or null if it isn't leveling armor. */
    public static ArmorPiece forItem(Item item) {
        return Pieces.BY_ITEM.get(item);
    }

    public static ArmorPiece of(ItemStack stack) {
        return stack.isEmpty() ? null : forItem(stack.getItem());
    }
}
