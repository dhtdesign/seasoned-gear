package com.dhtdesign.toolleveling.fletching;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.fletching.FletchingFillPayload;
import com.dhtdesign.toolleveling.network.fletching.FletchingRecipesPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** The recipe list for JEI and EMI, and their "+" button: it must never lose or make an item. */
@ExtendWith(EphemeralTestServerProvider.class)
class FletchingFillTest {

    private static final int WINDOW = 7;
    private MinecraftServer server;
    private ServerLevel level;
    private ServerPlayer player;
    private Inventory inventory;
    private FletchingMenu menu;

    @BeforeEach
    void openTable(MinecraftServer server) {
        this.server = server;
        level = mock(ServerLevel.class);
        when(level.recipeAccess()).thenReturn(server.getRecipeManager());
        when(level.enabledFeatures()).thenReturn(FeatureFlags.DEFAULT_FLAGS);
        when(level.registryAccess()).thenReturn(server.registryAccess());
        player = mock(ServerPlayer.class);
        when(player.level()).thenReturn(level);
        inventory = new Inventory(player, new EntityEquipment());
        when(player.getInventory()).thenReturn(inventory);
        menu = new FletchingMenu(WINDOW, inventory);
        player.containerMenu = menu;
    }

    // ---------------- The list ----------------

    private FletchingEntry entry(String path) {
        var entry = FletchingRecipeList.byId(level, ToolLeveling.id("fletching/" + path));
        assertNotNull(entry, path);
        return entry;
    }

    private static void assertEntry(FletchingEntry entry, Item result, int count, int... amounts) {
        assertSame(result, entry.result().getItem());
        assertEquals(count, entry.result().getCount());
        assertEquals(amounts.length, entry.parts().size());
        for (int i = 0; i < amounts.length; i++) assertEquals(amounts[i], entry.amount(i));
    }

    /** The ids are the same as in 1.4.0-beta.1, because EMI saves favorites by id. */
    @Test
    void listHasOurOwnRecipes() {
        assertEntry(entry("arrow/stick"), Items.ARROW, 8, 1, 1, 1);
        assertEntry(entry("sniper_bolt/iron_ingot"), ModItems.SNIPER_BOLT.get(), 8, 1, 1, 1);
        assertEntry(entry("spectral_arrow/glowstone_dust"), Items.SPECTRAL_ARROW, 4, 1, 4);
        assertEntry(entry("tipped_arrow/lingering_potion/minecraft/poison"), Items.TIPPED_ARROW, 8, 8, 1);
        for (String bolt : List.of("armor_piercing_bolt/iron_nugget", "cryogenic_bolt/packed_ice", "explosive_bolt/gunpowder",
                "fragmentation_bolt/iron_bars", "high_explosive_bolt/tnt", "hollow_point_bolt/copper_ingot",
                "incendiary_bolt/blaze_powder", "shock_bolt/redstone")) {
            var entry = entry(bolt);
            assertEquals(bolt.substring(0, bolt.indexOf('/')), BuiltInRegistries.ITEM.getKey(entry.result().getItem()).getPath());
            assertEntry(entry, entry.result().getItem(), 1, 1, 1);
        }
        // 2 on the Craft tab, 1 spectral arrow, 8 bolts, and one tipped arrow for every potion
        assertEquals(11 + BuiltInRegistries.POTION.size(), FletchingRecipeList.get(level).size());
        assertSame(FletchingRecipeList.get(level), FletchingRecipeList.get(level));
    }

