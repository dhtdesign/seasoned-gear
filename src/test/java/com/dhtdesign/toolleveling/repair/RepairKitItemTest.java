package com.dhtdesign.toolleveling.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Spending, leftovers and charging values of the repair kits, with the normal config values. */
@ExtendWith(EphemeralTestServerProvider.class)
class RepairKitItemTest {

    private static ItemStack kit(Item item, int stored) {
        ItemStack kit = new ItemStack(item);
        RepairKitItem.setStored(kit, stored);
        return kit;
    }

    private static ItemStack damaged(int damage) {
        ItemStack gear = new ItemStack(Items.NETHERITE_PICKAXE);
        gear.setDamageValue(damage);
        return gear;
    }

    @Test
    void crudeKitRepairsOneForOne() {
        ItemStack kit = kit(ModItems.CRUDE_REPAIR_KIT.get(), 500), gear = damaged(300);
        assertEquals(300, RepairKitItem.repair(gear, List.of(kit)));
        assertEquals(0, gear.getDamageValue());
        assertEquals(200, RepairKitItem.getStored(kit));
    }

    @Test
    void betterKitsNeedFewerPoints() {
        ItemStack normal = kit(ModItems.REPAIR_KIT.get(), 1000), advanced = kit(ModItems.ADVANCED_REPAIR_KIT.get(), 1000);
        assertEquals(1100, RepairKitItem.repair(damaged(1100), List.of(normal)));
        assertEquals(0, RepairKitItem.getStored(normal));
        assertEquals(1250, RepairKitItem.repair(damaged(1250), List.of(advanced)));
        assertEquals(0, RepairKitItem.getStored(advanced));
    }

    @Test
    void manySmallRepairsGiveAsMuchAsOneBigOne() {
        for (Item item : List.of(ModItems.CRUDE_REPAIR_KIT.get(), ModItems.REPAIR_KIT.get(), ModItems.ADVANCED_REPAIR_KIT.get())) {
            ItemStack kit = kit(item, 100);
            int restored = 0;
            while (RepairKitItem.usable(kit)) {
                int now = RepairKitItem.repair(damaged(1), List.of(kit));
                assertEquals(1, now, item + " after " + restored);
                restored++;
            }
            assertEquals(RepairKitItem.efficiency(kit), restored, item.toString());
        }
    }

    @Test
    void nextKitTakesOverWhenOneIsEmpty() {
        ItemStack first = kit(ModItems.CRUDE_REPAIR_KIT.get(), 100), second = kit(ModItems.CRUDE_REPAIR_KIT.get(), 100), gear = damaged(150);
        assertEquals(150, RepairKitItem.repair(gear, List.of(first, second)));
        assertEquals(0, RepairKitItem.getStored(first));
        assertEquals(50, RepairKitItem.getStored(second));
        assertFalse(RepairKitItem.usable(first));
    }

    @Test
    void wholeGearAndEmptyKitsChangeNothing() {
        ItemStack kit = kit(ModItems.REPAIR_KIT.get(), 100), empty = kit(ModItems.REPAIR_KIT.get(), 0), gear = damaged(10);
        assertEquals(0, RepairKitItem.repair(new ItemStack(Items.NETHERITE_PICKAXE), List.of(kit)));
        assertEquals(100, RepairKitItem.getStored(kit));
        assertEquals(0, RepairKitItem.repair(gear, List.of(empty)));
        assertEquals(10, gear.getDamageValue());
    }

    @Test
    void repairsUpToAShareAndKeepsTheReserve() {
        ItemStack kit = kit(ModItems.ADVANCED_REPAIR_KIT.get(), 10000), gear = damaged(1500);
        int max = gear.getMaxDamage();
        RepairKitItem.repairUpTo(gear, kit, 0.5, 10000);
        assertEquals(Math.ceil(max * 0.5), max - gear.getDamageValue());

        ItemStack worn = damaged(1500);
        assertEquals(125, RepairKitItem.repairUpTo(worn, kit, 1.0, 100)); // 100 points at 125%
        assertEquals(1375, worn.getDamageValue());
    }

    @Test
    void oldRepairPointsAreWorth25Durability() {
        ItemStack kit = new ItemStack(ModItems.REPAIR_KIT.get());
        kit.set(ModComponents.OLD_REPAIR_POINTS.get(), 4);
        assertEquals(100, RepairKitItem.getStored(kit));
        RepairKitItem.repair(damaged(11), List.of(kit)); // costs 10 points
        assertEquals(90, RepairKitItem.getStored(kit));
        assertFalse(kit.has(ModComponents.OLD_REPAIR_POINTS.get()));
    }

    @Test
    void chargingValues() {
        assertEquals(100, RepairKitItem.durabilityFor(new ItemStack(Items.IRON_INGOT)));
        assertEquals(900, RepairKitItem.durabilityFor(new ItemStack(Items.IRON_BLOCK)));
        assertEquals(800, RepairKitItem.durabilityFor(new ItemStack(Items.DIAMOND)));
        assertEquals(4 * RepairKitItem.durabilityFor(new ItemStack(Items.QUARTZ)), RepairKitItem.durabilityFor(new ItemStack(Items.QUARTZ_BLOCK)));
        assertEquals(0, RepairKitItem.durabilityFor(new ItemStack(Items.DIRT)));
        assertEquals(0, RepairKitItem.durabilityFor(new ItemStack(ModItems.REPAIR_KIT.get())));
    }

    @Test
    void configEntries() {
        assertEquals("minecraft:iron_ingot", RepairKitMaterials.entryId("minecraft:iron_ingot = 100"));
        assertEquals("", RepairKitMaterials.entryId("minecraft:iron_ingot"));
        assertTrue(RepairKitMaterials.hasValidNumber("minecraft:iron_ingot=100"));
        assertFalse(RepairKitMaterials.hasValidNumber("minecraft:iron_ingot=-1"));
        assertFalse(RepairKitMaterials.hasValidNumber("minecraft:iron_ingot=many"));
    }
}
