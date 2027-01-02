package com.dhtdesign.toolleveling.trainingdummy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import java.lang.reflect.RecordComponent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Changing or saving one setting of a Training Dummy must not touch the others. */
@ExtendWith(EphemeralTestServerProvider.class)
class DummySettingsTest {

    private static final DummySettings DEFAULT = DummySettings.DEFAULT;

    private static void assertChanges(DummySettings from, DummySettings to, String... names) throws ReflectiveOperationException {
        Set<String> changed = new TreeSet<>();
        for (RecordComponent part : DummySettings.class.getRecordComponents()) {
            if (!part.getAccessor().invoke(from).equals(part.getAccessor().invoke(to))) changed.add(part.getName());
        }
        assertEquals(new TreeSet<>(Set.of(names)), changed);
    }

    /** One changed setting each, all different from the default. */
    private static Map<String, DummySettings> changes() {
        Map<String, DummySettings> changes = new LinkedHashMap<>();
        changes.put("protection", DEFAULT.withProtection(7));
        changes.put("resistance", DEFAULT.withResistance(2));
        changes.put("mobType", DEFAULT.withMobType(DummySettings.MobType.AQUATIC));
        changes.put("simulated", DEFAULT.withHealth(true, DEFAULT.health()));
        changes.put("health", DEFAULT.withHealth(false, 55));
        changes.put("knockback", DEFAULT.withKnockback(true));
        changes.put("perks", DEFAULT.withPerks(false));
        changes.put("durability", DEFAULT.withDurability(true));
        changes.put("everyone", DEFAULT.withEveryone(true));
        changes.put("lookLikeMob", DEFAULT.withLookLikeMob(false));
        changes.put("decoration", DEFAULT.withDecoration(true));
        changes.put("size", DEFAULT.withSize(150));
        changes.put("cape", DEFAULT.withCape(true));
        changes.put("fullSignal", DEFAULT.withFullSignal(80));
        changes.put("simulation", DEFAULT.withSimulation(DummySettings.FIRE));
        changes.put("armor", DEFAULT.withArmor(11, 0));
        changes.put("toughness", DEFAULT.withArmor(0, 6));
        return changes;
    }

    /** The normal dummy as it always was. */
    @Test
    void normalDummy() {
        assertEquals("0.0 0.0 0 0 NORMAL false 100 false true false false true false 100 false false 30 15",
                DEFAULT.armor() + " " + DEFAULT.toughness() + " " + DEFAULT.protection() + " " + DEFAULT.resistance() + " " + DEFAULT.mobType() + " "
                        + DEFAULT.simulated() + " " + DEFAULT.health() + " " + DEFAULT.knockback() + " " + DEFAULT.perks() + " " + DEFAULT.durability() + " "
                        + DEFAULT.everyone() + " " + DEFAULT.lookLikeMob() + " " + DEFAULT.decoration() + " " + DEFAULT.size() + " "
                        + DEFAULT.defaultPlayer() + " " + DEFAULT.cape() + " " + DEFAULT.fullSignal() + " " + DEFAULT.simulation());
    }

    @Test
    void oneChangeTouchesOneSetting() throws ReflectiveOperationException {
        for (var change : changes().entrySet()) assertChanges(DEFAULT, change.getValue(), change.getKey());
    }

    @Test
    void everySettingIsSavedAndLoaded() {
        for (var change : changes().entrySet()) {
            var saved = DummySettings.CODEC.encodeStart(JsonOps.INSTANCE, change.getValue()).getOrThrow();
            assertEquals(change.getValue(), DummySettings.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow(), change.getKey());
        }
    }

    /** What each name in the save file means. Without this, two swapped names would still save and load fine. */
    @Test
    void savedNamesBelongToTheirSetting() {
        Map<String, String> names = Map.of("mobType", "mob_type", "simulated", "simulated_health", "lookLikeMob", "look_like_mob", "fullSignal", "full_signal");
        for (var change : changes().entrySet()) {
            var saved = DummySettings.CODEC.encodeStart(JsonOps.INSTANCE, change.getValue()).getOrThrow().getAsJsonObject();
            assertEquals(Set.of(names.getOrDefault(change.getKey(), change.getKey())), saved.keySet());
        }
    }

    /** A player can wear any armor, a mob can't: with other armor it is a dummy with those numbers again. */
    @Test
    void otherArmorOnAMobAndOnAPlayer() throws ReflectiveOperationException {
        DummySettings zombie = DEFAULT.withMob(DummyMob.of(BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.ZOMBIE)));
        assertChanges(zombie, zombie.withResistance(1), "mob", "resistance");
        assertChanges(zombie, zombie.withSize(50), "size");
        DummySettings player = DEFAULT.withCape(true).withKnockback(true).withPlayer("Steve");
        assertChanges(player, player.withResistance(1), "resistance");
        assertChanges(player, player.withPlayer("Alex"), "player");
        assertEquals(true, player.cape() && player.knockback());
    }

    @Test
    void customArmorComesAndGoesWithItsPlayer() throws ReflectiveOperationException {
        DummyArmor helmet = DummyArmor.EMPTY.with(new ItemStack(Items.IRON_HELMET));
        DummySettings worn = DEFAULT.withCustomArmor(helmet);
        assertEquals(DummySettings.MobType.UNDEAD, worn.mobType());
        DummySettings player = worn.withDefaultPlayer("Steve");
        assertEquals(true, player.defaultPlayer());
        assertChanges(player, player.withSize(50), "size");
        assertEquals(false, player.withPlayer("Alex").defaultPlayer());
        assertEquals(true, player.withCustomArmor(DummyArmor.EMPTY).player().isEmpty());
    }
}
