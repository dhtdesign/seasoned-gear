package com.dhtdesign.toolleveling.armor;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Shared armor leveling:
 * - XP from damage you take: every worn leveling piece gets armorDamageXpShare (20%) of the damage as XP. What the armor
 *   stopped counts too, so better armor doesn't level slower.
 * - XP from mobs you kill (any weapon): every worn piece gets armorXpPerKillHealth (10%) of the mob's max health. Your armor also
 *   absorbs armorOrbXpShare (10%) of the mob's XP orbs; every worn piece gets that amount.
 * - Every level-up repairs armorLevelUpRepair (10%) of the piece's max durability (see ToolProgression.repairOnLevelUp).
 * - Levels ending in 0: +armorPointsBonus (5%) of the piece's own armor and +armorToughnessBonus (2%) of its toughness.
 * - Levels 30/40/50: +1, +1, +0.5 hearts of max health per piece. Switched off by default (armorHealthEnabled).
 * - Broken at a few uses left instead of disappearing: a broken piece gives no protection until repaired,
 *   and its enchantments stop working too.
 * Armor without tiers (see OtherGear), like gold, chainmail and armor from other mods, does all of this too, but has no hearts and no perks.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ArmorEvents {

    /** Leveling armor pieces the player is wearing that can still gain XP. */
    private static List<ItemStack> wornPieces(Player player) {
        List<ItemStack> worn = new ArrayList<>();
        for (ArmorPiece piece : ArmorPiece.all()) {
            ItemStack stack = player.getItemBySlot(piece.slot());
            if ((ArmorPiece.of(stack) != piece && !OtherGear.isArmorFor(stack, piece.slot())) || ToolProgression.isBroken(stack)) continue;
            if (ToolProgression.getLevel(stack) >= ToolProgression.tierMaxLevel(stack.getItem())) continue;
            worn.add(stack);
        }
        return worn;
    }

    /**
     * XP from damage taken, counted before armor and its enchantments made it smaller. Damage stopped by a shield doesn't count,
     * and neither does a hit that does no damage at all.
     */
    @SubscribeEvent
    public static void onDamageTaken(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getInflictedDamage() <= 0) return;
        double damage = event.getInflictedDamage()
                + Math.max(0, event.getReduction(DamageContainer.Reduction.ARMOR))
                + Math.max(0, event.getReduction(DamageContainer.Reduction.ENCHANTMENTS));
        damage = Math.min(damage, ToolConfig.ARMOR_DAMAGE_XP_CAP.get()); // /kill does a nearly endless amount of damage

        double xp = damage * ToolConfig.ARMOR_DAMAGE_XP_SHARE.get();
        for (ItemStack stack : wornPieces(player)) {
            int amount = chanceRound(player, xp);
            if (amount > 0) ToolProgression.addXp(player, stack, amount);
        }
    }

    /** XP from mobs the player kills with any weapon: part of the mob's max health, the same as swords and bows get. */
    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof Player) return; // no XP for killing players

        double xp = event.getEntity().getMaxHealth() * ToolConfig.ARMOR_XP_PER_KILL_HEALTH.get();
        for (ItemStack stack : wornPieces(player)) {
            int amount = chanceRound(player, xp);
            if (amount > 0) ToolProgression.addXp(player, stack, amount);
        }
    }

    /** More XP from the same kills: the armor absorbs part of the XP orbs (the player gets the rest). */
    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof Player) return;
        List<ItemStack> pieces = wornPieces(player);
        if (pieces.isEmpty()) return;

        int dropped = event.getDroppedExperience();
        int taken = Math.min(chanceRound(player, event.getOriginalExperience() * ToolConfig.ARMOR_ORB_XP_SHARE.get()), dropped);
        if (taken <= 0) return;

        event.setDroppedExperience(dropped - taken);
        for (ItemStack stack : pieces) {
            ToolProgression.addXp(player, stack, taken);
        }
    }

    /** Armor values: bonus at levels ending in 0, nothing at all while broken, plus each piece's own perks. */
    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        ArmorPiece piece = ArmorPiece.of(stack);
        if ((piece == null && !OtherGear.isArmor(stack)) || !ToolConfig.isLoaded()) return;

        if (ToolProgression.isBroken(stack)) {
            event.removeAllModifiersFor(Attributes.ARMOR);
            event.removeAllModifiersFor(Attributes.ARMOR_TOUGHNESS);
            event.removeAllModifiersFor(Attributes.KNOCKBACK_RESISTANCE);
            return;
        }

        ToolProgress progress = ToolProgression.getProgress(stack);
        int milestones = progress.milestones(); // one per level ending in 0
        if (milestones > 0) {
            // Grow the piece's own armor and toughness values in place, so the tooltip shows one
            // combined number ("+6 Armor") instead of the normal value and our bonus separately.
            for (ItemAttributeModifiers.Entry entry : event.getDefaultModifiers().modifiers()) {
                AttributeModifier modifier = entry.modifier();
                if (modifier.operation() != AttributeModifier.Operation.ADD_VALUE) continue;
                boolean toughness = entry.attribute().equals(Attributes.ARMOR_TOUGHNESS);
                if (!toughness && !entry.attribute().equals(Attributes.ARMOR)) continue;
                double multiplier = 1.0 + milestones * (toughness ? ToolConfig.ARMOR_TOUGHNESS_BONUS.get() : ToolConfig.ARMOR_POINTS_BONUS.get());
                event.replaceModifier(entry.attribute(),
                        new AttributeModifier(modifier.id(), modifier.amount() * multiplier, modifier.operation()),
                        entry.slot());
            }
        }
        if (piece == null) return; // no hearts or perks for armor without tiers

        // Extra max health on every piece: 1 heart at 30, +1 at 40, +0.5 at 50 (armorHealthLevels/Steps). 0 while armorHealthEnabled is false.
        double health = ToolProgression.armorHealth(ToolProgression.getLevel(stack));
        if (health > 0) {
            event.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(
                            id(piece, "health_bonus"), health, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(piece.slot()));
        }
        piece.addSpecialModifiers(event, stack, progress);
    }

    /**
     * Broken armor: its enchantments (Protection, Feather Falling, Thorns ...) don't work either.
     * Mending and other enchantments that repair keep working, or you could never use them to fix it. So do curses.
     */
    @SubscribeEvent
    public static void onEnchantmentLevel(GetEnchantmentLevelEvent event) {
        if (!(event.getStack() instanceof ItemStack stack) || !ToolConfig.isLoaded()) return;
        if ((ArmorPiece.of(stack) == null && !OtherGear.isArmor(stack)) || !ToolProgression.isBroken(stack)) return;
        event.getEnchantments().removeIf(enchantment -> !enchantment.is(EnchantmentTags.CURSE)
                && !enchantment.value().effects().has(EnchantmentEffectComponents.REPAIR_WITH_XP));
    }

    /** Armor never wears past the broken point, so it never breaks and disappears. Also warns when low. (Armor without tiers: see OtherGear.limitDamage.) */
    @SubscribeEvent
    public static void onArmorHurt(ArmorHurtEvent event) {
        for (Map.Entry<EquipmentSlot, ArmorHurtEvent.ArmorEntry> entry : event.getArmorMap().entrySet()) {
            ItemStack stack = entry.getValue().armorItemStack;
            if (ArmorPiece.of(stack) == null || !stack.isDamageableItem()) continue;

            int room = Math.max(0, ToolProgression.usesLeft(stack) - ToolProgression.brokenAt());
            int damage = (int) Math.min(entry.getValue().newDamage, room);
            event.setNewDamage(entry.getKey(), damage);

            if (damage > 0 && event.getEntity() instanceof ServerPlayer player) {
                warn(player, stack, ToolProgression.usesLeft(stack) - damage);
            }
        }
    }

    /** Tells the player when a piece is almost broken, or just broke. */
    public static void warn(ServerPlayer player, ItemStack stack, int after) {
        if (after <= ToolProgression.brokenAt(stack)) {
            player.sendSystemMessage(Component.empty().append(stack.getHoverName())
                    .append(stack.has(DataComponents.GLIDER) && OtherGear.isArmor(stack) ? " broke! Repair it to fly again."
                            : " broke! Repair it to get its protection back.").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5f, 1.5f);
        } else if (after <= Math.max(ToolProgression.brokenAt(stack) + 1,
                (int) (stack.getMaxDamage() * ToolConfig.LOW_DURABILITY_WARNING.get()))) {
            player.sendSystemMessage(Component.empty().append(stack.getHoverName())
                    .append(": durability low, " + after + " left!").withStyle(ChatFormatting.YELLOW), true);
        }
    }

    private static Identifier id(ArmorPiece piece, String what) {
        return ToolLeveling.id(piece.name() + "_" + what);
    }

    /** Rounds by chance: 0.4 gives 1 forty percent of the time. */
    private static int chanceRound(Player player, double amount) {
        int whole = (int) amount;
        return player.getRandom().nextDouble() < amount - whole ? whole + 1 : whole;
    }
}
