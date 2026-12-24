package com.dhtdesign.toolleveling.tools.fishingrod;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Fishing rods level up:
 * - XP for every catch: fish 5 (fishingXpFish), junk 1 (fishingXpJunk), treasure 10 (fishingXpTreasure).
 * - Levels ending in 0: fish bite biteSpeedBonus (20%) faster (see FishingBobber), and fishingLuckBonus (+1) luck.
 *   Luck works like the Luck of the Sea enchantment: more treasure, less junk. Both add to Lure and Luck of the Sea.
 * - Levels ending in 5: +50% durability (fishingDurabilityBonus) instead of the usual 25%.
 * - Six perks with their own switch, see FishingPerk. The ones that give extra items are here: they come on top of the catch,
 *   cost no durability, give no experience orbs, go through the Void Filter and never start another perk.
 * - Broken at a few uses left: it can't be cast until repaired.
 */
@EventBusSubscriber(modid = "toolleveling")
public class FishingEvents {

    /** Name of our luck bonus on the rod (the tooltip hides its text line, because the luck icon shows it). */
    public static final Identifier LUCK_ID = Identifier.fromNamespaceAndPath("toolleveling", "fishing_luck");

    /** Most durability one reel-in can cost (pulling a mob or boat). */
    private static final int MAX_REEL_COST = 5;

    /** The leveling rod the player is fishing with (main hand first, like Minecraft), or EMPTY. */
    static ItemStack heldRod(Player player) {
        ItemStack main = player.getMainHandItem();
        if (ToolProgression.isFishingRod(main)) return main;
        ItemStack off = player.getOffhandItem();
        return ToolProgression.isFishingRod(off) ? off : ItemStack.EMPTY;
    }

    // ---------------- A catch: XP and extra items ----------------

