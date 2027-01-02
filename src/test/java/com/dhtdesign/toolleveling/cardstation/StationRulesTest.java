package com.dhtdesign.toolleveling.cardstation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** What salvaging gives, with the normal config values. */
@ExtendWith(EphemeralTestServerProvider.class)
class StationRulesTest {

    private static ItemStack gear(Item item, int level) {
        ItemStack stack = new ItemStack(item);
        ToolProgression.setLevel(stack, level);
        return stack;
    }

    @Test
    void fragmentsFollowTheLevel() {
        int[][] expected = {{0, 0}, {4, 0}, {5, 2}, {9, 2}, {10, 3}, {15, 4}, {20, 6}, {29, 6}, {30, 10}, {40, 16}, {49, 16}, {50, 24}};
        for (int[] pair : expected) {
            assertEquals(pair[1], StationRules.yieldAt(pair[0]), "level " + pair[0]);
            assertEquals(pair[1], StationRules.reward(gear(Items.NETHERITE_PICKAXE, pair[0])).total(), "pickaxe at level " + pair[0]);
        }
    }

    @Test
    void wrongConfigListsGiveNothing() {
        assertEquals(0, StationRules.yieldFor(20, 5, List.of(5, 10), List.of(2)));
        assertEquals(0, StationRules.yieldFor(20, 5, List.of(5), List.of(65)));
        assertEquals(3, StationRules.yieldFor(20, 5, List.of(10, 5), List.of(3, 2))); // the order doesn't matter
    }

    @Test
    void everyCardGivesABonus() {
        ItemStack pickaxe = gear(Items.DIAMOND_PICKAXE, 10);
        pickaxe.set(ModComponents.SOULBOUND.get(), Unit.INSTANCE);
        pickaxe.set(ModComponents.MAGNET.get(), false); // switched off, but still on the tool
        assertEquals(new StationRules.SalvageReward(3, 2, 4), StationRules.reward(pickaxe));
    }

    @Test
    void cardsDontHelpGearThatCantBeSalvaged() {
        ItemStack pickaxe = gear(Items.DIAMOND_PICKAXE, 4);
        pickaxe.set(ModComponents.SOULBOUND.get(), Unit.INSTANCE);
        assertEquals("too_low", StationRules.rejection(pickaxe));
        assertEquals(0, StationRules.reward(pickaxe).total());
    }

    @Test
    void reasonsForNothing() {
        assertEquals("insert_gear", StationRules.rejection(ItemStack.EMPTY));
        assertEquals("incompatible", StationRules.rejection(new ItemStack(Items.DIRT)));
        assertEquals("too_low", StationRules.rejection(new ItemStack(Items.DIAMOND_PICKAXE)));
        ItemStack crossbow = gear(Items.CROSSBOW, 20);
        assertEquals("", StationRules.rejection(crossbow));
        crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.ARROW))));
        assertEquals("empty_first", StationRules.rejection(crossbow));
    }
}
