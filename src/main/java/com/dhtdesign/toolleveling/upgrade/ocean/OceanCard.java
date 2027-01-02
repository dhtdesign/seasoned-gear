package com.dhtdesign.toolleveling.upgrade.ocean;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/**
 * Ocean Card (any helmet, also from other mods). Always active, no switch:
 * - Your breath lasts oceanCardBreathBonus (100%) longer. That counts on top of everything else, so it also doubles Longer Breath and Respiration.
 * - You mine at normal speed underwater, like with Aqua Affinity.
 * - You move oceanCardSwimBonus (20%) faster in water.
 * All three use Minecraft's and NeoForge's own attributes, so they work the same on client and server.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class OceanCard {

    private static final Identifier BREATH_ID = id("ocean_card_breath");
    private static final Identifier BREATH_TOTAL_ID = id("ocean_card_breath_total");
    private static final Identifier MINING_ID = id("ocean_card_mining");
    private static final Identifier SWIMMING_ID = id("ocean_card_swimming");

    /** StatsTooltip hides these text lines, the card's icon and its Ctrl text say it instead. */
    public static final List<Identifier> MODIFIER_IDS = List.of(BREATH_ID, BREATH_TOTAL_ID, MINING_ID, SWIMMING_ID);

    private static Identifier id(String path) {
        return ToolLeveling.id(path);
    }

    /** Every item Minecraft or a mod counts as a helmet. */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.HEAD_ARMOR);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.OCEAN.get());
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!hasUpgrade(stack) || !ToolConfig.isLoaded() || !ToolConfig.OCEAN_CARD_ENABLED.get()) return;
        if (ToolProgression.isLevelingTool(stack) && ToolProgression.isBroken(stack)) return;

        // An oxygen bonus of b makes your breath last 1 + b times as long. To make that m times longer, whatever else is in b,
        // the bonus has to become m * (1 + b) - 1, which is (b + (m - 1) / m) * m: first add a part, then multiply everything.
        double longer = ToolConfig.OCEAN_CARD_BREATH_BONUS.get();
        if (longer > 0) {
            add(event, Attributes.OXYGEN_BONUS, BREATH_ID, longer / (1 + longer), AttributeModifier.Operation.ADD_VALUE);
            add(event, Attributes.OXYGEN_BONUS, BREATH_TOTAL_ID, longer, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
        // Underwater you mine at 20% speed. Aqua Affinity multiplies that by 5, so with both you would mine 5 times too fast.
        double slow = Attributes.SUBMERGED_MINING_SPEED.value().getDefaultValue();
        if (slow > 0 && slow < 1 && !hasFasterMining(stack)) {
            add(event, Attributes.SUBMERGED_MINING_SPEED, MINING_ID, 1 / slow - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
        double faster = ToolConfig.OCEAN_CARD_SWIM_BONUS.get();
        if (faster > 0) add(event, NeoForgeMod.SWIM_SPEED, SWIMMING_ID, faster, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void add(ItemAttributeModifierEvent event, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        event.addModifier(attribute, new AttributeModifier(id, amount, operation), EquipmentSlotGroup.HEAD);
    }

    /** Does an enchantment on this helmet already change the underwater mining speed? Aqua Affinity, or one like it from a mod. */
    private static boolean hasFasterMining(ItemStack stack) {
        boolean[] found = {false};
        EnchantmentHelper.forEachModifier(stack, EquipmentSlot.HEAD, (attribute, modifier) -> {
            if (attribute.is(Attributes.SUBMERGED_MINING_SPEED)) found[0] = true;
        });
        return found[0];
    }

    /** What the card does. Used under Ctrl and in Gear Settings. */
    public static String text() {
        StringBuilder text = new StringBuilder();
        double longer = ToolConfig.OCEAN_CARD_BREATH_BONUS.get();
        double faster = ToolConfig.OCEAN_CARD_SWIM_BONUS.get();
        if (longer > 0) text.append(ToolProgression.percent(longer)).append(" longer breath, ");
        if (faster > 0) text.append(ToolProgression.percent(faster)).append(" faster swimming, ");
        return text.append("normal mining speed underwater").toString();
    }
}
