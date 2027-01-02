package com.dhtdesign.toolleveling.armor.chestplate;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * Leveling chestplate. Gets the shared armor rules from ArmorPiece / ArmorEvents, plus its own perks:
 * - Levels 5 and 15: Environmental Protection, first weaker and only for cactus, berry bushes and freezing.
 * - Level 20: Purity, Poison and Wither end sooner.
 * - Level 30: Guardian, a barrier of extra hearts that comes back when you take no damage for a while.
 * - Level 40: Shockwave, when an attack breaks that barrier it knocks the mobs around you back.
 * - Level 50: Last Stand, less damage for a while when your health gets low.
 * Levels, switches and texts are in ChestplatePerk, what the perks do is in ChestplateEvents.
 */
public class Chestplate extends ArmorPiece {

    public static final Chestplate INSTANCE = new Chestplate();

    /** The id of the shorter burning (StatsTooltip hides its text line, the Ctrl text explains it). */
    public static final Identifier BURN_TIME_ID = ToolLeveling.id("chestplate_burn_time");

    private static final List<Item> TIERS = List.of(
            Items.LEATHER_CHESTPLATE, Items.COPPER_CHESTPLATE, Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE);

    @Override
    public List<Item> tiers() {
        return TIERS;
    }

    @Override
    public EquipmentSlot slot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public String name() {
        return "chestplate";
    }

    /** Fire goes out sooner. ArmorEvents only calls this while the chestplate isn't broken. */
    @Override
    public void addSpecialModifiers(ItemAttributeModifierEvent event, ItemStack stack, ToolProgress progress) {
        double reduction = ToolConfig.ENVIRONMENTAL_BURN_TIME_REDUCTION.get();
        if (reduction <= 0 || !ChestplatePerk.ENVIRONMENTAL_PROTECTION.isOn(stack)
                || ChestplatePerk.environmentalStage(ToolProgression.getLevel(stack)) < 2) return;
        // MULTIPLIED_TOTAL: half of what is left after Fire Protection, so the two together never reach zero.
        event.addModifier(Attributes.BURNING_TIME,
                new AttributeModifier(BURN_TIME_ID, -reduction, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                EquipmentSlotGroup.CHEST);
    }

    @Override
    public void addPerkIcons(ItemStack stack, BiConsumer<String, String> icons) {
        for (ChestplatePerk perk : ChestplatePerk.values()) {
            if (perk.isUnlocked(stack)) icons.accept(perk.icon + (perk.isOn(stack) ? "_on" : "_off"), perk.iconText());
        }
    }

    @Override
    public void addSpecialTooltip(ItemStack stack, ToolProgress progress, List<Component> lines) {
        for (ChestplatePerk perk : ChestplatePerk.values()) perk.addTooltip(stack, lines);
    }

    @Override
    public String specialLevelUpMessage(ItemStack stack, int oldLevel, int newLevel) {
        StringBuilder message = new StringBuilder();
        for (ChestplatePerk perk : ChestplatePerk.values()) message.append(perk.levelUpMessage(oldLevel, newLevel));
        return message.toString();
    }
}
