package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Opens the workstations of a Utility Toolkit. Every window except the Trash Can (TrashCanMenu) is Minecraft's own, so recipes from other mods, the recipe
 * book, XP costs and giving items back when you close it all work the same as at the real block.
 *
 * The only difference: the real ones check that you are still near the block, these check that you still have the Toolkit.
 * Minecraft asks that every tick and before every click. When the answer is no, it closes the window itself and gives the
 * items in it back to the player.
 */
public class ToolkitMenus {

    /** The chance that using an Anvil wears it down, the same as the real block. */
    private static final float ANVIL_WEAR_CHANCE = 0.12f;
    /** Minecraft's own effect for a breaking anvil: only the sound. */
    private static final int ANVIL_BREAK_EFFECT = 1029;

    /** Opens the selected workstation of the Toolkit in this hand. */
    public static void open(ServerPlayer player, InteractionHand hand) {
        ItemStack toolkit = player.getItemInHand(hand);
        Workstation station = UtilityToolkitItem.selected(toolkit);
        if (!UtilityToolkitItem.canUse(toolkit, station) || player.isSpectator()) return;
        UUID id = UtilityToolkitItem.data(toolkit).id().orElseGet(UUID::randomUUID);
        UtilityToolkitItem.setData(toolkit, UtilityToolkitItem.data(toolkit).withId(id));

        if (station == Workstation.TRASH_CAN) {
            TrashCanMenu.open(player, hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot(), id);
            return;
        }
        Session session = new Session(id, station);
        player.openMenu(new SimpleMenuProvider((windowId, inventory, opener) -> create(session, windowId, inventory),
                station.windowTitle()));
        player.awardStat(station.stat);
        if (station == Workstation.ENDER_CHEST) playEnderChestSound(player, true);
    }

    private static AbstractContainerMenu create(Session session, int id, Inventory inventory) {
        ContainerLevelAccess place = atPlayer(inventory.player);
        return switch (session.station) {
            case CRAFTING_TABLE -> new Crafting(session, id, inventory, place);
            case STONECUTTER -> new Stonecutter(session, id, inventory, place);
            case LOOM -> new Loom(session, id, inventory, place);
            case CARTOGRAPHY_TABLE -> new Cartography(session, id, inventory, place);
            case SMITHING_TABLE -> new Smithing(session, id, inventory, place);
            case GRINDSTONE -> new Grindstone(session, id, inventory, place);
            case ANVIL -> new Anvil(session, id, inventory, place);
            case ENDER_CHEST -> new EnderChest(session, id, inventory);
            case TRASH_CAN -> throw new IllegalStateException("The Trash Can has its own window: TrashCanMenu");
        };
    }

    /** Where the "block" is: always where the player is right now. Sounds and XP orbs come from there. */
    private static ContainerLevelAccess atPlayer(Player player) {
        return new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> action) {
                return Optional.of(action.apply(player.level(), player.blockPosition()));
            }
        };
    }

    private static void playEnderChestSound(Player player, boolean open) {
        player.level().playSound(null, player.blockPosition(), open ? SoundEvents.ENDER_CHEST_OPEN : SoundEvents.ENDER_CHEST_CLOSE,
                SoundSource.BLOCKS, 0.5f, player.getRandom().nextFloat() * 0.1f + 0.9f);
    }

    /** One open window: which Toolkit it belongs to, and which of its workstations it is. */
    private record Session(UUID id, Workstation station) {

        boolean stillValid(AbstractContainerMenu menu, Player player) {
            return player.isAlive() && UtilityToolkitItem.canUse(find(menu, player), station);
        }

        private boolean matches(ItemStack stack) {
            return UtilityToolkitItem.isToolkit(stack) && UtilityToolkitItem.data(stack).id().filter(id::equals).isPresent();
        }

        /**
         * The Toolkit, if the player still has it: in the inventory, on the mouse pointer, or in an input slot of this window
         * (to upgrade or rename the Toolkit itself). Otherwise EMPTY. Putting it in the Ender Chest counts as not having it.
         */
        ItemStack find(AbstractContainerMenu menu, Player player) {
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (matches(inventory.getItem(slot))) return inventory.getItem(slot);
            }
            if (matches(menu.getCarried())) return menu.getCarried();
            for (Slot slot : menu.slots) {
                if (slot.container instanceof ResultContainer || slot.container instanceof PlayerEnderChestContainer) continue;
                if (matches(slot.getItem())) return slot.getItem();
            }
            return ItemStack.EMPTY;
        }
    }

    // ---------------- The windows ----------------

    private static class Crafting extends CraftingMenu {
        private final Session session;

        Crafting(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Stonecutter extends StonecutterMenu {
        private final Session session;

        Stonecutter(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Loom extends LoomMenu {
        private final Session session;

        Loom(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Cartography extends CartographyTableMenu {
        private final Session session;

        Cartography(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Smithing extends SmithingMenu {
        private final Session session;

        Smithing(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Grindstone extends GrindstoneMenu {
        private final Session session;

        Grindstone(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }
    }

    private static class Anvil extends AnvilMenu {
        private final Session session;

        Anvil(Session session, int id, Inventory inventory, ContainerLevelAccess place) {
            super(id, inventory, place);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }

        /** The result was taken. Minecraft finds no anvil block to wear down, so we wear down the one in the Toolkit. */
        @Override
        protected void onTake(Player player, ItemStack taken) {
            super.onTake(player, taken);
            boolean used = inputSlots.getItem(0).isEmpty(); // not if another mod stopped it
            if (!used || player.hasInfiniteMaterials() || !ToolConfig.TOOLKIT_ANVIL_DEGRADATION.get()) return;
            if (player.getRandom().nextFloat() >= ANVIL_WEAR_CHANCE) return;

            ItemStack toolkit = session.find(this, player);
            if (toolkit.isEmpty() && session.matches(taken)) toolkit = taken; // the Toolkit itself was just renamed
            if (toolkit.isEmpty()) return;
            UtilityToolkitItem.setData(toolkit, UtilityToolkitItem.data(toolkit).withWornAnvil());
            if (UtilityToolkitItem.data(toolkit).has(Workstation.ANVIL)) return;

            // It broke. The window closes by itself, because the Toolkit no longer has an Anvil.
            player.level().levelEvent(ANVIL_BREAK_EFFECT, player.blockPosition(), 0);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("toolleveling.utility_toolkit.anvil_broke")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
        }
    }

    /** The player's own Ender Chest. The Toolkit stores nothing. */
    private static class EnderChest extends ChestMenu {
        private final Session session;

        EnderChest(Session session, int id, Inventory inventory) {
            super(MenuType.GENERIC_9x3, id, inventory, inventory.player.getEnderChestInventory(), 3);
            this.session = session;
        }

        @Override
        public boolean stillValid(Player player) {
            return session.stillValid(this, player);
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            playEnderChestSound(player, false);
        }
    }
}
