package com.dhtdesign.toolleveling.fletching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.dhtdesign.toolleveling.registry.ModItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Everything the Fletching Table can make, found through the short recipe list. */
@ExtendWith(EphemeralTestServerProvider.class)
class FletchingRecipesTest {

    private ServerLevel level;

    @BeforeEach
    void findLevel(MinecraftServer server) {
        // The test server has recipes but no world
        level = mock(ServerLevel.class);
        when(level.recipeAccess()).thenReturn(server.getRecipeManager());
        when(level.enabledFeatures()).thenReturn(FeatureFlags.DEFAULT_FLAGS);
    }

    private void assertMakes(Item result, int count, ItemStack first, ItemStack second, ItemStack third) {
        var batch = FletchingRecipes.find(level, third.isEmpty(), first, second, third);
        assertNotNull(batch, result.toString());
        assertSame(result, batch.result().getItem());
        assertEquals(count, batch.result().getCount(), result.toString());
    }

    private void assertChanges(Item ammo, Item part, Item result) {
        assertMakes(result, 1, new ItemStack(ammo), new ItemStack(part), ItemStack.EMPTY);
    }

    @Test
    void listIsShortAndStays() {
        int all = level.recipeAccess().recipeMap().byType(RecipeType.CRAFTING).size();
        var list = FletchingRecipes.ammoRecipes(level);
        assertTrue(list.size() * 5 < all, list.size() + " of " + all + " recipes");
        assertSame(list, FletchingRecipes.ammoRecipes(level));
    }

    @Test
    void craftTab() {
        assertMakes(Items.ARROW, 8, new ItemStack(Items.FLINT), new ItemStack(Items.STICK), new ItemStack(Items.FEATHER));
        assertMakes(ModItems.SNIPER_BOLT.get(), 8, new ItemStack(Items.NETHERITE_SCRAP), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.FEATHER));
        assertNull(FletchingRecipes.find(level, false, new ItemStack(Items.STICK), new ItemStack(Items.FLINT), new ItemStack(Items.FEATHER)));
    }

    @Test
    void arrowsOnTheModifyTab() {
        assertMakes(Items.SPECTRAL_ARROW, 4, new ItemStack(Items.ARROW), new ItemStack(Items.GLOWSTONE_DUST, 4), ItemStack.EMPTY);
        ItemStack potion = PotionContents.createItemStack(Items.LINGERING_POTION, Potions.POISON);
        assertMakes(Items.TIPPED_ARROW, 8, new ItemStack(Items.ARROW, 8), potion, ItemStack.EMPTY);
        assertNull(FletchingRecipes.find(level, true, new ItemStack(Items.ARROW, 7), potion, ItemStack.EMPTY));
    }

    @Test
    void everySpecialBolt() {
        Item sniper = ModItems.SNIPER_BOLT.get();
        assertChanges(sniper, Items.IRON_NUGGET, ModItems.ARMOR_PIERCING_BOLT.get());
        assertChanges(sniper, Items.PACKED_ICE, ModItems.CRYOGENIC_BOLT.get());
        assertChanges(sniper, Items.GUNPOWDER, ModItems.EXPLOSIVE_BOLT.get());
        assertChanges(sniper, Items.IRON_BARS, ModItems.FRAGMENTATION_BOLT.get());
        assertChanges(ModItems.EXPLOSIVE_BOLT.get(), Items.TNT, ModItems.HIGH_EXPLOSIVE_BOLT.get());
        assertChanges(sniper, Items.COPPER_INGOT, ModItems.HOLLOW_POINT_BOLT.get());
        assertChanges(sniper, Items.BLAZE_POWDER, ModItems.INCENDIARY_BOLT.get());
        assertChanges(sniper, Items.REDSTONE, ModItems.SHOCK_BOLT.get());
    }

    @Test
    void craftSlotsTakeOnlyTheirOwnIngredients() {
        assertTrue(FletchingTransfer.accepts(level, 0, new ItemStack(Items.FLINT)));
        assertTrue(FletchingTransfer.accepts(level, 1, new ItemStack(Items.STICK)));
        assertTrue(FletchingTransfer.accepts(level, 2, new ItemStack(Items.FEATHER)));
        assertFalse(FletchingTransfer.accepts(level, 0, new ItemStack(Items.FEATHER)));
        assertFalse(FletchingTransfer.accepts(level, 1, new ItemStack(Items.DIRT)));
    }
}