    private static RecipeHolder<?> recipe(String id, CraftingRecipe recipe) {
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, Identifier.parse(id)), recipe);
    }

    private static ItemStackTemplate named(String name, int count) {
        return new ItemStackTemplate(Items.ARROW.builtInRegistryHolder(), count,
                DataComponentPatch.builder().set(DataComponents.CUSTOM_NAME, Component.literal(name)).build());
    }

    /** The real recipes, and a few that another mod could add. */
    private void addOtherMod() {
        var info = new Recipe.CommonInfo(true);
        var book = new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.EQUIPMENT, "");
        List<RecipeHolder<?>> recipes = new ArrayList<>(server.getRecipeManager().recipeMap().values());
        recipes.add(recipe("othermod:fire_arrow", new ShapedRecipe(info, book, ShapedRecipePattern.of(
                Map.of('T', Ingredient.of(Items.AMETHYST_SHARD, Items.QUARTZ), 'S', Ingredient.of(Items.STICK), 'F', Ingredient.of(Items.FEATHER)),
                "T", "S", "F"), named("fire", 3))));
        recipes.add(recipe("othermod:twin_arrow", new ShapedRecipe(info, book, ShapedRecipePattern.of(
                Map.of('S', Ingredient.of(Items.STICK), 'F', Ingredient.of(Items.PHANTOM_MEMBRANE)), "S", "S", "F"), named("twin", 1))));
        recipes.add(recipe("othermod:slime_arrow", new ShapelessRecipe(info, book, named("slime", 1),
                List.of(Ingredient.of(Items.SLIME_BALL), Ingredient.of(Items.ARROW)))));
        recipes.add(recipe("othermod:big_arrow", new ShapedRecipe(info, book, ShapedRecipePattern.of(
                Map.of('S', Ingredient.of(Items.STICK)), "SS", "SS"), named("big", 1))));
        recipes.add(recipe("othermod:sword", new ShapedRecipe(info, book, ShapedRecipePattern.of(
                Map.of('S', Ingredient.of(Items.STICK)), "S", "S", "S"), new ItemStackTemplate(Items.WOODEN_SWORD))));
        var manager = mock(RecipeManager.class);
        when(manager.recipeMap()).thenReturn(RecipeMap.createClient(recipes));
        when(level.recipeAccess()).thenReturn(manager);
    }

    @Test
    void listHasArrowsOfOtherMods() {
        int before = FletchingRecipeList.get(level).size();
        addOtherMod();
        assertEquals(before + 3, FletchingRecipeList.get(level).size());

        var fire = entry("othermod/fire_arrow");
        assertEntry(fire, Items.ARROW, 6, 1, 1, 1); // normal arrows give 2x
        assertEquals(2, fire.parts().getFirst().size());
        assertTrue(fire.fits(0, new ItemStack(Items.QUARTZ)));
        assertFalse(fire.fits(0, new ItemStack(Items.FLINT)));

        // The arrow goes on the left, although the recipe names it second
        var slime = entry("othermod/slime_arrow");
        assertEntry(slime, Items.ARROW, 1, 1, 1);
        assertTrue(slime.fits(0, new ItemStack(Items.ARROW)) && slime.fits(1, new ItemStack(Items.SLIME_BALL)));

        ToolConfig.FLETCHING_IMPORT_MODDED_RECIPES.set(false);
        try {
            assertEquals(before, FletchingRecipeList.get(level).size());
        } finally {
            ToolConfig.FLETCHING_IMPORT_MODDED_RECIPES.set(true);
        }
    }

    @Test
    void listArrivesUnchanged() {
        addOtherMod();
        var sent = FletchingRecipeList.get(level);
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess(), ConnectionType.NEOFORGE);
        FletchingRecipesPayload.STREAM_CODEC.encode(buffer, new FletchingRecipesPayload(sent));
        var received = FletchingRecipesPayload.STREAM_CODEC.decode(buffer).entries();
        assertEquals(0, buffer.readableBytes());
        assertEquals(sent.size(), received.size());
        for (int i = 0; i < sent.size(); i++) {
            assertEquals(sent.get(i).id(), received.get(i).id());
            assertTrue(ItemStack.matches(sent.get(i).result(), received.get(i).result()));
            for (int part = 0; part < sent.get(i).parts().size(); part++) {
                assertTrue(ItemStack.listMatches(sent.get(i).parts().get(part), received.get(i).parts().get(part)));
            }
        }
    }

    // ---------------- The button ----------------

    private boolean click(FletchingEntry entry, boolean max) {
        return new FletchingFillPayload(WINDOW, entry.id(), max).fill(player);
    }

    private void have(Object... itemsAndCounts) {
        for (int i = 0; i < itemsAndCounts.length; i += 2) {
            inventory.setItem(inventory.getFreeSlot(), new ItemStack((Item) itemsAndCounts[i], (int) itemsAndCounts[i + 1]));
        }
    }

    private ItemStack slot(int index) {
        return menu.getSlot((menu.modify() ? FletchingMenu.MODIFY_SLOTS : FletchingMenu.CRAFT_SLOTS) + index).getItem();
    }

    private void assertSlot(int index, Item item, int count) {
        assertSame(item, slot(index).getItem());
        assertEquals(count, slot(index).getCount());
    }

    private ItemStack output() {
        return menu.getSlot(FletchingMenu.CRAFT_OUTPUT).getItem();
    }

    /** Every item in the slots and the inventory, without the preview of the result. */
    private Map<String, Integer> everything() {
        Map<String, Integer> all = new TreeMap<>();
        for (ItemStack stack : menu.fillSources()) {
            if (!stack.isEmpty()) all.merge(stack.getItem() + " " + stack.getComponentsPatch(), stack.getCount(), Integer::sum);
        }
        return all;
    }

    @Test
    void oneClickIsOneBatchAndTheNextAddsOne() {
        have(Items.FEATHER, 10, Items.STICK, 10, Items.FLINT, 10);
        assertTrue(click(entry("arrow/stick"), false));
        assertSlot(0, Items.FLINT, 1);
        assertSlot(1, Items.STICK, 1);
        assertSlot(2, Items.FEATHER, 1);
        assertSame(Items.ARROW, output().getItem());
        assertEquals(8, output().getCount());
        assertEquals(9, inventory.countItem(Items.FLINT));

        assertTrue(click(entry("arrow/stick"), false));
        assertSlot(0, Items.FLINT, 2);
        assertEquals(8, inventory.countItem(Items.FEATHER));
    }

    @Test
    void shiftClickFillsAsManyAsFit() {
        have(Items.FLINT, 64, Items.FLINT, 30, Items.STICK, 50, Items.FEATHER, 64);
        assertTrue(click(entry("arrow/stick"), true));
        for (int i = 0; i < 3; i++) assertEquals(50, slot(i).getCount());
        assertEquals(44, inventory.countItem(Items.FLINT));

        have(Items.ARROW, 64, Items.GLOWSTONE_DUST, 64);
        assertTrue(click(entry("spectral_arrow/glowstone_dust"), true));
        assertSlot(0, Items.ARROW, 16);
        assertSlot(1, Items.GLOWSTONE_DUST, 64);
    }

    @Test
    void switchesTabAndPutsOtherItemsBack() {
        have(Items.FLINT, 5, Items.STICK, 5, Items.FEATHER, 5, ModItems.SNIPER_BOLT.get(), 3, Items.IRON_BARS, 2);
        assertTrue(click(entry("arrow/stick"), true));
        assertFalse(menu.modify());
        assertTrue(click(entry("fragmentation_bolt/iron_bars"), true));
        assertTrue(menu.modify());
        assertSlot(0, ModItems.SNIPER_BOLT.get(), 2);
        assertSlot(1, Items.IRON_BARS, 2);
        assertSame(ModItems.FRAGMENTATION_BOLT.get(), output().getItem());
        for (Item item : List.of(Items.FLINT, Items.STICK, Items.FEATHER)) assertEquals(5, inventory.countItem(item));
        assertTrue(click(entry("arrow/stick"), false));
        assertFalse(menu.modify());
        assertEquals(3, inventory.countItem(ModItems.SNIPER_BOLT.get()));
    }

    @Test
    void doesNothingWithoutIngredients() {
        have(Items.FLINT, 5, Items.STICK, 5);
        assertEquals(List.of(2), menu.planFill(entry("arrow/stick"), false).missing());
        assertFalse(click(entry("arrow/stick"), false));
        have(Items.ARROW, 7);
        assertEquals(List.of(0, 1), menu.planFill(entry("tipped_arrow/lingering_potion/minecraft/poison"), false).missing());
        assertTrue(slot(0).isEmpty() && slot(1).isEmpty() && slot(2).isEmpty());
        assertEquals(5, inventory.countItem(Items.FLINT));
    }

    @Test
    void doesNothingWithAFullInventory() {
        have(Items.FLINT, 20, Items.STICK, 20, Items.FEATHER, 20);
        assertTrue(click(entry("arrow/stick"), true));
        have(ModItems.SNIPER_BOLT.get(), 10, Items.TNT, 10, Items.REDSTONE, 10);
        while (inventory.getFreeSlot() >= 0) have(Items.DIRT, 64);
        var before = everything();
        var plan = menu.planFill(entry("shock_bolt/redstone"), false);
        assertTrue(plan.full() && plan.missing().isEmpty());
        assertFalse(click(entry("shock_bolt/redstone"), false));
        assertFalse(menu.modify());
        assertSlot(0, Items.FLINT, 20);
        assertEquals(before, everything());
    }

    @Test
    void takesTheRightPotion() {
        inventory.setItem(0, PotionContents.createItemStack(Items.LINGERING_POTION, Potions.HEALING));
        have(Items.ARROW, 64);
        var poison = entry("tipped_arrow/lingering_potion/minecraft/poison");
        assertFalse(click(poison, false));
        inventory.setItem(20, PotionContents.createItemStack(Items.LINGERING_POTION, Potions.POISON));
        assertTrue(click(poison, true));
        assertSlot(0, Items.ARROW, 8);
        assertEquals(Potions.POISON, slot(1).get(DataComponents.POTION_CONTENTS).potion().orElseThrow());
        assertTrue(ItemStack.matches(poison.result(), output()));
        assertFalse(inventory.getItem(0).isEmpty());
    }

    @Test
    void onePlaceCanNotUseWhatTheOtherNeeds() {
        addOtherMod();
        var twin = entry("othermod/twin_arrow");
        have(Items.STICK, 1, Items.PHANTOM_MEMBRANE, 5);
        assertEquals(List.of(1), menu.planFill(twin, false).missing());
        assertFalse(click(twin, false));
        have(Items.STICK, 8);
        assertTrue(click(twin, true));
        assertSlot(0, Items.STICK, 4);
        assertSlot(1, Items.STICK, 4);
        assertSlot(2, Items.PHANTOM_MEMBRANE, 4);
        assertEquals(1, inventory.countItem(Items.STICK));
    }

    @Test
    void onlyForTheOpenWindow() {
        have(Items.FLINT, 5, Items.STICK, 5, Items.FEATHER, 5);
        Identifier arrow = entry("arrow/stick").id();
        assertFalse(new FletchingFillPayload(WINDOW + 1, arrow, false).fill(player));
        assertFalse(new FletchingFillPayload(WINDOW, ToolLeveling.id("fletching/nothing"), false).fill(player));
        player.containerMenu = mock(AbstractContainerMenu.class);
        assertFalse(new FletchingFillPayload(WINDOW, arrow, false).fill(player));
        player.containerMenu = new FletchingMenu(WINDOW, inventory, (menu, user) -> false); // walked away
        assertFalse(new FletchingFillPayload(WINDOW, arrow, false).fill(player));
        player.containerMenu = menu;
        when(player.isSpectator()).thenReturn(true);
        assertFalse(new FletchingFillPayload(WINDOW, arrow, false).fill(player));
        assertEquals(5, inventory.countItem(Items.FLINT));
    }

    /** Thousands of clicks with random items everywhere, often with a full inventory. */
    @Test
    void neverLosesOrMakesItems() {
        addOtherMod();
        Random random = new Random(20270102);
        var entries = FletchingRecipeList.get(level).stream().filter(entry -> !entry.id().getPath().contains("potion/")
                || entry.id().getPath().endsWith("/poison") || entry.id().getPath().endsWith("/healing")).toList();
        List<ItemStack> items = new ArrayList<>(List.of(new ItemStack(Items.DIRT), new ItemStack(Items.NETHERITE_SWORD)));
        for (var entry : entries) entry.parts().forEach(part -> part.forEach(stack -> items.add(stack.copyWithCount(1))));
        ItemStack renamed = new ItemStack(Items.STICK);
        renamed.set(DataComponents.CUSTOM_NAME, Component.literal("My stick"));
        items.add(renamed);
        int worked = 0, refused = 0;
        for (int round = 0; round < 300; round++) {
            int empty = random.nextInt(4) == 0 ? 0 : random.nextInt(30);
            for (int i = 0; i < 36; i++) {
                ItemStack item = items.get(random.nextInt(items.size()));
                inventory.setItem(i, i < empty ? ItemStack.EMPTY : item.copyWithCount(1 + random.nextInt(item.getMaxStackSize())));
            }
            for (int click = 0; click < 10; click++) {
                var entry = entries.get(random.nextInt(entries.size()));
                boolean max = random.nextBoolean();
                var before = everything();
                var sources = menu.fillSources().stream().map(ItemStack::copy).toList();
                if (click(entry, max)) {
                    worked++;
                    assertTrue(ItemStack.matches(entry.result(), output()), entry.id().toString());
                    assertEquals(entry.modify(), menu.modify());
                } else {
                    refused++;
                    assertTrue(ItemStack.listMatches(sources, menu.fillSources()));
                }
                assertEquals(before, everything(), entry.id().toString());
                for (ItemStack stack : menu.fillSources()) assertTrue(stack.getCount() <= stack.getMaxStackSize());
            }
        }
        assertTrue(worked > 500 && refused > 100, worked + " worked, " + refused + " refused");
    }
}
