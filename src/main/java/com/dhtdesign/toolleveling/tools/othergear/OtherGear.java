package com.dhtdesign.toolleveling.tools.othergear;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.ArmorEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;

/**
 * "Other gear": tools, weapons and armor with durability that are not in the tier lists of ToolProgression. That is gear from other
 * mods, and Minecraft's wooden, golden and chainmail gear, maces, turtle helmets and elytra.
 * - One tier, level 0 to otherGearMaxLevel (50). Nothing to upgrade to.
 * - Levels ending in 5: more durability. Levels ending in 0: more armor and toughness, on armor only. The same numbers as other
 *   leveling items (durabilityBonus, armorPointsBonus, armorToughnessBonus). No other perks.
 * - Broken at a few uses left instead of disappearing (see limitDamage).
 *
 * otherGearEnabled switches all of this off, otherGearBlacklist leaves out whole mods or single items.
 * Not included: bows, shields, fishing rods and brushes from other mods. How the gear earns XP: OtherGearEvents, ArmorEvents and SwordEvents.
 */
public class OtherGear {

    private enum Kind { NONE, TOOL, ARMOR }

    // ---------------- Which items? ----------------

    /** What each item is, whatever the config says. This is asked many times per frame, so the answers are kept. */
    private static final Map<Item, Kind> KINDS = new ConcurrentHashMap<>();

    /** The blacklist from the config, and the same list as a set. A changed config gives a new list, and then the set is made again. */
    private record Blacklist(List<? extends String> source, Set<String> entries) {}
    private static volatile Blacklist blacklist = new Blacklist(List.of(), Set.of());

    /** Item tags were loaded again (a world opened, /reload): look at every item again. */
    static void forgetKinds() {
        KINDS.clear();
    }

    private static Kind kind(ItemStack stack) {
        if (stack.isEmpty() || !ToolConfig.isLoaded() || !ToolConfig.OTHER_GEAR_ENABLED.get()) return Kind.NONE;
        Item item = stack.getItem();
        Kind kind = KINDS.computeIfAbsent(item, OtherGear::findKind);
        return kind == Kind.NONE || isBlacklisted(item) ? Kind.NONE : kind;
    }

