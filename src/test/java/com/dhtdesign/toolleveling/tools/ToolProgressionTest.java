package com.dhtdesign.toolleveling.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

import com.dhtdesign.toolleveling.registry.ModComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** XP, level-ups and what they give, with the normal config values. */
@ExtendWith(EphemeralTestServerProvider.class)
class ToolProgressionTest {

    private ServerPlayer player;

    @BeforeEach
    void makePlayer() {
        player = mock(ServerPlayer.class, RETURNS_DEEP_STUBS); // only gets the messages
    }

    private ItemStack withXp(Item item, int xp) {
        ItemStack stack = new ItemStack(item);
        ToolProgression.addXp(player, stack, xp);
        return stack;
    }

    private static void assertProgress(int level, int xp, int durabilityPerks, int milestones, ItemStack stack) {
        assertEquals(new ToolProgress(xp, level, durabilityPerks, milestones, false), ToolProgression.getProgress(stack));
    }

    private static int xpForLevels(ItemStack stack, int levels) {
        int total = 0;
        for (int level = 0; level < levels; level++) total += ToolProgression.xpForNextLevel(stack, level);
        return total;
    }

    @Test
    void levelsCostMoreAndMore() {
        assertEquals(21, ToolProgression.xpForNextLevel(0));
        for (int level = 0; level < 50; level++) {
            assertTrue(ToolProgression.xpForNextLevel(level + 1) > ToolProgression.xpForNextLevel(level), "level " + level);
        }
    }

    @Test
    void swordsNeedMoreXpThanPickaxes() {
        assertEquals(32, ToolProgression.xpForNextLevel(new ItemStack(Items.IRON_SWORD), 0)); // 1.5 times 21
        assertEquals(21, ToolProgression.xpForNextLevel(new ItemStack(Items.IRON_PICKAXE), 0));
    }

    @Test
    void xpStaysUntilTheNextLevel() {
        assertProgress(0, 20, 0, 0, withXp(Items.DIAMOND_PICKAXE, 20));
        assertProgress(1, 0, 0, 0, withXp(Items.DIAMOND_PICKAXE, 21));
        assertProgress(1, 4, 0, 0, withXp(Items.DIAMOND_PICKAXE, 25));
    }

    @Test
    void oneBigAmountGivesTheSameAsManySmallOnes() {
        ItemStack big = withXp(Items.DIAMOND_PICKAXE, 1000);
        ItemStack small = new ItemStack(Items.DIAMOND_PICKAXE);
        for (int i = 0; i < 1000; i++) ToolProgression.addXp(player, small, 1);
        assertTrue(ToolProgression.getLevel(big) > 10);
        assertTrue(ItemStack.matches(big, small));
    }

    @Test
    void perksComeAtLevel5And10() {
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        int normal = pickaxe.getMaxDamage();
        ToolProgression.addXp(player, pickaxe, xpForLevels(pickaxe, 4));
        assertProgress(4, 0, 0, 0, pickaxe);
        assertEquals(normal, pickaxe.getMaxDamage());

        ToolProgression.addXp(player, pickaxe, ToolProgression.xpForNextLevel(pickaxe, 4));
        assertProgress(5, 0, 1, 0, pickaxe);
        assertEquals(Math.round(normal * 1.25f), pickaxe.getMaxDamage());

        ToolProgression.addXp(player, pickaxe, xpForLevels(pickaxe, 10) - xpForLevels(pickaxe, 5));
        assertProgress(10, 0, 1, 1, pickaxe);
    }

    @Test
    void levelStopsAtTheTopOfTheTier() {
        assertProgress(5, 0, 1, 0, withXp(Items.STONE_PICKAXE, 1_000_000));
        assertProgress(20, 0, 2, 2, withXp(Items.IRON_PICKAXE, 1_000_000));
        assertProgress(50, 0, 5, 5, withXp(Items.NETHERITE_PICKAXE, 10_000_000));
    }

    @Test
    void hugeAmountsDontMakeTheXpNegative() {
        ItemStack pickaxe = withXp(Items.NETHERITE_PICKAXE, 10);
        ToolProgression.addXp(player, pickaxe, Integer.MAX_VALUE);
        assertProgress(50, 0, 5, 5, pickaxe);
    }

    @Test
    void negativeXpFromOldVersionsIsRepaired() {
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.set(ModComponents.TOOL_PROGRESS.get(), new ToolProgress(-500, 3, 0, 0, false));
        ToolProgression.addXp(player, pickaxe, 1);
        assertProgress(3, 0, 0, 0, pickaxe);
    }

    @Test
    void levelCommandGivesTheSamePerksAsPlaying() {
        for (Item item : new Item[]{Items.NETHERITE_PICKAXE, Items.NETHERITE_SWORD, Items.NETHERITE_BOOTS, Items.BOW, Items.GOLDEN_PICKAXE}) {
            for (int level : new int[]{1, 5, 10, 27, 50}) {
                ItemStack played = new ItemStack(item), set = new ItemStack(item);
                ToolProgression.addXp(player, played, xpForLevels(played, level));
                assertEquals(level, ToolProgression.setLevel(set, level));
                assertTrue(ItemStack.matches(set, played), item + " at level " + level);
            }
        }
    }

    @Test
    void tomeKeepsTheXpAndStopsAtTheTop() {
        ItemStack pickaxe = withXp(Items.IRON_PICKAXE, 30);
        assertEquals(4, ToolProgression.addLevels(pickaxe, 4));
        assertProgress(5, 9, 1, 0, pickaxe);
        assertEquals(15, ToolProgression.addLevels(pickaxe, 100));
        assertProgress(20, 0, 2, 2, pickaxe);
    }

    @Test
    void levelUpRepairsArmorButNotTools() {
        ItemStack chestplate = new ItemStack(Items.DIAMOND_CHESTPLATE), pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        chestplate.setDamageValue(200);
        pickaxe.setDamageValue(200);
        ToolProgression.addXp(player, chestplate, xpForLevels(chestplate, 1));
        ToolProgression.addXp(player, pickaxe, xpForLevels(pickaxe, 1));
        assertEquals(200 - Math.round(chestplate.getMaxDamage() * 0.1f), chestplate.getDamageValue());
        assertEquals(200, pickaxe.getDamageValue());
    }
}
