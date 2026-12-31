package com.dhtdesign.toolleveling.oil;

import com.dhtdesign.toolleveling.registry.ModComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

/** A finished oil or a cleaning cloth. Apply with the same inventory right-click gesture as the Repair Kit. */
public class WeaponOilItem extends Item {
    private final OilType oil; // null for cloth

    private final boolean concentrated;

    public WeaponOilItem(Properties properties, OilType oil) {
        this(properties, oil, false);
    }

    public WeaponOilItem(Properties properties, OilType oil, boolean concentrated) {
        super(concentrated ? properties.rarity(Rarity.RARE) : properties);
        this.oil = oil;
        this.concentrated = concentrated;
    }

    public boolean concentrated() { return concentrated; }

    public OilType oil() { return oil; }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        ItemStack weapon = slot.getItem();
        int previousCount = self.getCount();
        if (!apply(self, weapon, player)) return false;
        slot.set(weapon);
        if (usedOil(self, previousCount)) {
            if (self.isEmpty()) player.containerMenu.setCarried(new ItemStack(Items.GLASS_BOTTLE));
            else returnBottle(player);
        }
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack weapon, Slot slot, ClickAction action, Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        int previousCount = self.getCount();
        if (oil != null && previousCount == 1 && !player.hasInfiniteMaterials()
                && !slot.mayPlace(new ItemStack(Items.GLASS_BOTTLE))) return false;
        if (!apply(self, weapon, player)) return false;
        if (usedOil(self, previousCount)) {
            if (self.isEmpty()) self = new ItemStack(Items.GLASS_BOTTLE);
            else returnBottle(player);
        }
        slot.set(self.isEmpty() ? ItemStack.EMPTY : self);
        carried.set(weapon);
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    private boolean usedOil(ItemStack self, int previousCount) {
        return oil != null && self.getCount() < previousCount;
    }

    /** If the stack still has oil, put the empty bottle in the inventory or drop it if full. */
    private static void returnBottle(Player player) {
        if (!player.level().isClientSide()) player.handleExtraItemsCreatedOnUse(new ItemStack(Items.GLASS_BOTTLE));
    }

    public enum Application { NOT_APPLICABLE, BLOCKED, APPLIED }

    /** Shared with alchemical containers: the caller consumes its own bottle/application only on APPLIED. */
    public static Application applyOil(OilType oil, ItemStack weapon, Player player) {
        return applyOil(oil, false, weapon, player);
    }

    public static Application applyOil(OilType oil, boolean concentrated, ItemStack weapon, Player player) {
        if (oil == null || !WeaponOils.eligible(weapon)) return Application.NOT_APPLICABLE;
        OilData current = weapon.get(ModComponents.WEAPON_OIL.get());
        if (current != null && current.type() != oil) {
            if (!player.level().isClientSide()) player.sendOverlayMessage(Component.translatable("toolleveling.oil.clean_first"));
            return Application.BLOCKED;
        }
        int capacity = WeaponOils.capacity(concentrated);
        if (current != null && current.charges() >= capacity) return Application.BLOCKED;
        weapon.set(ModComponents.WEAPON_OIL.get(), new OilData(oil, capacity, concentrated));
        player.playSound(SoundEvents.BOTTLE_EMPTY, 0.6F, 1.1F);
        return Application.APPLIED;
    }

    private boolean apply(ItemStack self, ItemStack weapon, Player player) {
        if (weapon.isEmpty() || weapon.getCount() != 1 || self.isEmpty()) return false;
        if (oil == null) {
            if (!weapon.has(ModComponents.WEAPON_OIL.get())) return false;
            weapon.remove(ModComponents.WEAPON_OIL.get());
            player.playSound(SoundEvents.BOTTLE_EMPTY, 0.6F, 1.1F);
        } else {
            Application applied = applyOil(oil, concentrated, weapon, player);
            if (applied != Application.APPLIED) return applied == Application.BLOCKED;
        }
        if (!player.hasInfiniteMaterials()) self.shrink(1);
        return true;
    }
}
