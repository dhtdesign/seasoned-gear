package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import net.minecraft.world.item.ItemStack;

/**
 * A Lunch Box the player has with them: a normal item, or an Advanced Lunch Box in the accessory slot of a Tool Belt.
 * A belt only hands out copies of what is in it. So always ask get() for the box, and after changing it call save().
 *
 * @param loose the box itself, or EMPTY if it is in a belt
 * @param belt  the belt the box is in, or EMPTY if it isn't in one
 */
public record CarriedBox(ItemStack loose, ItemStack belt) {

    public static CarriedBox loose(ItemStack box) {
        return new CarriedBox(box, ItemStack.EMPTY);
    }

    public static CarriedBox inBelt(ItemStack belt) {
        return new CarriedBox(ItemStack.EMPTY, belt);
    }

    public boolean isInBelt() {
        return !belt.isEmpty();
    }

    /** The box as it is now, or EMPTY if it was taken out of the belt. */
    public ItemStack get() {
        return isInBelt() ? ToolBeltItem.data(belt).accessory(ToolBeltData.PICNIC_BASKET) : loose;
    }

    /** Puts a changed box back in its belt. A loose box was changed directly, so there is nothing to do. */
    public void save(ItemStack box) {
        if (isInBelt()) ToolBeltItem.setData(belt, ToolBeltItem.data(belt).withAccessory(ToolBeltData.PICNIC_BASKET, box));
    }

    /** True if both are the same box in the same place. */
    public boolean isSame(CarriedBox other) {
        return loose == other.loose && belt == other.belt;
    }
}
