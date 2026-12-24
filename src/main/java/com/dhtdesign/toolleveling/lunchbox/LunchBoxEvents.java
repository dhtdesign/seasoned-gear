package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.config.ToolConfig;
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
 * With Curios the box must be in the belt slot (lunchBoxAutoEatRequiresCurios), without Curios anywhere in the inventory.
 */
@EventBusSubscriber(modid = "toolleveling")
public class LunchBoxEvents {

    /** How often (in ticks) we look whether a player is hungry. */
    private static final int CHECK_INTERVAL = 10;

    /** An automatic meal: the box, the slot, the food (to notice it when it is swapped) and the ticks left. */
    private record Meal(ItemStack box, int slot, ItemStack food, int ticksLeft) {
    }

    /** Server side only. */
    private static final Map<Player, Meal> MEALS = new WeakHashMap<>();

    // ---------------- Finding boxes ----------------

    /** All Lunch Boxes the player carries, in the order the counter looks at them: hands, Curios, inventory. */
    public static List<ItemStack> findBoxes(Player player) {
        List<ItemStack> boxes = new ArrayList<>();
        for (ItemStack held : List.of(player.getMainHandItem(), player.getOffhandItem())) {
            if (LunchBoxItem.isLunchBox(held)) boxes.add(held);
        }
        if (ModCompat.curiosLoaded()) boxes.addAll(CuriosCompat.findLunchBoxes(player));
        for (ItemStack box : inInventory(player)) {
            if (boxes.stream().noneMatch(found -> found == box)) boxes.add(box);
        }
        return boxes;
    }

    private static List<ItemStack> inInventory(Player player) {
        List<ItemStack> boxes = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (LunchBoxItem.isLunchBox(inventory.getItem(slot))) boxes.add(inventory.getItem(slot));
        }
        return boxes;
    }

    /** The boxes that feed this player by themselves: advanced, switched on, and in the right place. */
    public static List<ItemStack> findAutoBoxes(Player player) {
        List<ItemStack> boxes = new ArrayList<>();
        if (!ToolConfig.isLoaded() || !ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get()) return boxes;
        boolean curios = ModCompat.curiosLoaded();
        if (curios) boxes.addAll(CuriosCompat.findLunchBoxes(player));
        if (!curios || !ToolConfig.LUNCH_BOX_AUTO_EAT_REQUIRES_CURIOS.get()) boxes.addAll(inInventory(player));
        boxes.removeIf(box -> !LunchBoxItem.isAdvanced(box) || !LunchBoxItem.data(box).autoEat());
        return boxes;
    }

    // ---------------- Eating ----------------

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator() || player.hasInfiniteMaterials() || eatsByHand(player)) {
            MEALS.remove(player);
            return;
        }
        Meal meal = MEALS.get(player);
        if (meal != null) {
            continueMeal(player, meal);
        } else if (player.tickCount % CHECK_INTERVAL == 0 && player.getFoodData().needsFood()) {
            startMeal(player);
        }
    }

    /** Never two meals at once. Other items, like a shield or a bow, don't stop automatic eating. */
    private static boolean eatsByHand(ServerPlayer player) {
        ItemStack used = player.getUseItem();
        return player.isUsingItem() && (used.has(DataComponents.FOOD) || LunchBoxItem.isLunchBox(used));
    }

    private static void startMeal(ServerPlayer player) {
        for (ItemStack box : findAutoBoxes(player)) {
            if (player.getFoodData().getFoodLevel() > LunchBoxItem.threshold(box)) continue;
            LunchBoxData data = LunchBoxItem.data(box);
            int slot = FoodRules.nextSlot(data, player, true);
            if (slot < 0 || !FoodRules.canEatNow(player, data.get(slot))) continue;
            ItemStack food = data.get(slot).copyWithCount(1);
            MEALS.put(player, new Meal(box, slot, food, food.getUseDuration(player)));
            return;
        }
    }

    private static void continueMeal(ServerPlayer player, Meal meal) {
        // Stop if the box was put away, or the food was taken out, swapped or locked in the meantime.
        LunchBoxData data = LunchBoxItem.data(meal.box());
        boolean stillThere = findAutoBoxes(player).stream().anyMatch(box -> box == meal.box())
                && ItemStack.isSameItemSameComponents(data.get(meal.slot()), meal.food())
                && !data.isLocked(meal.slot())
                && FoodRules.canEatNow(player, meal.food());
        if (!stillThere) {
            MEALS.remove(player);
            return;
        }
        if (meal.ticksLeft() > 0) {
            chew(player, meal);
            MEALS.put(player, new Meal(meal.box(), meal.slot(), meal.food(), meal.ticksLeft() - 1));
            return;
        }
        MEALS.remove(player);
        LunchBoxItem.eat(meal.box(), meal.slot(), player.level(), player);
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