    /** Every fish that Bountiful Catch can double. A data pack can add more. */
    private static final TagKey<Item> BOUNTIFUL_FISH =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("toolleveling", "bountiful_catch_fish"));

    /** Something was caught. (Pulling in a mob or an empty line doesn't count.) Lowest priority: other mods may cancel the catch. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCatch(ItemFishedEvent event) {
        FAST_CATCH.clear();
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack rod = heldRod(player);
        if (rod.isEmpty()) return;
        // Rods that leveled up before the durability bonus was changed get the right durability here.
        if (ToolProgression.hasProgress(rod)) ToolProgression.applyDurabilityPerk(rod);
        if (!player.isCreative()) ToolProgression.checkDurabilityWarnings(player, rod, event.getRodDamage());

        FishingHook hook = event.getHookEntity();
        if (FishingPerk.DEEP_ANGLER.works(rod)) FAST_CATCH.addAll(event.getDrops());
        int xp = 0; // normally one item; if another mod adds more, the best one counts
        for (ItemStack caught : event.getDrops()) xp = Math.max(xp, xpFor(caught));

        // The extra items. Each one only looks at the original catch, so they never start each other.
        ItemStack secondFish = bountifulCatch(player, rod, event.getDrops());
        if (!secondFish.isEmpty()) {
            xp += ToolConfig.FISHING_XP_FISH.get();
            throwToPlayer(player, hook, rod, secondFish);
        }
        MutableComponent found = Component.empty();
        double shipwreck = FishingPerk.SHIPWRECK_TREASURE.valueFor(rod) * FishingPerk.specialLootMultiplier(rod);
        if (specialLoot(player, hook, rod, "Shipwreck treasure", BuiltInLootTables.SHIPWRECK_TREASURE, shipwreck, found)) {
            xp += ToolConfig.FISHING_XP_TREASURE.get();
        }
        if (FishingPerk.TREASURE_SENSE.works(rod)) {
            for (SpecialFishingLoot.Source source : SpecialFishingLoot.sources()) {
                double chance = source.chance() * FishingPerk.specialLootMultiplier(rod);
                if (specialLoot(player, hook, rod, source.name(), source.lootTable(), chance, found)) {
                    xp += ToolConfig.FISHING_XP_TREASURE.get();
                }
            }
        }

        if (xp > 0) ToolProgression.addXp(player, rod, xp);
        // After the XP, because a level-up message uses the same line on the screen.
        if (!found.getSiblings().isEmpty()) {
            player.sendSystemMessage(found.withStyle(ChatFormatting.GOLD), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.8f);
        }
    }

    /** XP for one caught item. */
    private static int xpFor(ItemStack caught) {
        if (caught.isEmpty()) return 0;
        if (isFish(caught)) return ToolConfig.FISHING_XP_FISH.get();
        return isTreasure(caught) ? ToolConfig.FISHING_XP_TREASURE.get() : ToolConfig.FISHING_XP_JUNK.get();
    }

    private static boolean isFish(ItemStack caught) {
        return caught.is(ItemTags.FISHES) || caught.is(BOUNTIFUL_FISH);
    }

    /** Junk rods are never enchanted and treasure rods always are, so that tells them apart. */
    static boolean isTreasure(ItemStack caught) {
        if (caught.isEmpty() || isFish(caught)) return false;
        String id = BuiltInRegistries.ITEM.getKey(caught.getItem()).toString();
        // An enchanted book keeps its enchantments apart, but it's in the list.
        return caught.isEnchanted() || ToolConfig.FISHING_TREASURE_ITEMS.get().contains(id);
    }

    /** Bountiful Catch: one more of the fish that was caught, or EMPTY. One try per catch. */
    private static ItemStack bountifulCatch(ServerPlayer player, ItemStack rod, List<ItemStack> drops) {
        double chance = FishingPerk.BOUNTIFUL_CATCH.valueFor(rod);
        if (chance <= 0) return ItemStack.EMPTY;
        for (ItemStack caught : drops) {
            if (!caught.is(BOUNTIFUL_FISH)) continue;
            return player.getRandom().nextDouble() < chance ? caught.copyWithCount(1) : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    /** Shipwreck Treasure and Treasure Sense: maybe throws one item from the loot table to the player. True if it did. */
    private static boolean specialLoot(ServerPlayer player, FishingHook hook, ItemStack rod, String name,
                                       ResourceKey<LootTable> lootTable, double chance, MutableComponent message) {
        if (chance <= 0 || player.getRandom().nextDouble() >= chance) return false;
        ItemStack item = SpecialFishingLoot.pickItem(player, hook.position(), lootTable);
        if (item.isEmpty()) return false;
        if (!message.getSiblings().isEmpty()) message.append(" ");
        message.append(Component.literal(name + ": ").append(item.getHoverName()).append("!"));
        throwToPlayer(player, hook, rod, item);
        return true;
    }

    /** An extra item flies from the bobber to the player, the same way as a caught fish. Unless the Void Filter destroys it. */
    private static void throwToPlayer(ServerPlayer player, FishingHook hook, ItemStack rod, ItemStack stack) {
        for (ItemStack wanted : VoidFilter.withoutSelected(rod, List.of(stack))) {
            ItemEntity item = new ItemEntity(player.level(), hook.getX(), hook.getY(), hook.getZ(), wanted);
            launch(item, player, rod);
            player.level().addFreshEntity(item);
        }
    }

    // ---------------- Deep Angler: faster retrieval ----------------

    /** The stacks of a catch that Minecraft is about to throw to the player. Emptied at every new catch. */
    private static final List<ItemStack> FAST_CATCH = new ArrayList<>();

    /** Items that fly faster, with the player they fly to. They need help to stop, or they could shoot past. (Server only.) */
    private static final Map<ItemEntity, UUID> FAST_ITEMS = new WeakHashMap<>();
    private static final int MAX_FLIGHT_TICKS = 40;

    /** Minecraft makes the item entities itself, so catch them when they appear in the world. */
    @SubscribeEvent
    public static void onItemAppears(EntityJoinLevelEvent event) {
        if (FAST_CATCH.isEmpty() || event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        ItemStack stack = item.getItem();
        // == on purpose: the very same stack, not one that looks the same.
        if (!FAST_CATCH.removeIf(caught -> caught == stack)) return;
        // The rod is still in the hand of the one player whose bobber is here.
        for (Player player : event.getLevel().players()) {
            if (player.fishing != null && player.fishing.position().equals(item.position())) {
                launch(item, player, heldRod(player));
                return;
            }
        }
    }

    /**
     * Throws an item from the bobber to the player like Minecraft does, or faster with Deep Angler (1.75 = 75% faster).
     * It starts at the surface: from deeper down it would hit the side of the shore.
     * The extra throw upwards doesn't get stronger, that's enough to clear the shore.
     */
    private static void launch(ItemEntity item, Player player, ItemStack rod) {
        double speed = FishingPerk.retrievalSpeed(rod);
        if (FishingPerk.DEEP_ANGLER.works(rod)) item.setPos(FishingBobber.surfaceAbove(item.level(), item.position()));
        Vec3 path = player.position().subtract(item.position());
        item.setDeltaMovement(path.scale(0.1 * speed).add(0, Math.sqrt(path.length()) * 0.08, 0));
        if (speed > 1) FAST_ITEMS.put(item, player.getUUID());
    }

    /** Lets a fast item end exactly at the player, and stops it there. */
    @SubscribeEvent
    public static void onItemTick(EntityTickEvent.Pre event) {
        if (FAST_ITEMS.isEmpty() || !(event.getEntity() instanceof ItemEntity item) || item.level().isClientSide()) return;
        UUID id = FAST_ITEMS.get(item);
        if (id == null) return;
        Player player = item.level().getPlayerByUUID(id);
        if (player == null || item.tickCount > MAX_FLIGHT_TICKS) {
            FAST_ITEMS.remove(item);
            return;
        }
        Vec3 path = player.position().add(0, 0.5, 0).subtract(item.position());
        Vec3 speed = item.getDeltaMovement();
        if (path.horizontalDistance() < 0.5) { // it's there
            item.setDeltaMovement(0, Math.min(0, speed.y), 0);
            FAST_ITEMS.remove(item);
        } else if (path.horizontalDistance() <= speed.horizontalDistance()) { // it would fly past in this tick
            item.setDeltaMovement(path);
        }
    }

    // ---------------- Better treasure ----------------

    /** Luck while the rod is held. Minecraft adds it to Luck of the Sea when it picks the catch. */
    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!ToolProgression.isFishingRod(stack) || !ToolConfig.isLoaded()) return;
        double luck = ToolProgression.fishingLuck(stack);
        if (luck <= 0) return;
        event.addModifier(Attributes.LUCK,
                new AttributeModifier(LUCK_ID, luck, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND);
    }

    // ---------------- Broken state ----------------

    /** Right-click with a rod: a broken rod can't be cast, and reeling in never uses up the last durability. */
    @SubscribeEvent
    public static void onUseRod(PlayerInteractEvent.RightClickItem event) {
        ItemStack rod = event.getItemStack();
        if (!ToolProgression.isFishingRod(rod)) return;
        Player player = event.getEntity();

        if (player.fishing == null) {
            if (!ToolProgression.isBroken(rod)) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.PASS); // PASS: the other hand can still be used
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.literal("Your fishing rod is broken. Repair it first.")
                        .withStyle(ChatFormatting.RED), true);
            }
            return;
        }

        // Reeling in: Minecraft handles it, unless the rod is so worn that pulling a mob could destroy it.
        if (!(player instanceof ServerPlayer serverPlayer) || player.isCreative()) return;
        if (ToolProgression.usesLeft(rod) - MAX_REEL_COST >= ToolProgression.brokenAt()) return;
        reelInCarefully(serverPlayer, rod, event);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** The same as Minecraft's reeling in (FishingRodItem.use), but the rod stops at the broken state. */
    private static void reelInCarefully(ServerPlayer player, ItemStack rod, PlayerInteractEvent.RightClickItem event) {
        FishingHook hook = player.fishing;
        boolean noCatch = hook.getHookedIn() != null || hook.onGround(); // onCatch gives the warning for catches
        int cost = hook.retrieve(rod);
        cost = Math.min(cost, ToolProgression.usesLeft(rod) - ToolProgression.brokenAt());
        if (cost > 0) {
            if (noCatch) ToolProgression.checkDurabilityWarnings(player, rod, cost);
            rod.hurtAndBreak(cost, player, event.getHand().asEquipmentSlot());
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE,
                SoundSource.NEUTRAL, 1.0F, 0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F));
        rod.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
    }
}
