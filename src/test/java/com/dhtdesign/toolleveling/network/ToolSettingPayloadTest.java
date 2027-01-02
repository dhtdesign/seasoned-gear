package com.dhtdesign.toolleveling.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.ModList;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.objectweb.asm.Type;

/** Every switch in Tool Settings must do something on the server. */
@ExtendWith(EphemeralTestServerProvider.class)
class ToolSettingPayloadTest {

    /** All perks of all lists that use PerkSwitch, found in the mod itself, so a new list can't be forgotten. */
    private static List<PerkSwitch> allPerks() throws ClassNotFoundException {
        Type perkSwitch = Type.getType(PerkSwitch.class);
        List<PerkSwitch> perks = new ArrayList<>();
        for (var found : ModList.get().getModFileById(ToolLeveling.MODID).getFile().getScanResult().getClasses()) {
            if (!found.interfaces().contains(perkSwitch)) continue;
            for (Object perk : Class.forName(found.clazz().getClassName()).getEnumConstants()) perks.add((PerkSwitch) perk);
        }
        return perks;
    }

    @Test
    void everyPerkHasItsOwnNumber() throws ClassNotFoundException {
        List<PerkSwitch> perks = allPerks();
        assertEquals(12, perks.stream().map(Object::getClass).distinct().count(), "lists of perks with switches");
        Set<Integer> numbers = new HashSet<>();
        for (PerkSwitch perk : perks) {
            int number = ToolSettingPayload.numberOf(perk); // an error here: the list is missing in ToolSettingPayload
            assertTrue(numbers.add(number), perk + " shares number " + number);
            assertTrue(ToolSettingPayload.numbers().contains(number));
        }
    }

    @Test
    void helmetAndLeggingsPerksHaveANumber() {
        for (ArmorPiece piece : List.of(Helmet.INSTANCE, Leggings.INSTANCE)) {
            for (ArmorPiece.SwitchPerk perk : piece.switchPerks()) assertTrue(ToolSettingPayload.numbers().contains(ToolSettingPayload.numberOf(perk)));
        }
    }

    /** The same numbers as before this list existed. */
    @Test
    void numbersStayTheSame() {
        assertEquals(9, ToolSettingPayload.numberOf(ShearsPerk.values()[0]));
        assertEquals(22, ToolSettingPayload.numberOf(SwordPerk.values()[4]));
        assertEquals(70, ToolSettingPayload.numberOf(BowPerk.values()[5]));
        assertEquals(99, ToolSettingPayload.numberOf(ShieldPerk.values()[4]));
        assertEquals(76, ToolSettingPayload.numberOf(AreaMiningMode.values()[0]));
        assertEquals(100, ToolSettingPayload.numberOf(Helmet.DANGER_SENSE));
        assertEquals(101, ToolSettingPayload.numberOf(Leggings.SWIFT_STRIDE));
    }
}