    private static Kind findKind(Item item) {
        if (ToolProgression.tierIndex(item) >= 0) return Kind.NONE; // has its own leveling
        if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ToolLeveling.MODID)) return Kind.NONE;

        ItemStack stack = item.getDefaultInstance();
        if (!stack.isDamageableItem()) return Kind.NONE; // nothing to gain without durability

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR) return Kind.ARMOR;

        // These would need XP rules of their own.
        if (item instanceof ProjectileWeaponItem || item instanceof ShieldItem || item instanceof FishingRodItem || item instanceof BrushItem
                || isIn(stack, Tags.Items.TOOLS_BOW) || isIn(stack, Tags.Items.TOOLS_CROSSBOW) || isIn(stack, Tags.Items.TOOLS_SHIELD)
                || isIn(stack, Tags.Items.TOOLS_FISHING_ROD) || isIn(stack, Tags.Items.TOOLS_BRUSH)) return Kind.NONE;

        boolean tool = stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON)
                || isIn(stack, ItemTags.PICKAXES) || isIn(stack, ItemTags.AXES) || isIn(stack, ItemTags.SHOVELS)
                || isIn(stack, ItemTags.HOES) || isShears(stack) || isMeleeTag(stack);
        return tool ? Kind.TOOL : Kind.NONE;
    }

    /** Item tags are only known once a world has loaded. Before that nothing is in a tag, and forgetKinds makes us look again. */
    private static boolean isIn(ItemStack stack, TagKey<Item> tag) {
        try {
            return stack.is(tag);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private static boolean isBlacklisted(Item item) {
        List<? extends String> source = ToolConfig.OTHER_GEAR_BLACKLIST.get();
        Blacklist current = blacklist;
        if (current.source() != source) {
            Set<String> entries = new HashSet<>();
            for (String entry : source) entries.add(entry.trim());
            current = new Blacklist(source, entries);
            blacklist = current;
        }
        if (current.entries().isEmpty()) return false;
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return current.entries().contains(id.getNamespace()) || current.entries().contains(id.toString());
    }

    /** Could this item level up as other gear, whatever the config says now? For lists that are made once, like the Mastery Tome recipe's. */
    public static boolean couldLevel(Item item) {
        return findKind(item) != Kind.NONE;
    }

    public static boolean isOtherGear(ItemStack stack) {
        return kind(stack) != Kind.NONE;
    }

    /** A tool or weapon (not armor). */
    public static boolean isTool(ItemStack stack) {
        return kind(stack) == Kind.TOOL;
    }

    /** A helmet, chestplate, leggings, boots, or an elytra. */
    public static boolean isArmor(ItemStack stack) {
        return kind(stack) == Kind.ARMOR;
    }

    /** Armor made for this slot. */
    public static boolean isArmorFor(ItemStack stack, EquipmentSlot slot) {
        if (!isArmor(stack)) return false;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == slot;
    }

    // ---------------- What kind of tool? ----------------

    private static boolean isMeleeTag(ItemStack stack) {
        return isIn(stack, ItemTags.SWORDS) || isIn(stack, ItemTags.SPEARS) || isIn(stack, Tags.Items.TOOLS_MACE) || isIn(stack, Tags.Items.TOOLS_TRIDENT);
    }

    /** A sword, spear, mace or trident: these need more XP per level, like the leveling swords. */
    public static boolean isMeleeWeapon(ItemStack stack) {
        return isTool(stack) && isMeleeTag(stack);
    }

    /** A spear, or something from another mod that works like one: it stabs, or charges while you hold right-click. */
    public static boolean isSpear(ItemStack stack) {
        return isTool(stack) && (stack.has(DataComponents.PIERCING_WEAPON) || stack.has(DataComponents.KINETIC_WEAPON));
    }

    static boolean isShears(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || isIn(stack, Tags.Items.TOOLS_SHEAR);
    }

    /** Works as a hoe. Tools that are several tools in one often only have the ability, not the tag. */
    static boolean isHoe(ItemStack stack) {
        return isIn(stack, ItemTags.HOES) || stack.canPerformAction(ItemAbilities.HOE_DIG);
    }

    /** Does it give armor points? (An elytra doesn't.) */
    public static boolean hasArmorPoints(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return modifiers != null && modifiers.modifiers().stream().anyMatch(entry -> entry.attribute().equals(Attributes.ARMOR));
    }

    /** The end of the XP line in the tooltip: how this item earns XP. */
    public static String howToEarnXp(ItemStack stack) {
        if (isArmor(stack)) return " (take damage, kill mobs)";
        if (isMeleeTag(stack)) return " (kill mobs)";
        if (isIn(stack, ItemTags.PICKAXES)) return " (mine ores and stone, kill mobs)";
        if (isIn(stack, ItemTags.AXES)) return " (chop trees, kill mobs)";
        if (isIn(stack, ItemTags.SHOVELS)) return " (dig natural blocks, kill mobs)";
        if (isIn(stack, ItemTags.HOES)) return " (harvest ripe crops, kill mobs)";
        if (isShears(stack)) return " (cut leaves, vines and cobwebs)";
        return " (mine, dig, chop, kill mobs)";
    }

    // ---------------- Durability ----------------

    /** How many uses are left when this item counts as broken. An elytra stops at 1, like it always does in Minecraft. */
    public static int brokenAt(ItemStack stack) {
        return stack.has(DataComponents.GLIDER) ? 1 : ToolProgression.brokenAt();
    }

    /**
     * An item is about to get this much damage in total (called by mixin/ItemStackMixin, whatever the reason for the wear is).
     * Other gear stops at its broken point, so it never disappears. Also shows the low durability warning.
     * Only for gear a player uses: mobs lose their golden helmets as usual, and hammers that wear out in crafting recipes still do.
     */
    public static int limitDamage(ItemStack stack, int newDamage, LivingEntity user) {
        if (!(user instanceof Player) || !isOtherGear(stack)) return newDamage;
        int damage = stack.getDamageValue();
        if (newDamage <= damage) return newDamage; // a repair

        int limited = Math.max(damage, Math.min(newDamage, stack.getMaxDamage() - brokenAt(stack)));
        if (limited > damage && user instanceof ServerPlayer player) {
            int before = stack.getMaxDamage() - damage;
            int after = stack.getMaxDamage() - limited;
            if (isArmor(stack)) ArmorEvents.warn(player, stack, after);
            else ToolProgression.warnDurability(player, stack, before, after);
        }
        return limited;
    }
}
