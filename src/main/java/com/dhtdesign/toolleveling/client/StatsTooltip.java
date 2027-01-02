package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.armor.boots.Boots;
import com.dhtdesign.toolleveling.armor.chestplate.Chestplate;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.axe.AxePerk;
import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import com.dhtdesign.toolleveling.tools.brush.BrushPerk;
import com.dhtdesign.toolleveling.tools.fishingrod.FishingEvents;
import com.dhtdesign.toolleveling.tools.fishingrod.FishingPerk;
import com.dhtdesign.toolleveling.tools.hoe.HoePerk;
import com.dhtdesign.toolleveling.tools.pick.PickaxePerk;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.tools.trident.TridentPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.crashguard.CrashGuard;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.ocean.OceanCard;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.event.GatherSkippedAttributeTooltipsEvent;

/**
 * Compact icons under the item name instead of the attribute text lines (like Quark). The ones with a number are 4 per row,
 * the ones without a number follow under them, close together:
 * - Armor (every armor item, leveling or not): armor, toughness, hearts, knockback resistance.
 * - Unlocked perks, in the order they unlock. Icon only: what they do and their numbers are under Ctrl (ToolProgression.describe).
 *   The ones you can switch are colored when on and gray when off. Armor pieces add their own, see ArmorPiece.addPerkIcons.
 * - Weapons and tools (every item with attack damage): damage (including Sharpness-type enchantments) and attack speed.
 * - Mining tools (pickaxes, axes, shovels, hoes, shears): mining speed, with Efficiency and the speed perk included.
 * - Bows and crossbows: draw time (with Quick Charge and the draw speed perk) and typical full-draw arrow damage (with Power).
 * - Fishing rods: average time until a bite (with Lure and the bite speed perk), luck (with Luck of the Sea).
 * - Upgrade cards, on any item that has them: 3x3 Mining, Auto Smelt, Void Filter, Elytra Flight, Step Assist, Magnet and Sniper (colored = on, gray = off),
 *   Torch and Soulbound. Icon only, no number.
 * Numbers include our level bonuses. The icons are our own 9x9 sprites in textures/gui/sprites/tooltip/.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class StatsTooltip {

    private static Identifier icon(String name) {
        return ToolLeveling.id("tooltip/" + name);
    }

    /** One icon with its number (empty text = just the icon). */
    public record Stat(Identifier icon, String text) {
    }

    /** All icons of one item. ownRow = icons that start on a new row (the cards of a pickaxe), empty for other items. */
    public record Stats(List<Stat> stats, List<Stat> ownRow) implements TooltipComponent {
    }

    /** Adds up the item's flat (ADD_VALUE) modifiers for one attribute, our bonuses included. */
    private static double total(ItemStack stack, Holder<Attribute> attribute) {
        double sum = 0;
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.attribute().equals(attribute) && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                sum += entry.modifier().amount();
            }
        }
        return sum;
    }

    private static boolean isArmorItem(ItemStack stack) {
        return total(stack, Attributes.ARMOR) > 0;
    }

    private static boolean isWeapon(ItemStack stack) {
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.modifier().id().equals(Item.BASE_ATTACK_DAMAGE_ID)) return true;
        }
        return false;
    }

    /** One typical block per tool type: stone (pickaxe), log (axe), dirt (shovel), hay (hoe). */
    private static final List<BlockState> SAMPLE_BLOCKS = List.of(
            Blocks.STONE.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(),
            Blocks.DIRT.defaultBlockState(), Blocks.HAY_BLOCK.defaultBlockState());

    /** Shears: cobwebs. They cut leaves at the same speed, and wool at a third of it. */
    private static final List<BlockState> SHEARS_SAMPLE = List.of(Blocks.COBWEB.defaultBlockState());

    /** The "+26 Mining Efficiency" kind of modifiers on the item (from the Efficiency enchantment, or other mods). */
    private static List<AttributeModifier> efficiencyModifiers(ItemStack stack) {
        List<AttributeModifier> found = new ArrayList<>();
        for (AttributeModifier modifier : AttributeUtil.getSortedModifiers(stack, EquipmentSlotGroup.MAINHAND)
                .get(Attributes.MINING_EFFICIENCY)) {
            if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) found.add(modifier);
        }
        return found;
    }

    /**
     * The tool's total mining speed on the blocks it's made for (1 = not a mining tool), worked out like the game does:
     * (tool speed + Efficiency) x our speed perk. Example: netherite with Efficiency V and +100% = (9 + 26) x 2 = 70.
     */
    private static float miningSpeed(ItemStack stack) {
        float best = 1.0f;
        for (BlockState state : stack.getItem() instanceof ShearsItem ? SHEARS_SAMPLE : SAMPLE_BLOCKS) {
            best = Math.max(best, stack.getDestroySpeed(state));
        }
        if (best <= 1.0f) return 1.0f;
        for (AttributeModifier modifier : efficiencyModifiers(stack)) {
            best += (float) modifier.amount();
        }
        return ToolConfig.isLoaded() ? best * ToolProgression.speedMultiplier(stack) : best;
    }

    private static boolean isBowItem(ItemStack stack) {
        return stack.is(Items.BOW) || stack.is(Items.CROSSBOW);
    }

    private static boolean isRodItem(ItemStack stack) {
        return stack.is(Items.FISHING_ROD);
    }

    private static boolean shows(ItemStack stack) {
        if (stack.isEmpty() || (ToolProgression.isLevelingTool(stack) && ToolProgression.isBroken(stack))) return false;
        return isArmorItem(stack) || isWeapon(stack) || isBowItem(stack) || isRodItem(stack) || miningSpeed(stack) > 1.0f;
    }

    /** The player's own base value (attack damage 1, attack speed 4), as Minecraft's tooltip uses. */
    private static double playerBase(Holder<Attribute> attribute) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) return mc.player.getAttributeBaseValue(attribute);
        return attribute.equals(Attributes.ATTACK_DAMAGE) ? 1.0 : attribute.value().getDefaultValue();
    }

    /**
     * Extra damage from enchantments that work on every mob, like Sharpness (V = +3).
     * Read from each enchantment's own "damage" effects, so modded enchantments count too.
     * Effects with a condition (Smite: undead only, Bane of Arthropods: spiders etc.) are left out.
     */
    private static double enchantDamage(ItemStack stack) {
        return enchantValue(stack, EnchantmentEffectComponents.DAMAGE);
    }

    /** What Power adds to an arrow's own damage (V = +3). Its effect has a condition ("only arrows"), so enchantDamage leaves it out. */
    private static double powerDamage(ItemStack stack) {
        float extra = 0f;
        RandomSource random = RandomSource.create(0L);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getTagEnchantments().entrySet()) {
            if (!entry.getKey().is(Enchantments.POWER)) continue;
            for (ConditionalEffect<EnchantmentValueEffect> effect : entry.getKey().value().getEffects(EnchantmentEffectComponents.DAMAGE)) {
                if (effect.requirements().isPresent()) extra = effect.effect().process(entry.getIntValue(), random, extra);
            }
        }
        return extra;
    }

    /** Adds up one kind of enchantment effect on the item (damage, fishing luck ...), without the ones that have a condition. */
    private static double enchantValue(ItemStack stack, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> type) {
        float extra = 0f;
        RandomSource random = RandomSource.create(0L);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getTagEnchantments().entrySet()) {
            for (ConditionalEffect<EnchantmentValueEffect> effect :
                    entry.getKey().value().getEffects(type)) {
                if (effect.requirements().isPresent()) continue;
                extra = effect.effect().process(entry.getIntValue(), random, extra);
            }
        }
        return extra;
    }

    private static String number(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        return rounded == Math.floor(rounded) ? String.valueOf((int) rounded) : String.valueOf(rounded);
    }

    /**
     * Average seconds between casting and a bite, worked out like the game does: a random wait of 100-600 ticks minus Lure
     * (picked again if nothing is left), divided by our bite speed perk, plus 20-80 ticks for the fish to swim up.
     * 0 = never bites (modded Lure so strong that no wait is left).
     */
    private static double biteSeconds(ItemStack stack) {
        double lure = enchantValue(stack, EnchantmentEffectComponents.FISHING_TIME_REDUCTION) * 20;
        if (lure >= 600) return 0;
        double wait = (Math.max(0, 100 - lure) + (600 - lure)) / 2;
        return (wait / ToolProgression.biteSpeedMultiplier(stack) + 50) / 20;
    }

    /** The numbers: armor, damage, speed ... */
    private static void addStats(List<Stat> stats, ItemStack stack) {
        if (isArmorItem(stack)) {
            stats.add(new Stat(icon("armor"), number(total(stack, Attributes.ARMOR))));
            double toughness = total(stack, Attributes.ARMOR_TOUGHNESS);
            if (toughness > 0) stats.add(new Stat(icon("toughness"), number(toughness)));
            double hearts = total(stack, Attributes.MAX_HEALTH) / 2.0;
            if (hearts > 0) stats.add(new Stat(icon("health"), number(hearts)));
            double knockback = total(stack, Attributes.KNOCKBACK_RESISTANCE);
            if (knockback > 0) stats.add(new Stat(icon("knockback"), Math.round(knockback * 100) + "%"));
        }
        if (isWeapon(stack)) {
            double damage = playerBase(Attributes.ATTACK_DAMAGE) + total(stack, Attributes.ATTACK_DAMAGE)
                    + enchantDamage(stack);
            double speed = playerBase(Attributes.ATTACK_SPEED) + total(stack, Attributes.ATTACK_SPEED);
            stats.add(new Stat(icon("damage"), number(damage)));
            stats.add(new Stat(icon("speed"), number(speed)));
        }
        float mining = miningSpeed(stack);
        if (mining > 1.0f) {
            stats.add(new Stat(icon("mining"), number(mining)));
        }
        if (isBowItem(stack)) {
            // Full draw: bow 1 second, crossbow 1.25 seconds, shorter with Quick Charge, then faster with the draw speed perk.
            boolean crossbow = stack.is(Items.CROSSBOW);
            Player holder = Minecraft.getInstance().player;
            float crossbowSeconds = holder == null ? 1.25f : EnchantmentHelper.modifyCrossbowChargingTime(stack, holder, 1.25f);
            double seconds = (crossbow ? crossbowSeconds : 1.0)
                    / (!ToolConfig.isLoaded() ? 1.0f : holder == null ? ToolProgression.drawSpeedMultiplier(stack) : ToolProgression.drawSpeedMultiplier(stack, holder));
            stats.add(new Stat(icon("draw"), BigDecimal.valueOf(seconds).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "s"));
            // Typical arrow damage at full draw (bow: before critical hits). An arrow has 2 damage, times its flying speed,
            // and Power adds to those 2: Power V makes it 5, so 2.5 times as much. The damage perk raises only the arrow's own part (bowPowerPerkShare).
            double extra = enchantDamage(stack) + powerDamage(stack);
            double enchanted = 1 + extra / ToolProgression.ARROW_BASE_DAMAGE;
            double damage = (crossbow ? 9 : 6) * enchanted * (ToolConfig.isLoaded()
                    ? ToolProgression.arrowDamageMultiplier(ToolProgression.arrowDamageMultiplier(stack), extra) : 1.0);
            stats.add(new Stat(icon("arrow"), number(damage)));
        }
        if (isRodItem(stack)) {
            double seconds = biteSeconds(stack);
            if (seconds > 0) stats.add(new Stat(icon("bite"), number(seconds) + "s"));
            double luck = enchantValue(stack, EnchantmentEffectComponents.FISHING_LUCK_BONUS) + ToolProgression.fishingLuck(stack);
            if (luck > 0) stats.add(new Stat(icon("treasure"), "+" + number(luck)));
        }
    }

    /** Unlocked perks, icon only: their numbers are in the Ctrl text. The ones you can switch: colored = on, gray = off. */
    private static void addPerks(List<Stat> stats, ItemStack stack) {
        // Pickaxe perks.
        addPickaxePerk(stats, stack, PickaxePerk.STONE_SAVER);
        addPickaxePerk(stats, stack, PickaxePerk.PROSPECTOR);
        if (ToolProgression.veinSize(stack) > 1) {
            stats.add(new Stat(icon(ToolProgression.veinMinerOn(stack) ? "vein_miner_on" : "vein_miner_off"), ""));
        }
        addPickaxePerk(stats, stack, PickaxePerk.MINERAL_RECOVERY);
        addPickaxePerk(stats, stack, PickaxePerk.DEEP_MINER);
        addPickaxePerk(stats, stack, PickaxePerk.MOTHERLODE);
        // Axe perks, in the order they unlock.
        addAxePerk(stats, stack, AxePerk.TIMBER_SAVER);
        if (ToolProgression.hasBarkStripper(stack)) {
            stats.add(new Stat(icon(ToolProgression.barkStripperActive(stack) ? "bark_stripper_on" : "bark_stripper_off"), ""));
        }
        addAxePerk(stats, stack, AxePerk.SEED_COLLECTOR);
        if (ToolProgression.hasLumberjack(stack)) {
            stats.add(new Stat(icon(ToolProgression.lumberjackActive(stack) ? "lumberjack_on" : "lumberjack_off"), ""));
        }
        addAxePerk(stats, stack, AxePerk.REFORESTATION);
        addAxePerk(stats, stack, AxePerk.TIMBER_MASTER);
        if (ToolProgression.hasColumnClearer(stack)) {
            stats.add(new Stat(icon(ToolProgression.columnClearerActive(stack) ? "column_clearer_on" : "column_clearer_off"), ""));
        }
        for (ShearsPerk perk : ShearsPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (SwordPerk perk : SwordPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (SpearPerk perk : SpearPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (TridentPerk perk : TridentPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isReady(stack) ? "_on" : "_off")), ""));
        }
        for (BowPerk perk : BowPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (FishingPerk perk : FishingPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (BrushPerk perk : BrushPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        for (ShieldPerk perk : ShieldPerk.values()) {
            if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
        }
        ArmorPiece piece = ArmorPiece.of(stack);
        if (piece != null) piece.addPerkIcons(stack, (name, text) -> stats.add(new Stat(icon(name), "")));
        // Hoe perks, in the order they unlock.
        if (ToolProgression.hasAreaHarvest(stack)) {
            stats.add(new Stat(icon(ToolProgression.areaHarvestActive(stack) ? "harvest_on" : "harvest_off"), ""));
        }
        addHoePerk(stats, stack, HoePerk.MASS_PLANTING);
        addHoePerk(stats, stack, HoePerk.SEED_SAVER);
        if (ToolProgression.hasGreenThumb(stack)) {
            stats.add(new Stat(icon("green_thumb"), ""));
        }
        addHoePerk(stats, stack, HoePerk.SOIL_KEEPER);
        addHoePerk(stats, stack, HoePerk.CULTIVATOR);
        addHoePerk(stats, stack, HoePerk.BOUNTIFUL_HARVEST);
    }

    private static void addPickaxePerk(List<Stat> stats, ItemStack stack, PickaxePerk perk) {
        if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
    }

    private static void addAxePerk(List<Stat> stats, ItemStack stack, AxePerk perk) {
        if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
    }

    private static void addHoePerk(List<Stat> stats, ItemStack stack, HoePerk perk) {
        if (perk.isUnlocked(stack)) stats.add(new Stat(icon(perk.icon + (perk.isOn(stack) ? "_on" : "_off")), ""));
    }

    /** The upgrade cards on this item. Works on every item, also ones without numbers (like a backpack). */
    private static void addCards(List<Stat> stats, ItemStack stack) {
        if (AreaMiner.hasUpgrade(stack)) {
            AreaMiningMode mode = AreaMiningMode.of(stack);
            stats.add(new Stat(icon(AreaMiner.iconName(stack) + (mode != AreaMiningMode.ONE ? "_on" : "_off")), ""));
        }
        if (UnravelingRecipe.installed(stack)) stats.add(new Stat(icon("unraveling"), ""));
        if (TorchPlacer.hasUpgrade(stack)) {
            stats.add(new Stat(icon("torch"), ""));
        }
        if (AutoSmelt.hasUpgrade(stack)) {
            stats.add(new Stat(icon(AutoSmelt.isOn(stack) ? "auto_smelt_on" : "auto_smelt_off"), ""));
        }
        if (VoidFilter.hasUpgrade(stack)) {
            stats.add(new Stat(icon(VoidFilter.isOn(stack) ? "void_filter_on" : "void_filter_off"), ""));
        }
        if (FlightEvents.hasFlight(stack)) {
            stats.add(new Stat(icon(FlightEvents.isOn(stack) ? "flight_on" : "flight_off"), ""));
        }
        if (CrashGuard.hasUpgrade(stack)) {
            stats.add(new Stat(icon(CrashGuard.icon(stack)), ""));
        }
        if (OceanCard.hasUpgrade(stack)) {
            stats.add(new Stat(icon("ocean"), ""));
        }
        if (DiversLens.hasUpgrade(stack)) {
            stats.add(new Stat(icon(DiversLens.isOn(stack) ? "divers_lens_on" : "divers_lens_off"), ""));
        }
        if (MagmaWalker.installed(stack)) {
            stats.add(new Stat(icon(MagmaWalker.isOn(stack) ? "magma_walker_on" : "magma_walker_off"), ""));
        }
        if (StepAssist.hasUpgrade(stack)) {
            stats.add(new Stat(icon(StepAssist.isOn(stack) ? "step_assist_on" : "step_assist_off"), ""));
        }
        if (Magnet.hasUpgrade(stack)) {
            stats.add(new Stat(icon(Magnet.isOn(stack) ? "magnet_on" : "magnet_off"), ""));
        }
        if (Sniper.hasUpgrade(stack)) {
            stats.add(new Stat(icon(Sniper.isActive(stack) ? "sniper" : "sniper_off"), ""));
        }
        if (Soulbound.hasUpgrade(stack)) {
            stats.add(new Stat(icon("soulbound"), ""));
        }
    }

    /** Hide the text lines that the icons replace. Other attribute lines stay. */
    @SubscribeEvent
    public static void onSkipAttributes(GatherSkippedAttributeTooltipsEvent event) {
        ItemStack stack = event.getStack();
        if (StepAssist.hasUpgrade(stack)) event.skipId(StepAssist.MODIFIER_ID); // the card's icon shows it
        if (isRodItem(stack)) event.skipId(FishingEvents.LUCK_ID); // part of the luck icon
        // Helmet, chestplate, leggings and boots perks are explained under Ctrl, so their attribute lines would say it twice.
        event.skipId(Helmet.BREATH_ID);
        OceanCard.MODIFIER_IDS.forEach(event::skipId);
        event.skipId(Chestplate.BURN_TIME_ID);
        event.skipId(FlightEvents.CREATIVE_FLIGHT_ID);
        event.skipId(Leggings.SPEED_ID);
        event.skipId(Leggings.SLOWDOWN_ID);
        event.skipId(Boots.FALL_DAMAGE_ID);
        event.skipId(Boots.JUMP_ID);
        event.skipId(Boots.KNOCKBACK_ID);
        if (!shows(stack)) return;
        boolean armor = isArmorItem(stack);
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            Holder<Attribute> attribute = entry.attribute();
            Identifier id = entry.modifier().id();
            boolean armorStat = attribute.equals(Attributes.ARMOR) || attribute.equals(Attributes.ARMOR_TOUGHNESS)
                    || attribute.equals(Attributes.MAX_HEALTH) || attribute.equals(Attributes.KNOCKBACK_RESISTANCE);
            boolean weaponStat = id.equals(Item.BASE_ATTACK_DAMAGE_ID) || id.equals(Item.BASE_ATTACK_SPEED_ID);
            if ((armor && armorStat) || weaponStat) event.skipId(id);
        }
        // Efficiency is part of the mining speed icon. (With nothing else left, "When in Main Hand" goes away too.)
        if (miningSpeed(stack) > 1.0f) {
            for (AttributeModifier modifier : efficiencyModifiers(stack)) event.skipId(modifier.id());
        }
    }

    /** Put the icon row right under the item name. */
    @SubscribeEvent
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !ToolConfig.isLoaded()) return;
        List<Stat> stats = new ArrayList<>();
        if (shows(stack)) addStats(stats, stack);
        addPerks(stats, stack);
        // Pickaxes have the most perks, so their cards get a row of their own. On other items they follow right after the perks.
        List<Stat> ownRow = new ArrayList<>();
        addCards(ToolProgression.isPickaxe(stack) ? ownRow : stats, stack);
        if (stats.isEmpty() && ownRow.isEmpty()) return;
        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        elements.add(Math.min(1, elements.size()), Either.right(new Stats(stats, ownRow)));
    }

    @SubscribeEvent
    public static void registerFactory(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(Stats.class, Renderer::new);
    }

    /**
     * Draws the icons with numbers first, PER_ROW next to each other and then on to the next row, so the tooltip stays narrow.
     * Every column is as wide as its widest icon + number, so they line up.
     * The icons without a number come under them, close together, as many on a row as fit in that width (at least MIN_ICONS_PER_ROW).
     * The cards of a pickaxe start on a new row, under the perks.
     */
    public record Renderer(List<Stat> numbers, List<Stat> iconsOnly, List<Stat> ownRow) implements ClientTooltipComponent {
        private static final int PER_ROW = 4;
        private static final int ICON = 9;
        /** Space between the columns of icons with numbers. */
        private static final int GAP = 6;
        /** Space between two icons without a number. */
        private static final int ICON_GAP = 3;
        /** 10 icons are 117 pixels wide, about as much as the "Hold Ctrl to show perks" line, so they don't make the tooltip wider. */
        private static final int MIN_ICONS_PER_ROW = 10;
        private static final int ROW_HEIGHT = ICON + 2;

        public Renderer(Stats row) {
            this(row.stats().stream().filter(stat -> !stat.text().isEmpty()).toList(),
                    row.stats().stream().filter(stat -> stat.text().isEmpty()).toList(), row.ownRow());
        }

        private int columnWidth(int column, Font font) {
            int widest = 0;
            for (int i = column; i < numbers.size(); i += PER_ROW) {
                widest = Math.max(widest, ICON + 1 + font.width(numbers.get(i).text()));
            }
            return widest;
        }

        /** Width of all columns with numbers, 0 if there are none. */
        private int numbersWidth(Font font) {
            int columns = Math.min(PER_ROW, numbers.size());
            int width = 0;
            for (int column = 0; column < columns; column++) {
                width += columnWidth(column, font) + GAP;
            }
            return Math.max(0, width - GAP);
        }

        /** How many icons without a number go on one row. */
        private int iconsPerRow(Font font) {
            return Math.max(MIN_ICONS_PER_ROW, (numbersWidth(font) + ICON_GAP) / (ICON + ICON_GAP));
        }

        /** How many rows are needed for this many icons, rounded up. */
        private static int rows(int icons, int perRow) {
            return (icons + perRow - 1) / perRow;
        }

        @Override
        public int getHeight(Font font) {
            int perRow = iconsPerRow(font);
            return (rows(numbers.size(), PER_ROW) + rows(iconsOnly.size(), perRow) + rows(ownRow.size(), perRow)) * ROW_HEIGHT;
        }

        @Override
        public int getWidth(Font font) {
            int icons = Math.min(iconsPerRow(font), Math.max(iconsOnly.size(), ownRow.size()));
            return Math.max(numbersWidth(font), icons * (ICON + ICON_GAP) - ICON_GAP);
        }

        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
            int cursor = x;
            for (int i = 0; i < numbers.size(); i++) {
                int column = i % PER_ROW;
                if (column == 0) cursor = x;
                int top = y + i / PER_ROW * ROW_HEIGHT;
                Stat stat = numbers.get(i);
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, stat.icon(), cursor, top, ICON, ICON);
                graphics.text(font, Component.literal(stat.text()).getVisualOrderText(),
                        cursor + ICON + 1, top + 1, 0xFFFFFFFF, true);
                cursor += columnWidth(column, font) + GAP;
            }
            int iconsTop = y + rows(numbers.size(), PER_ROW) * ROW_HEIGHT;
            int perRow = iconsPerRow(font);
            drawIcons(iconsOnly, x, iconsTop, perRow, graphics);
            drawIcons(ownRow, x, iconsTop + rows(iconsOnly.size(), perRow) * ROW_HEIGHT, perRow, graphics);
        }

        /** Draws icons without a number close together, perRow on each row. */
        private static void drawIcons(List<Stat> icons, int x, int y, int perRow, GuiGraphicsExtractor graphics) {
            for (int i = 0; i < icons.size(); i++) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icons.get(i).icon(),
                        x + i % perRow * (ICON + ICON_GAP), y + i / perRow * ROW_HEIGHT, ICON, ICON);
            }
        }
    }
}
