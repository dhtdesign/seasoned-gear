package com.dhtdesign.toolleveling.tools.brush;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tome.AncientTome;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Brushes level up:
 * - XP for every suspicious block you brush out: 30 (brushXpPerBlock), plus 20 for each pottery sherd (brushXpSherd) and
 *   30 for each smithing template (brushXpTemplate) that comes out of it.
 * - Levels ending in 0: speedBonus (20%) faster brushing. Levels ending in 5: +50% durability (brushDurabilityBonus).
 * - Five perks with their own switch, see BrushPerk. Hidden Relics and Ancient Discovery give extra items: they appear in the
 *   same place as the normal one, cost no durability and never start each other.
 * - Any brush, also at level 0, can find an Ancient Tome (tome/AncientTome) in a suspicious block: ancientTomeChance (3%).
 * - Broken at a few uses left: it can't brush until repaired.
 *
 * How Minecraft brushes: while you hold right-click it makes one stroke every 10 ticks, and the 10th stroke finishes the block.
 */
@EventBusSubscriber(modid = "toolleveling")
public class BrushEvents {

    /** What Ancient Discovery can find. A data pack can replace this file: data/toolleveling/loot_table/archaeology/ancient_discovery.json. */
    static final ResourceKey<LootTable> ANCIENT_DISCOVERY_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("toolleveling", "archaeology/ancient_discovery"));

    private static final int STROKE_TICKS = 10;
    /** The stroke is made on the 5th tick of every 10 (see BrushItem.onUseTick). */
    private static final int STROKE_AT = 5;

    // ---------------- Broken state ----------------

    /** A broken brush can't start brushing. */
    @SubscribeEvent
    public static void onStartBrushing(LivingEntityUseItemEvent.Start event) {
        ItemStack brush = event.getItem();
        if (!ToolProgression.isBrush(brush) || !ToolConfig.isLoaded()) return;
        if (ToolProgression.isBroken(brush)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal("Your brush is broken. Repair it first.").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        extraTicks(event.getEntity()).put(event.getEntity(), 0f);
    }

    // ---------------- Faster brushing ----------------

    /** The part of a tick each player is ahead. Two maps: in singleplayer the server's and the client's player count as the same key. */
    private static final Map<LivingEntity, Float> SERVER_EXTRA_TICKS = new WeakHashMap<>();
    private static final Map<LivingEntity, Float> CLIENT_EXTRA_TICKS = new WeakHashMap<>();

    private static Map<LivingEntity, Float> extraTicks(LivingEntity entity) {
        return entity.level().isClientSide() ? CLIENT_EXTRA_TICKS : SERVER_EXTRA_TICKS;
    }

    /** Every tick while brushing, on both sides, just before Minecraft handles that tick. */
    @SubscribeEvent
    public static void onBrushTick(LivingEntityUseItemEvent.Tick event) {
        ItemStack brush = event.getItem();
        if (!ToolProgression.isBrush(brush) || !ToolConfig.isLoaded() || !(event.getEntity() instanceof Player player)) return;
        // It broke on the last block and the button is still held: stop, or it would lose its last durability.
        if (ToolProgression.isBroken(brush)) {
            event.setCanceled(true);
            return;
        }

        int useDuration = brush.getUseDuration(player);
        int elapsed = useDuration - event.getDuration() + 1; // counted like BrushItem does
        float speed = ToolProgression.brushSpeedMultiplier(brush);
        if (speed > 1.0f) {
            // Skip ticks to go faster, but never jump over a stroke: then the rest waits for the next tick.
            Map<LivingEntity, Float> map = extraTicks(player);
            float extra = Math.min(STROKE_TICKS, map.getOrDefault(player, 0f) + speed - 1.0f);
            while (extra >= 1.0f && elapsed % STROKE_TICKS != STROKE_AT && elapsed < useDuration) {
                elapsed++;
                extra--;
            }
            map.put(player, extra);
            event.setDuration(useDuration - elapsed + 1);
        }
        if (elapsed % STROKE_TICKS == STROKE_AT && player instanceof ServerPlayer serverPlayer) {
            beforeStroke(serverPlayer, brush, speed);
        }
    }

    // ---------------- One stroke ----------------

    /** What we know about a suspicious block just before a stroke, because it's gone after the last one. */
    private record Stroke(ItemStack brush, int usesLeft, BrushableBlockEntity block, ItemStack item, ResourceKey<LootTable> lootTable,
                          Direction side) {
    }

    /** The stroke each player makes in this tick. (Server only.) */
    private static final Map<ServerPlayer, Stroke> STROKES = new WeakHashMap<>();

    // Private fields of the suspicious block. Check the names again after a Minecraft update.
    private static final Field LOOT_TABLE = ObfuscationReflectionHelper.findField(BrushableBlockEntity.class, "lootTable");
    private static final Field COOLDOWN_ENDS = ObfuscationReflectionHelper.findField(BrushableBlockEntity.class, "coolDownEndsAtTick");

    private static void beforeStroke(ServerPlayer player, ItemStack brush, float speed) {
        // The same search as BrushItem.
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.CAN_BE_PICKED, player.blockInteractionRange());
        if (hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult blockHit)) return;
        if (!(player.level().getBlockEntity(blockHit.getBlockPos()) instanceof BrushableBlockEntity block)) return;
        try {
            // Minecraft forgets the loot table at the first stroke. Hidden Relics needs it at the last one, so keep it on the block.
            @SuppressWarnings("unchecked")
            ResourceKey<LootTable> lootTable = (ResourceKey<LootTable>) LOOT_TABLE.get(block);
            if (lootTable != null) block.setData(ModAttachments.SUSPICIOUS_LOOT_TABLE, lootTable);
            if (speed > 1.0f) shortenCooldown(block, player.level().getGameTime(), speed);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Can't read or change the suspicious block", e);
        }
        Direction side = block.getHitDirection() != null ? block.getHitDirection() : blockHit.getDirection();
        STROKES.put(player, new Stroke(brush, ToolProgression.usesLeft(brush), block, block.getItem().copy(),
                block.getExistingDataOrNull(ModAttachments.SUSPICIOUS_LOOT_TABLE), side));
    }

    /**
     * A suspicious block ignores strokes for 10 ticks after each one. Faster brushes come back sooner, so let them through.
     * One tick less than the average time between strokes, because whole ticks make that time go up and down a little.
     */
    private static void shortenCooldown(BrushableBlockEntity block, long now, float speed) throws IllegalAccessException {
        long ends = COOLDOWN_ENDS.getLong(block);
        long lastStroke = ends - STROKE_TICKS;
        int wait = Math.max(1, (int) (STROKE_TICKS / speed) - 1);
        if (now < ends && now >= lastStroke + wait) COOLDOWN_ENDS.setLong(block, now);
    }

    /** Later in the same tick, after Minecraft made the stroke: was it the last one? */
    @SubscribeEvent
    public static void afterStroke(PlayerTickEvent.Post event) {
        if (STROKES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) return;
        Stroke stroke = STROKES.remove(player);
        if (stroke != null && stroke.block().isRemoved()) onExcavated(player, player.level(), stroke);
    }

    // ---------------- A block is brushed out ----------------

    private static void onExcavated(ServerPlayer player, ServerLevel level, Stroke stroke) {
        ItemStack brush = stroke.brush();
        // All the chances first: the last use can break the brush, but this block still counts.
        double relicChance = BrushPerk.HIDDEN_RELICS.valueFor(brush);
        double discoveryChance = BrushPerk.ANCIENT_DISCOVERY.valueFor(brush);
        payDurability(player, stroke);

        int xp = ToolConfig.BRUSH_XP_EXCAVATION.get() + xpFor(stroke.item());
        MutableComponent found = Component.empty();
        if (stroke.lootTable() != null && player.getRandom().nextDouble() < relicChance) {
            xp += giveExtra(player, level, stroke, "Hidden Relics", stroke.lootTable(), found);
        }
        if (player.getRandom().nextDouble() < discoveryChance) {
            xp += giveExtra(player, level, stroke, "Ancient Discovery", ANCIENT_DISCOVERY_LOOT, found);
        }

        // Only blocks that had loot: an empty one placed with commands gives no tomes.
        if (stroke.lootTable() != null && ToolConfig.ANCIENT_TOME_ENABLED.get()
                && player.getRandom().nextDouble() < ToolConfig.ANCIENT_TOME_CHANCE.get()) {
            ItemStack tome = AncientTome.random(level.registryAccess(), player.getRandom());
            if (!tome.isEmpty()) dropExtra(level, stroke, "Ancient Tome", tome, AncientTome.enchantmentName(tome), found);
        }

        if (xp > 0) ToolProgression.addXp(player, brush, xp);
        // After the XP, because a level-up message uses the same line on the screen.
        if (!found.getSiblings().isEmpty()) {
            player.sendSystemMessage(found.withStyle(ChatFormatting.GOLD), true);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.8f);
        }
    }

    /** Minecraft already took the durability (unless Unbreaking saved it). Careful Excavation may give it back. */
    private static void payDurability(ServerPlayer player, Stroke stroke) {
        ItemStack brush = stroke.brush();
        int lost = stroke.usesLeft() - ToolProgression.usesLeft(brush);
        if (lost <= 0 || brush.isEmpty()) return;
        // Not BrushPerk.valueFor: that is 0 when this very use just broke the brush.
        double chance = BrushPerk.CAREFUL_EXCAVATION.isOn(brush) ? BrushPerk.CAREFUL_EXCAVATION.value(ToolProgression.getLevel(brush)) : 0;
        if (player.getRandom().nextDouble() < chance) {
            brush.setDamageValue(brush.getDamageValue() - lost);
        } else {
            ToolProgression.warnDurability(player, brush, stroke.usesLeft(), stroke.usesLeft() - lost);
        }
    }

    /** XP for one item that came out of a block, on top of the XP for the block itself. */
    private static int xpFor(ItemStack item) {
        if (item.is(ItemTags.DECORATED_POT_SHERDS)) return ToolConfig.BRUSH_XP_SHERD.get();
        return item.getItem() instanceof SmithingTemplateItem ? ToolConfig.BRUSH_XP_TEMPLATE.get() : 0;
    }

    /** Drops an extra item from the loot table where the normal one appeared. Returns the XP for it. */
    private static int giveExtra(ServerPlayer player, ServerLevel level, Stroke stroke, String name, ResourceKey<LootTable> lootTable,
                                 MutableComponent message) {
        BlockPos pos = stroke.block().getBlockPos();
        LootParams params = lootParams(level, Vec3.atCenterOf(pos), player, stroke.brush(), player.getLuck());
        List<ItemStack> loot = level.getServer().reloadableRegistries().getLootTable(lootTable).getRandomItems(params);
        int xp = 0;
        for (ItemStack item : loot) {
            if (item.isEmpty()) continue;
            xp += xpFor(item);
            dropExtra(level, stroke, name, item, item.getHoverName(), message);
        }
        return xp;
    }

    /** Drops one extra item where the normal one appeared, and adds "name: what!" to the message. */
    private static void dropExtra(ServerLevel level, Stroke stroke, String name, ItemStack item, Component what, MutableComponent message) {
        if (!message.getSiblings().isEmpty()) message.append(" ");
        message.append(Component.literal(name + ": ").append(what.copy().withStyle(ChatFormatting.GOLD)).append("!"));
        Vec3 place = Vec3.atCenterOf(stroke.block().getBlockPos().relative(stroke.side()));
        ItemEntity entity = new ItemEntity(level, place.x, place.y, place.z, item);
        entity.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(entity);
    }

    /** What an archaeology loot table wants to know, the same as when Minecraft uses one. */
    static LootParams lootParams(ServerLevel level, Vec3 position, LivingEntity user, ItemStack brush, float luck) {
        return new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, position)
                .withLuck(luck)
                .withParameter(LootContextParams.THIS_ENTITY, user)
                .withParameter(LootContextParams.TOOL, brush)
                .create(LootContextParamSets.ARCHAEOLOGY);
    }
}
