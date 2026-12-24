package com.dhtdesign.toolleveling.compat;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.event.DropRulesEvent;

/**
 * Optional Curios support. Only this class touches Curios code. Call it only after ModCompat.curiosLoaded()
 * says yes, so the mod runs fine without Curios.
 * Checked against the Curios 26.3 source (version 17.0.2+26.3).
 *
 * The kit fits the Curios "belt" slot (data/curios/tags/item/belt.json), and players get a belt slot
 * from data/toolleveling/curios/entities/repair_kit.json.
 * The Advanced Lunch Box fits the belt slot too. data/toolleveling/curios/slots/belt.json adds a second belt slot,
 * so you can wear both.
 * The quiver has its own "quiver" slot: data/toolleveling/curios/slots/quiver.json and entities/quiver.json,
 * and data/curios/tags/item/quiver.json says the quiver fits in it.
 * The Tool Belt has its own "tool_belt" slot in the same way, with three files named tool_belt.json.
 */
public class CuriosCompat {

    /** Charged repair kits in the player's Curios slots. */
    public static List<ItemStack> findChargedKits(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(ModItems.REPAIR_KIT.get()).stream()
                        .map(SlotResult::stack)
                        .filter(kit -> RepairKitItem.getPoints(kit) > 0)
                        .toList())
                .orElse(List.of());
    }

    /** Quivers in the player's Curios slots. */
    public static List<ItemStack> findQuivers(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(stack -> stack.is(ModItems.QUIVER.get())).stream()
                        .map(SlotResult::stack)
                        .toList())
                .orElse(List.of());
    }

    /** Advanced Lunch Boxes in the player's Curios slots. */
    public static List<ItemStack> findLunchBoxes(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(stack -> stack.is(ModItems.ADVANCED_LUNCH_BOX.get())).stream()
                        .map(SlotResult::stack)
                        .toList())
                .orElse(List.of());
    }

    /** Tool Belts in the player's Curios slots. */
    public static List<ItemStack> findToolBelts(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(stack -> stack.is(ModItems.TOOL_BELT.get())).stream()
                        .map(SlotResult::stack)
                        .toList())
                .orElse(List.of());
    }

    /** Soulbound items in Curios slots (rings, backpacks ...): tell Curios to keep them in their slot when a player dies. */
    public static void registerSoulbound() {
        NeoForge.EVENT_BUS.addListener(DropRulesEvent.class, event -> {
            if (event.getEntity() instanceof Player) {
                event.addOverride(Soulbound::staysOnDeath, DropRule.ALWAYS_KEEP);
            }
        });
    }
}
