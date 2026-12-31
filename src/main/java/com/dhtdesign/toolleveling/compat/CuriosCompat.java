package com.dhtdesign.toolleveling.compat;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Optional Curios support. Only this class touches Curios code. Call it only after ModCompat.curiosLoaded()
 * says yes, so the mod runs fine without Curios.
 * Checked against the Curios 26.3 source (version 17.0.2+26.3).
 *
 * The quiver has its own "quiver" slot: data/toolleveling/curios/slots/quiver.json and entities/quiver.json,
 * and data/curios/tags/item/quiver.json says the quiver fits in it.
 * The Tool Belt has its own "tool_belt" slot in the same way, with three files named tool_belt.json.
 * The Repair Kit and the Advanced Lunch Box go inside the Tool Belt. They used to have two "belt" slots of their own:
 * BeltSlotMigration gives items in there back to the player.
 */
public class CuriosCompat {

    /** Damaged items the player is wearing in Curios slots, from any mod. These are the items themselves, not copies. */
    public static List<ItemStack> findDamaged(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(ItemStack::isDamaged).stream()
                        .map(SlotResult::stack)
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

    /** Rocket Pouches in the player's Curios slots. */
    public static List<ItemStack> findRocketPouches(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(stack -> stack.is(ModItems.ROCKET_POUCH.get())).stream()
                        .map(SlotResult::stack).toList()).orElse(List.of());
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

    // ---------------- The old belt slots ----------------

    private static final String OLD_SLOT = "belt";

    /**
     * Takes everything out of the player's Curios belt slots that can't stay there: Repair Kits and Advanced Lunch Boxes,
     * and items from other mods if their slot is gone. Call it before Curios itself loads the player's slots.
     */
    static List<ItemStack> takeFromOldBeltSlots(Player player) {
        ICurioStacksHandler slots = CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.getCurios().get(OLD_SLOT))
                .orElse(null);
        if (slots == null) return List.of();
        ISlotType slotNow = CuriosSlotTypes.getDefaultEntitySlotTypes(player).get(OLD_SLOT);
        int remaining = slotNow == null ? 0 : slots.getSlots() - Math.max(0, slots.getBaseSize() - slotNow.getSize());
        List<ItemStack> taken = new ArrayList<>();
        for (IDynamicStackHandler stacks : List.of(slots.getStacks(), slots.getCosmeticStacks())) {
            for (int slot = 0; slot < stacks.getSlots(); slot++) {
                ItemStack stack = stacks.getStackInSlot(slot);
                if (stack.isEmpty() || (slot < remaining && !ToolBeltItem.isKitOrBasket(stack))) continue;
                stacks.setStackInSlot(slot, ItemStack.EMPTY);
                taken.add(stack);
            }
        }
        return taken;
    }
}
