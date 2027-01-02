package com.dhtdesign.toolleveling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Items from existing worlds must keep working. saved_items_1.3.0.json was written by the released version 1.3.0: every item
 * of the mod, leveled gear with all cards, filled containers, and together every kind of data that 1.3.0 could save.
 * NEVER change that file to make a test pass. If a test fails here, players would lose items or levels.
 */
@ExtendWith(EphemeralTestServerProvider.class)
class SavedItemsTest {

    private JsonObject saved;
    private RegistryOps<JsonElement> ops;

    @BeforeEach
    void read(MinecraftServer server) throws IOException {
        ops = server.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        try (var file = SavedItemsTest.class.getResourceAsStream("/saved_items_1.3.0.json")) {
            assertNotNull(file);
            saved = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private ItemStack load(String name) {
        return ItemStack.CODEC.parse(ops, saved.get(name)).getOrThrow(problem -> new AssertionError(name + ": " + problem));
    }

    /** Everything that was saved is still there when the item is saved again. New data next to it is fine. */
    private static void assertKept(String where, JsonElement before, JsonElement after) {
        assertNotNull(after, where + " is gone");
        switch (before) {
            case JsonObject object -> object.entrySet().forEach(entry ->
                    assertKept(where + " > " + entry.getKey(), entry.getValue(), after.getAsJsonObject().get(entry.getKey())));
            case JsonArray array -> {
                assertEquals(array.size(), after.getAsJsonArray().size(), where);
                for (int i = 0; i < array.size(); i++) assertKept(where + " > " + i, array.get(i), after.getAsJsonArray().get(i));
            }
            // 12.0 in the file and 12 in the game are the same number
            case JsonPrimitive number when number.isNumber() -> assertEquals(number.getAsDouble(), after.getAsDouble(), where);
            default -> assertEquals(before, after, where);
        }
    }

    @Test
    void nothingIsLost() {
        assertFalse(saved.isEmpty());
        for (String name : saved.keySet()) {
            assertKept(name, saved.get(name), ItemStack.CODEC.encodeStart(ops, load(name)).getOrThrow());
        }
    }

    @Test
    void leveledGearKeepsLevelPerksAndCards() {
        ItemStack pickaxe = load("leveled diamond_pickaxe");
        assertEquals(new ToolProgress(37, 30, 3, 3, false), ToolProgression.getProgress(pickaxe));
        assertEquals(50, pickaxe.getDamageValue());
        assertEquals(ToolProgression.durabilityWithoutPerks(pickaxe) * 1.75, pickaxe.getMaxDamage(), 1);
        assertEquals(6, UpgradeCards.installed(pickaxe).size()); // the 5x5 card replaces the 3x3 one
        assertTrue(ToolProgression.getProgress(load("leveled diamond_axe")).abilityOff());
        assertEquals(30, ToolProgression.getLevel(load("leveled golden_pickaxe")));
    }

    @Test
    void repairKitsKeepTheirDurability() {
        assertEquals(900, RepairKitItem.getStored(load("filled crude_repair_kit")));
        assertEquals(900, RepairKitItem.getStored(load("filled repair_kit")));
        assertEquals(900, RepairKitItem.getStored(load("filled advanced_repair_kit")));
        assertEquals(500, RepairKitItem.settings(load("filled advanced_repair_kit")).reserve());
        assertEquals(2500, RepairKitItem.getStored(load("repair kit with old points")));
    }

    @Test
    void containersKeepWhatIsInside() {
        assertEquals(140, QuiverItem.allArrows(load("filled quiver")).stream().mapToInt(ItemStack::getCount).sum());
        assertEquals(2, PotionFlaskItem.getCharges(load("filled elixir")));
        var belt = load("filled tool belt").get(ModComponents.TOOL_BELT.get());
        assertNotNull(belt);
        assertEquals(12, ToolProgression.getLevel(belt.tools().copyOne()));
        var dummy = load("custom training dummy").get(ModComponents.TRAINING_DUMMY.get());
        assertNotNull(dummy);
        assertEquals("Steve", dummy.player().orElseThrow());
        assertEquals(150, dummy.size());
    }
}
