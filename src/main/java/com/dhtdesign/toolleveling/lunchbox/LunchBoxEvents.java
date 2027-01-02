package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.advancement.ModAdvancement;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Automatic eating with the Advanced Lunch Box. It takes as long as eating the food by hand, but keeps your hands free.
 * It works from the accessory slot of the Tool Belt. Loose in the inventory it only works without Curios, or with
 * lunchBoxAutoEatRequiresCurios turned off.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class LunchBoxEvents {

    /** How often (in ticks) we look whether a player is hungry. */
    private static final int CHECK_INTERVAL = 10;

    /** A meal in progress or a refill waiting for the next normal hunger check. Neither is saved on the item. */
    private sealed interface EatingState permits Meal, Refill {}
    private record Meal(CarriedBox box, int slot, ItemStack food, int ticksLeft) implements EatingState {}
    private record Refill(CarriedBox box) implements EatingState {}

    /** One active state per player, server side only. */
    private static final Map<Player, EatingState> EATING = new WeakHashMap<>();

    // ---------------- Finding boxes ----------------

    /** All Lunch Boxes the player carries, in the order the counter looks at them: hands, Tool Belt, inventory. */
    public static List<CarriedBox> findBoxes(Player player) {
        List<CarriedBox> boxes = new ArrayList<>();
        for (ItemStack held : List.of(player.getMainHandItem(), player.getOffhandItem())) {
            if (LunchBoxItem.isLunchBox(held)) boxes.add(CarriedBox.loose(held));
        }
        boxes.addAll(inToolBelt(player));
        for (CarriedBox box : inInventory(player)) {
            if (boxes.stream().noneMatch(box::isSame)) boxes.add(box);
        }
        return boxes;
    }

    /** The basket in the Tool Belt that is in use, if there is one. */
    private static List<CarriedBox> inToolBelt(Player player) {
        CarriedBox box = CarriedBox.inBelt(ToolBelts.active(player));
        return box.get().isEmpty() ? List.of() : List.of(box);
    }

    private static List<CarriedBox> inInventory(Player player) {
        List<CarriedBox> boxes = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (LunchBoxItem.isLunchBox(inventory.getItem(slot))) boxes.add(CarriedBox.loose(inventory.getItem(slot)));
        }
        return boxes;
    }

    /** The boxes that feed this player by themselves: advanced, switched on, and in the right place. */
    public static List<CarriedBox> findAutoBoxes(Player player) {
        List<CarriedBox> boxes = new ArrayList<>();
        if (!ToolConfig.isLoaded() || !ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get()) return boxes;
        boxes.addAll(inToolBelt(player));
        if (!ModCompat.curiosLoaded() || !ToolConfig.LUNCH_BOX_AUTO_EAT_REQUIRES_CURIOS.get()) boxes.addAll(inInventory(player));
        boxes.removeIf(box -> !LunchBoxItem.isAdvanced(box.get()) || !LunchBoxItem.data(box.get()).autoEat());
        return boxes;
    }

    // ---------------- Eating ----------------

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator() || player.hasInfiniteMaterials()
                || !player.getFoodData().needsFood() || eatsByHand(player)) {
            EATING.remove(player);
            return;
        }
        EatingState state = EATING.get(player);
        if (state instanceof Meal meal) {
            continueMeal(player, meal);
        } else if (player.tickCount % CHECK_INTERVAL == 0) {
            startMeal(player, state instanceof Refill refill ? refill.box() : null);
        }
    }

    /** Never two meals at once. Other items, like a shield or a bow, don't stop automatic eating. */
    private static boolean eatsByHand(ServerPlayer player) {
        ItemStack used = player.getUseItem();
        return player.isUsingItem() && (used.has(DataComponents.FOOD) || LunchBoxItem.isLunchBox(used));
    }

    /** A refill bypasses the threshold only for the same, still eligible basket. */
    private static void startMeal(ServerPlayer player, CarriedBox refillBox) {
        EATING.remove(player);
        List<CarriedBox> available = findAutoBoxes(player);
        if (refillBox != null) {
            for (CarriedBox carried : available) {
                if (refillBox.isSame(carried) && LunchBoxItem.data(carried.get()).fillToFull()
                        && beginMeal(player, carried)) return;
            }
        }
        // No refill in progress: a fresh meal must satisfy the configured threshold.
        for (CarriedBox carried : available) {
            if (player.getFoodData().getFoodLevel() <= LunchBoxItem.threshold(carried.get())
                    && beginMeal(player, carried)) return;
        }
    }

    private static boolean beginMeal(ServerPlayer player, CarriedBox carried) {
        LunchBoxData data = LunchBoxItem.data(carried.get());
        int slot = FoodRules.nextSlot(data, player, true);
        if (slot < 0 || !FoodRules.canEatNow(player, data.get(slot))) return false;
        ItemStack food = data.get(slot).copyWithCount(1);
        EATING.put(player, new Meal(carried, slot, food, food.getUseDuration(player)));
        return true;
    }

    private static void continueMeal(ServerPlayer player, Meal meal) {
        // Stop if the box was put away, or the food was taken out, swapped or locked in the meantime.
        ItemStack box = meal.box().get();
        LunchBoxData data = LunchBoxItem.data(box);
        boolean stillThere = findAutoBoxes(player).stream().anyMatch(meal.box()::isSame)
                && ItemStack.isSameItemSameComponents(data.get(meal.slot()), meal.food())
                && !data.isLocked(meal.slot())
                && !FoodRules.isProtected(data.get(meal.slot()))
                && FoodRules.canStore(data.get(meal.slot()))
                && FoodRules.canEatNow(player, meal.food());
        if (!stillThere) {
            EATING.remove(player);
            return;
        }
        if (meal.ticksLeft() > 0) {
            chew(player, meal);
            EATING.put(player, new Meal(meal.box(), meal.slot(), meal.food(), meal.ticksLeft() - 1));
            return;
        }
        EATING.remove(player);
        LunchBoxItem.eat(box, meal.slot(), player.level(), player);
        meal.box().save(box);
        ModAdvancement.BALANCED_DIET.award(player);
        if (LunchBoxItem.data(box).fillToFull() && player.getFoodData().needsFood()) {
            EATING.put(player, new Refill(meal.box()));
        }
    }

    /** The eating sound and crumbs. Normally the player's own game makes them, but it doesn't know about this meal. */
    private static void chew(ServerPlayer player, Meal meal) {
        Consumable consumable = meal.food().get(DataComponents.CONSUMABLE);
        if (consumable == null || !consumable.shouldEmitParticlesAndSounds(meal.ticksLeft())) return;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), consumable.sound().value(),
                SoundSource.PLAYERS, 0.5f, 0.9f + player.getRandom().nextFloat() * 0.2f);
        if (!consumable.hasConsumeParticles()) return;
        Vec3 mouth = player.getEyePosition().add(player.getLookAngle().scale(0.4)).subtract(0, 0.25, 0);
        player.level().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(meal.food())),
                mouth.x, mouth.y, mouth.z, 4, 0.08, 0.08, 0.08, 0.03);
    }
}
