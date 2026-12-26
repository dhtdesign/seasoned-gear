package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import net.minecraft.world.item.ItemStack;

/**
 * A repair kit the player has with them: a normal item, or in the accessory slot of a Tool Belt.
 * A belt only hands out copies of what is in it. So always ask get() for the kit, and after changing it call save().
 *
 * @param loose the kit itself, or EMPTY if it is in a belt
 * @param belt  the belt the kit is in, or EMPTY if it isn't in one
 */
public record CarriedKit(ItemStack loose, ItemStack belt) {

    public static CarriedKit loose(ItemStack kit) {
        return new CarriedKit(kit, ItemStack.EMPTY);
    }

    public static CarriedKit inBelt(ItemStack belt) {
        return new CarriedKit(ItemStack.EMPTY, belt);
    }

    public boolean isInBelt() {
        return !belt.isEmpty();
    }

    /** The kit as it is now, or EMPTY if it was taken out of the belt. */
    public ItemStack get() {
        return isInBelt() ? ToolBeltItem.data(belt).accessory(ToolBeltData.REPAIR_KIT) : loose;
    }

    /** Puts a changed kit back in its belt. A loose kit was changed directly, so there is nothing to do. */
    public void save(ItemStack kit) {
        if (isInBelt()) ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withAccessory(ToolBeltData.REPAIR_KIT, kit));
    }
}
