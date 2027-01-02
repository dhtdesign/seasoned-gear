package com.dhtdesign.toolleveling.tools;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

/**
 * Smithing a leveled diamond tool into netherite is allowed: it keeps its level and perks.
 * The copied max durability would still be the diamond value, so when the smithing result
 * appears we recalculate it for the new tool (netherite durability + earned durability perks).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class SmithingFix {

    // Slot numbers in the smithing table: 0 = template, 1 = base (the tool), 2 = material, 3 = result.
    private static final int RESULT_SLOT = 3;

    @SubscribeEvent
    public static void onOpen(PlayerContainerEvent.Open event) {
        if (!(event.getContainer() instanceof SmithingMenu menu)) return;

        menu.addSlotListener(new ContainerListener() {
            @Override
            public void slotChanged(AbstractContainerMenu changedMenu, int slot, ItemStack stack) {
                if (slot != RESULT_SLOT || stack.isEmpty()) return;
                if (!ToolProgression.hasProgress(stack)) return;
                ToolProgression.applyDurabilityPerk(stack);
            }

            @Override
            public void dataChanged(AbstractContainerMenu changedMenu, int dataSlot, int value) {
            }
        });
    }
}
