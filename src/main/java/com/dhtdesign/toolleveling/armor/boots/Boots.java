package com.dhtdesign.toolleveling.armor.boots;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * Leveling boots. Gets the shared armor rules from ArmorPiece / ArmorEvents, plus its own perks:
 * - Level 5: Soft Landing, less fall damage. Level 15: Lightfoot, higher jumps. Level 25: Steady Footing, less knockback.
 *   These three get stronger at later levels, and are done with Minecraft's own attributes here.
 * - Level 35: Air Step, a second jump in the air. Level 50: Windrunner, a dash in the air. See BootsMoves.
 * Levels, switches and texts are in BootsPerk. (Step Assist is an upgrade card: see upgrade/stepassist/StepAssist.)
 */
public class Boots extends ArmorPiece {

    public static final Boots INSTANCE = new Boots();

    /** The ids of our attribute bonuses (StatsTooltip hides their text lines, the Ctrl text explains them). */
    public static final Identifier FALL_DAMAGE_ID = Identifier.fromNamespaceAndPath("toolleveling", "boots_fall_damage");
    public static final Identifier JUMP_ID = Identifier.fromNamespaceAndPath("toolleveling", "boots_jump");
    public static final Identifier KNOCKBACK_ID = Identifier.fromNamespaceAndPath("toolleveling", "boots_knockback");

    private static final List<Item> TIERS = List.of(
            Items.LEATHER_BOOTS, Items.COPPER_BOOTS, Items.IRON_BOOTS, Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS);

    @Override
    public List<Item> tiers() {
        return TIERS;
    }

    @Override
    public EquipmentSlot slot() {
        return EquipmentSlot.FEET;
    }

    @Override
    public String name() {
        return "boots";
    }

    /** ArmorEvents only calls this while the boots aren't broken. */
    @Override
    public void addSpecialModifiers(ItemAttributeModifierEvent event, ItemStack stack, ToolProgress progress) {
        // Fall damage is made smaller before Feather Falling takes its share of what is left.
        if (BootsPerk.SOFT_LANDING.isOn(stack)) {
            add(event, Attributes.FALL_DAMAGE_MULTIPLIER, FALL_DAMAGE_ID, -BootsPerk.SOFT_LANDING.amount(stack),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
        // Jump Boost comes on top of this.
        if (BootsPerk.LIGHTFOOT.isOn(stack)) {
            add(event, Attributes.JUMP_STRENGTH, JUMP_ID, extraJumpStrength(BootsPerk.LIGHTFOOT.amount(stack)),
                    AttributeModifier.Operation.ADD_VALUE);
        }
        // Adds up with the knockback resistance netherite has of its own.
        if (BootsPerk.STEADY_FOOTING.isOn(stack)) {
            add(event, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, BootsPerk.STEADY_FOOTING.amount(stack),
                    AttributeModifier.Operation.ADD_VALUE);
        }
    }

    private static void add(ItemAttributeModifierEvent event, Holder<Attribute> attribute, Identifier id, double amount,
                            AttributeModifier.Operation operation) {
        if (amount != 0) event.addModifier(attribute, new AttributeModifier(id, amount, operation), EquipmentSlotGroup.FEET);
    }

    // ---------- Lightfoot: from "45% higher" to jump strength ----------

    /** How high a jump with this strength goes, in blocks, worked out tick by tick like the game does. */
    private static double jumpHeight(double strength) {
        double height = 0;
        for (double speed = strength; speed > 0; speed = (speed - 0.08) * 0.98) height += speed;
        return height;
    }

    /**
     * Jump strength is the speed you leave the ground with, and the height grows faster than that speed. So we search for
     * the strength that gives exactly the height we want: each step halves the range it can be in.
     */
    private static double extraJumpStrength(double extraHeight) {
        double normal = Attributes.JUMP_STRENGTH.value().getDefaultValue();
        double wanted = jumpHeight(normal) * (1 + extraHeight);
        double low = normal;
        double high = normal * (1 + extraHeight); // this much more speed always goes higher than wanted
        for (int i = 0; i < 20; i++) {
            double middle = (low + high) / 2;
            if (jumpHeight(middle) < wanted) low = middle;
            else high = middle;
        }
        return high - normal;
    }

    // ---------- Texts ----------

    @Override
    public void addPerkIcons(ItemStack stack, BiConsumer<String, String> icons) {
        for (BootsPerk perk : BootsPerk.values()) {
            if (perk.isUnlocked(stack)) icons.accept(perk.icon + (perk.isOn(stack) ? "_on" : "_off"), perk.iconText(stack));
        }
    }

    @Override
    public void addSpecialTooltip(ItemStack stack, ToolProgress progress, List<Component> lines) {
        for (BootsPerk perk : BootsPerk.values()) perk.addTooltip(stack, lines);
    }

    @Override
    public String specialLevelUpMessage(ItemStack stack, int oldLevel, int newLevel) {
        StringBuilder message = new StringBuilder();
        for (BootsPerk perk : BootsPerk.values()) message.append(perk.levelUpMessage(oldLevel, newLevel));
        return message.toString();
    }
}
