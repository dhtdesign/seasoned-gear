package com.dhtdesign.toolleveling.utilityupgrade;

import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.CarriedBox;
import com.dhtdesign.toolleveling.lunchbox.FoodRules;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouchItem;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouches;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Restocking moves real items from the main inventory, never from other storage or another player. */
@EventBusSubscriber(modid = "toolleveling")
public final class Restocking {
    private Restocking() {}

    /** The currently stored alchemical content, represented as an ordinary bottle. */
    public static ItemStack bottle(ItemStack flask) {
        if (PotionFlaskItem.getCharges(flask) <= 0) return ItemStack.EMPTY;
        var oil = PotionFlaskItem.oil(flask);
        if (oil != null) {
            String id = (PotionFlaskItem.concentrated(flask) ? "concentrated_" : "") + oil.itemId();
            return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("toolleveling", id)));
        }
        ItemStack potion = new ItemStack(Items.POTION);
        potion.set(DataComponents.POTION_CONTENTS, flask.get(DataComponents.POTION_CONTENTS));
        return potion;
    }

    /** Normalize alchemical source bottles: only the potion contents or oil variant can be stored in a flask. */
    private static ItemStack kind(ItemStack gear, ItemStack source) {
        if (gear.getItem() instanceof PotionFlaskItem && PotionFlaskItem.canCharge(source)) {
            ItemStack potion = new ItemStack(Items.POTION);
            potion.set(DataComponents.POTION_CONTENTS, source.get(DataComponents.POTION_CONTENTS));
            return potion;
        }
        return source;
    }

    public static void observe(ItemStack gear) {
        if (UtilityUpgrades.settings(gear) == null) return;
        if (gear.getItem() instanceof QuiverItem) {
            QuiverItem.allArrows(gear).forEach(stack -> UtilityUpgrades.remember(gear, stack));
        } else if (LunchBoxItem.isAdvanced(gear)) {
            var data = LunchBoxItem.data(gear);
            for (int i = 0; i < data.usedSlots(); i++) UtilityUpgrades.remember(gear, data.get(i));
            rememberSelected(gear, data.get(data.selected()));
        } else if (gear.getItem() instanceof PotionFlaskItem) {
            ItemStack bottle = bottle(gear);
            if (!bottle.isEmpty()) {
                RestockSettings settings = UtilityUpgrades.settings(gear);
                if (settings.known().size() != 1 || !settings.remembers(bottle)) {
                    gear.set(ModComponents.RESTOCK_SETTINGS.get(), new RestockSettings(settings.enabled(), settings.mode(), settings.reserve(),
                            List.of(ItemStackTemplate.fromNonEmptyStack(bottle))));
                }
                rememberSelected(gear, bottle);
            }
        }
    }

    public static void rememberSelected(ItemStack gear, ItemStack selected) {
        if (UtilityUpgrades.settings(gear) == null || selected.isEmpty()) return;
        ItemStackTemplate previous = gear.get(ModComponents.RESTOCK_SELECTED.get());
        if (previous == null || !same(previous.create(), selected))
            gear.set(ModComponents.RESTOCK_SELECTED.get(), ItemStackTemplate.fromNonEmptyStack(selected.copyWithCount(1)));
    }

    private static boolean same(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
    }

    private static boolean selected(ItemStack gear, ItemStack candidate, RestockSettings settings) {
        if (gear.getItem() instanceof RocketPouchItem) {
            int flight = RocketPouchItem.manualFlight(gear);
            if (flight == 0) flight = RocketPouchItem.selected(gear);
            if (flight == 0) {
                for (ItemStackTemplate known : settings.known()) {
                    int remembered = RocketPouchItem.flight(known.create());
                    if (remembered > 0 && (flight == 0 || remembered < flight)) flight = remembered;
                }
            }
            return RocketPouchItem.flight(candidate) == flight;
        }
        if (gear.getItem() instanceof QuiverItem) {
            var chosen = gear.get(QuiverItem.isCrossbowAmmo(candidate)
                    ? SpecialBoltItem.isBolt(candidate)
                      ? ModComponents.CHOSEN_SNIPER_BOLT.get() : ModComponents.CHOSEN_ROCKET.get()
                    : ModComponents.CHOSEN_ARROW.get());
            if (chosen != null) return same(chosen.create(), candidate);
            if (QuiverItem.isCrossbowAmmo(candidate)) return false;
            ItemStack first = QuiverItem.firstArrow(gear, stack -> !QuiverItem.isCrossbowAmmo(stack));
            if (!first.isEmpty()) return same(first, candidate);
            return settings.known().stream().map(ItemStackTemplate::create)
                    .filter(stack -> !QuiverItem.isCrossbowAmmo(stack)).findFirst().map(stack -> same(stack, candidate)).orElse(false);
        }
        ItemStack current = gear.getItem() instanceof PotionFlaskItem ? bottle(gear)
                : LunchBoxItem.data(gear).get(LunchBoxItem.data(gear).selected());
        if (!current.isEmpty()) return same(current, candidate);
        ItemStackTemplate previous = gear.get(ModComponents.RESTOCK_SELECTED.get());
        return previous != null && same(previous.create(), candidate);
    }

    private static boolean accepts(ItemStack gear, ItemStack source) {
        if (gear.getItem() instanceof RocketPouchItem) return RocketPouchItem.accepts(source);
        if (gear.getItem() instanceof QuiverItem) return QuiverItem.isArrow(source) || QuiverItem.isCombatRocket(source);
        if (LunchBoxItem.isAdvanced(gear)) return FoodRules.canStore(source);
        if (gear.getItem() instanceof PotionFlaskItem) {
            if (!PotionFlaskItem.canCharge(source) && PotionFlaskItem.bottleOil(source) == null) return false;
            ItemStack current = bottle(gear);
            return current.isEmpty() || same(current, kind(gear, source));
        }
        return false;
    }

    private static int insert(ItemStack gear, ItemStack source, int amount) {
        ItemStack offered = source.copyWithCount(amount);
        if (gear.getItem() instanceof QuiverItem) return QuiverItem.insert(gear, offered);
        if (LunchBoxItem.isAdvanced(gear)) {
            var data = LunchBoxItem.data(gear);
            int slot = data.selected();
            ItemStackTemplate previous = gear.get(ModComponents.RESTOCK_SELECTED.get());
            int preferred = 0;
            if (slot >= 0 && slot < LunchBoxItem.openSlots(gear) && data.usedSlots() <= LunchBoxItem.openSlots(gear)
                    && data.get(slot).isEmpty() && previous != null && same(previous.create(), source)) {
                preferred = Math.min(amount, source.getMaxStackSize());
                LunchBoxItem.setData(gear, data.withFood(slot, source.copyWithCount(preferred)));
                offered.shrink(preferred);
            }
            return preferred + LunchBoxItem.insert(gear, offered);
        }
        if (gear.getItem() instanceof PotionFlaskItem) {
            int charges = PotionFlaskItem.getCharges(gear);
            int added = Math.min(amount, PotionFlaskItem.maxCharges(gear) - charges);
            if (added <= 0) return 0;
            var oil = PotionFlaskItem.bottleOil(source);
            if (oil != null) PotionFlaskItem.setOil(gear, oil, PotionFlaskItem.bottleConcentrated(source), charges + added);
            else PotionFlaskItem.setCharges(gear, source.get(DataComponents.POTION_CONTENTS), charges + added);
            return added;
        }
        return 0;
    }

    private static int available(Inventory inventory, ItemStack source) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getItem(i);
            if (same(source, stack)) count += stack.getCount();
        }
        return count;
    }

    public static boolean refill(ItemStack gear, Inventory inventory) {
        if (gear.getCount() != 1 || !UtilityUpgrades.supported(gear) || !UtilityUpgrades.Upgrade.RESTOCK.enabled()) return false;
        RestockSettings settings = UtilityUpgrades.settings(gear);
        if (settings == null || !settings.enabled()) return false;
        observe(gear);
        settings = UtilityUpgrades.settings(gear);
        boolean changed = false;
        for (int i = 0; i < 36; i++) {
            ItemStack source = inventory.getItem(i);
            if (source.isEmpty() || !accepts(gear, source)) continue;
            ItemStack candidate = kind(gear, source);
            if (settings.mode() == RestockSettings.KNOWN && !settings.remembers(candidate)) continue;
            if (settings.mode() == RestockSettings.SELECTED && !selected(gear, candidate, settings)) continue;
            int amount = Math.min(source.getCount(), available(inventory, source) - settings.reserve());
            if (amount <= 0) continue;
            int inserted = insert(gear, source, amount);
            if (inserted > 0) {
                source.shrink(inserted);
                if (source.isEmpty()) inventory.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (changed) inventory.setChanged();
        return changed;
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || player.containerMenu != player.inventoryMenu || !UtilityUpgrades.Upgrade.RESTOCK.enabled()) return;
        int interval = ToolConfig.isLoaded() ? ToolConfig.RESTOCKING_CHECK_INTERVAL.get() : 20;
        if (player.tickCount % interval != 0) return;
        Inventory inventory = player.getInventory();
        List<ItemStack> carried = new ArrayList<>(QuiverEvents.findQuivers(player));
        carried.addAll(RocketPouches.carried(player));
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (LunchBoxItem.isAdvanced(stack) || stack.getItem() instanceof PotionFlaskItem) carried.add(stack);
        }
        for (ItemStack gear : carried) {
            if (player.isUsingItem() && player.getUseItem() == gear) continue;
            refill(gear, inventory);
        }
        for (ItemStack belt : ToolBelts.carried(player)) {
            CarriedBox carriedBox = CarriedBox.inBelt(belt);
            ItemStack box = carriedBox.get();
            if (refill(box, inventory)) carriedBox.save(box);
        }
    }
}
