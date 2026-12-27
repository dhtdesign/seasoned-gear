package com.dhtdesign.toolleveling.toolbelt;

import java.util.List;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * The Totem of Undying in the Tool Belt. Called by mixin/LivingEntityMixin when a totem in the hands didn't save the player,
 * so those are always used first. Does the same as Minecraft's own LivingEntity.checkTotemDeathProtection.
 * Unlike the other accessories, the totem works from every belt the player carries: also from one in the inventory
 * when Curios is installed.
 */
public class BeltTotem {

    /** Uses up one totem and saves the player. Returns false, and changes nothing, if there is none or it can't help. */
    public static boolean save(LivingEntity entity, DamageSource killingDamage) {
        if (!(entity instanceof ServerPlayer player)) return false;
        if (killingDamage.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false; // the void and /kill
        for (ItemStack belt : belts(player)) {
            ToolBeltData data = ToolBeltItem.data(belt);
            ItemStack totem = data.accessory(ToolBeltData.TOTEM);
            DeathProtection protection = totem.get(DataComponents.DEATH_PROTECTION);
            if (protection == null) continue;

            ToolBeltItem.setData(belt, data.withAccessory(ToolBeltData.TOTEM, ItemStack.EMPTY));
            player.awardStat(Stats.ITEM_USED.get(totem.getItem()));
            CriteriaTriggers.USED_TOTEM.trigger(player, totem);
            totem.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
            player.setHealth(1);
            protection.applyEffects(totem, player);
            player.level().broadcastEntityEvent(player, EntityEvent.PROTECTED_FROM_DEATH);
            return true;
        }
        return false;
    }

    /** The totem that would save this player next, or EMPTY. Also works in the player's own game, for the icon by the hotbar. */
    public static ItemStack find(Player player) {
        for (ItemStack belt : belts(player)) {
            ItemStack totem = ToolBeltItem.data(belt).accessory(ToolBeltData.TOTEM);
            if (totem.has(DataComponents.DEATH_PROTECTION)) return totem;
        }
        return ItemStack.EMPTY;
    }

    /** The active belt first, then the others. */
    private static List<ItemStack> belts(Player player) {
        List<ItemStack> belts = ToolBelts.carried(player);
        ItemStack active = ToolBelts.active(player);
        belts.sort((a, b) -> Boolean.compare(b == active, a == active));
        return belts;
    }
}
