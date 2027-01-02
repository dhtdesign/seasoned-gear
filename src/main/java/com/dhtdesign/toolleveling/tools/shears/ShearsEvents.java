package com.dhtdesign.toolleveling.tools.shears;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.axe.Lumberjack;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/**
 * Shears level up from 0 to 50, without tiers. This file has everything you do with a right-click:
 * - XP: 3 per wool, 5 for a mooshroom or bogged, 3 per honeycomb. (Leaves, vines and cobwebs: see ToolEvents.)
 * - Mass Shearing (from level 10): sneak + right-click a sheep also shears the sheep around it.
 * - Gentle Harvest (level 30): honeycomb without angry bees.
 * - Master Shearer (level 50): 1 or 2 extra wool, so 2 to 5 per sheep.
 * - The Void Filter and Magnet cards work on the wool, mushrooms and honeycomb too.
 * - Broken at a few uses left: they can't be used until repaired.
 * All the numbers are in config/ToolConfig.java, section "shears".
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ShearsEvents {

    /** True while Mass Shearing asks other mods about each extra sheep, so that doesn't start another round. */
    private static boolean askingPermission = false;

    // ---------------- Animals ----------------

    /** Right-click on an animal. Low priority: claim and protection mods go first. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (askingPermission) return;
        Player player = event.getEntity();
        ItemStack shears = event.getItemStack();
        Entity target = event.getTarget();
        if (!ToolProgression.isShears(shears) || !target.isAlive() || player.isSpectator()) return;

        if (ToolProgression.isBroken(shears)) {
            // Only stop what would use up the last durability: you can still trade, ride and so on.
            if (canShear(player, shears, target) || hasLeash(target) || hasShearableEquipment(target)) {
                sayBroken(player);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
            return;
        }
        // Cutting a lead comes first, like in normal Minecraft. The next click shears.
        if (hasLeash(target)) return;
        // Other animals and mobs: Minecraft (or their mod) does it as always, without XP.
        if (!(target instanceof Sheep) && !(target instanceof MushroomCow) && !(target instanceof Bogged)) return;

        List<LivingEntity> targets = new ArrayList<>();
        if (canShear(player, shears, target)) targets.add((LivingEntity) target);
        if (target instanceof Sheep sheep && player.isShiftKeyDown() && ShearsPerk.MASS_SHEARING.isOn(shears)) {
            targets.addAll(sheepAround(player, shears, sheep, targets.size()));
        }
        // Your own game only needs to know which click this is: Minecraft swings the shears, the server does the rest.
        if (targets.isEmpty() || !(player instanceof ServerPlayer serverPlayer)) return;

        boolean clickedReady = targets.getFirst() == target;
        for (LivingEntity animal : targets) {
            if (serverPlayer.getItemInHand(event.getHand()) != shears || ToolProgression.isBroken(shears)) break;
            if (animal != target && !mayShear(serverPlayer, animal, event.getHand())) continue;
            shearOne(serverPlayer, shears, animal, event.getHand());
        }
        event.setCanceled(true);
        // The clicked sheep had no wool: then your own game didn't swing, so the server tells it to.
        event.setCancellationResult(clickedReady ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
    }

    private static boolean canShear(Player player, ItemStack shears, Entity target) {
        return target instanceof IShearable shearable && shearable.isShearable(player, shears, target.level(), target.blockPosition());
    }

    /** The sheep with wool around the clicked one, closest first. `alreadyChosen` = 1 if the clicked sheep counts too. */
    private static List<Sheep> sheepAround(Player player, ItemStack shears, Sheep clicked, int alreadyChosen) {
        int level = ToolProgression.getLevel(shears);
        int radius = ShearsPerk.sheepRadius(level);
        AABB area = clicked.getBoundingBox().inflate(radius);
        return clicked.level().getEntitiesOfClass(Sheep.class, area, sheep -> sheep != clicked && sheep.isAlive()
                        && sheep.distanceToSqr(clicked) <= radius * radius && canShear(player, shears, sheep))
                .stream().sorted(Comparator.comparingDouble(sheep -> sheep.distanceToSqr(clicked)))
                .limit(Math.max(0, ShearsPerk.maxSheep(level) - alreadyChosen)).toList();
    }

    /** Asks claim and protection mods about each extra sheep, as if the player had clicked it. */
    private static boolean mayShear(ServerPlayer player, LivingEntity animal, InteractionHand hand) {
        askingPermission = true;
        try {
            return CommonHooks.onInteractEntity(player, animal, hand, new Vec3(0, animal.getBbHeight() / 2, 0)) == null;
        } finally {
            askingPermission = false;
        }
    }

    /** The same as Minecraft's shearing (ShearsItem.interactLivingEntity), plus Master Shearer, the cards and XP. */
    private static void shearOne(ServerPlayer player, ItemStack shears, LivingEntity animal, InteractionHand hand) {
        ServerLevel level = player.level();
        IShearable shearable = (IShearable) animal;
        BlockPos pos = animal.blockPosition();
        List<ItemStack> drops = new ArrayList<>(shearable.onSheared(player, shears, level, pos));

        if (animal instanceof Sheep && ShearsPerk.MASTER_SHEARER.isOn(shears)) addExtraWool(player, drops);
        int xp = 0;
        if (animal instanceof Sheep) {
            for (ItemStack drop : drops) {
                if (drop.is(ItemTags.WOOL)) xp += drop.getCount() * ToolConfig.SHEARS_XP_PER_WOOL.get();
            }
        } else if (!drops.isEmpty()) {
            xp = ToolConfig.SHEARS_XP_MUSHROOMS.get();
        }

        Magnet.dropItems(player, shears, drops, drop -> shearable.spawnShearedDrop(level, pos, drop));
        animal.gameEvent(GameEvent.SHEAR, player);
        wearAndXp(player, shears, hand, xp);
    }

    /** Vanilla gives 1 to 3 wool. 1 or 2 more of the same color makes 2 to 5. */
    private static void addExtraWool(ServerPlayer player, List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            if (!drop.is(ItemTags.WOOL)) continue;
            int min = ToolConfig.MASTER_SHEARER_EXTRA_WOOL_MIN.get();
            int max = Math.max(min, ToolConfig.MASTER_SHEARER_EXTRA_WOOL_MAX.get());
            int extra = min + player.getRandom().nextInt(max - min + 1);
            ItemStack wool = drop.copyWithCount(1);
            for (int i = 0; i < extra; i++) drops.add(wool.copy());
            return;
        }
    }

    /** One use of the shears: the low durability warning, 1 durability, and XP. */
    private static void wearAndXp(ServerPlayer player, ItemStack shears, InteractionHand hand, int xp) {
        int before = ToolProgression.usesLeft(shears);
        shears.hurtAndBreak(1, player, hand.asEquipmentSlot());
        int after = ToolProgression.usesLeft(shears);
        if (shears.isDamageableItem() && after < before) ToolProgression.warnDurability(player, shears, before, after);
        if (xp > 0) ToolProgression.addXp(player, shears, xp); // last: a level-up message is more important than the warning
    }

    // ---------------- Beehives ----------------

    /** Right-click on a full beehive or bee nest. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.BLOCK) return;
        Player player = event.getPlayer();
        ItemStack shears = player == null ? ItemStack.EMPTY : player.getItemInHand(event.getHand());
        if (!ToolProgression.isShears(shears)) return;
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        boolean fullHive = state.getBlock() instanceof BeehiveBlock
                && state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS;

        if (ToolProgression.isBroken(shears)) {
            if (fullHive || state.getBlock() instanceof PumpkinBlock) {
                sayBroken(player);
                event.cancelWithResult(InteractionResult.FAIL);
            }
            return;
        }
        // Hives of other mods with their own rules keep those: only the normal beehive block is done here.
        if (!fullHive || state.getBlock().getClass() != BeehiveBlock.class) return;
        if (player instanceof ServerPlayer serverPlayer) {
            harvestHoneycomb(serverPlayer, shears, event.getHand(), pos, state);
            event.cancelWithResult(InteractionResult.SUCCESS);
        }
    }

    /** The same as Minecraft's harvest (BeehiveBlock.useItemOn), plus Gentle Harvest, the cards and XP. */
    private static void harvestHoneycomb(ServerPlayer player, ItemStack shears, InteractionHand hand, BlockPos pos, BlockState state) {
        ServerLevel level = player.level();
        List<ItemStack> drops = new ArrayList<>();
        Block.dropFromBlockInteractLootTable(level, BuiltInLootTables.HARVEST_BEEHIVE, pos, state, level.getBlockEntity(pos),
                shears, player, (sameLevel, drop) -> drops.add(drop));
        int combs = 0;
        for (ItemStack drop : drops) {
            if (drop.is(Items.HONEYCOMB)) combs += drop.getCount();
        }
        Magnet.dropItems(player, shears, drops, drop -> Block.popResource(level, pos, drop));

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(player, GameEvent.SHEAR, pos);
        player.awardStat(Stats.ITEM_USED.get(shears.getItem()));

        BeehiveBlock hive = (BeehiveBlock) state.getBlock();
        if (ShearsPerk.GENTLE_HARVEST.isOn(shears) || CampfireBlock.isSmokeyPos(level, pos)) {
            hive.resetHoneyLevel(level, state, pos); // the bees stay inside and calm
        } else {
            if (level.getBlockEntity(pos) instanceof BeehiveBlockEntity bees && !bees.isEmpty()) angerNearbyBees(level, pos);
            hive.releaseBeesAndResetHoneyLevel(level, state, pos, player, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
        }
        wearAndXp(player, shears, hand, combs * ToolConfig.SHEARS_XP_PER_HONEYCOMB.get());
    }

    /** A copy of Minecraft's own BeehiveBlock.angerNearbyBees, which is private. */
    private static void angerNearbyBees(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(8.0, 6.0, 8.0);
        List<Player> players = level.getEntitiesOfClass(Player.class, area);
        if (players.isEmpty()) return;
        for (Bee bee : level.getEntitiesOfClass(Bee.class, area)) {
            if (bee.getTarget() == null) bee.setTarget(Util.getRandom(players, level.getRandom()));
        }
    }

    // ---------------- XP for blocks ----------------

    /** Leaves, vines and cobwebs that no player placed. Called just after the block broke, so `state` is what it was. */
    public static boolean isNaturalCutting(ServerLevel level, BlockPos pos, BlockState state) {
        if (!HedgeTrimmer.isLeafVineOrCobweb(state)) return false;
        return state.is(BlockTags.LEAVES) ? Lumberjack.isNaturalLeaf(state) : !PlacedVines.isPlaced(level, pos);
    }

    // ---------------- Broken state ----------------

    private static boolean hasLeash(Entity target) {
        return target instanceof Leashable leashable && leashable.isLeashed() || !Leashable.leashableLeashedTo(target).isEmpty();
    }

    /** Wears something that shears can take off, like wolf armor or a saddle. */
    private static boolean hasShearableEquipment(Entity target) {
        if (!(target instanceof LivingEntity living) || target instanceof Player) return false;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            Equippable equippable = living.getItemBySlot(slot).get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.canBeSheared()) return true;
        }
        return false;
    }

    private static void sayBroken(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal("Your shears are broken. Repair them first.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }
}
