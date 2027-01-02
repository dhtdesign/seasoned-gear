package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplateTimers;
import com.dhtdesign.toolleveling.enchanting.StoredLapis;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import com.dhtdesign.toolleveling.tools.trident.ThrownTridentPerks;
import com.dhtdesign.toolleveling.upgrade.magnet.MagnetPull;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Registers "data attachments": extra data we save on game objects.
 * PLACED_LOGS is saved on each chunk and remembers which logs a player placed (so they don't count as trees).
 * PLACED_SOIL does the same for shovel blocks (dirt, sand, gravel ...), PLACED_VINES for vines and cobwebs, PLACED_ORES for ores,
 * PLACED_STONE for natural stone kinds, GENERATED_STONE for stone made by lava and water. STONE_MINED is saved on each player: the stone mined since the last pickaxe XP from stone.
 * PROSPECTOR_READY_AT is saved on each player: when the pickaxe perk Prospector can scan again.
 * STORED_LAPIS is the lapis lying in each enchanting table.
 * TRADER_OFFERS_ADDED is saved on each wandering trader that already got our trade, so it never gets it twice.
 * SUSPICIOUS_LOOT_TABLE is saved on suspicious sand and gravel that somebody started to brush.
 * THROWN_TRIDENT is saved on each trident a player throws.
 * MAGNET_PULL is on each item and experience orb that the Magnet card pulls to a player.
 * QUICK_NOCK_READY is on players whose next bow shot is faster.
 * GUARDIAN_BARRIER and CHESTPLATE_TIMERS are saved on each player, for the chestplate perks. They start over when you die.
 */
public class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ToolLeveling.MODID);

    public static final Supplier<AttachmentType<PlacedBlocks>> PLACED_LOGS = ATTACHMENTS.register("placed_logs",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, logs -> !logs.isEmpty()) // only save chunks that have some
                    .sync(PlacedBlocks.SYNC) // send to players' clients too
                    .build());

    public static final Supplier<AttachmentType<PlacedBlocks>> PLACED_SOIL = ATTACHMENTS.register("placed_soil",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, soil -> !soil.isEmpty())
                    .sync(PlacedBlocks.SYNC) // the Column Clearer digging time needs it on the client too
                    .build());

    /** Only the server gives XP, so this one isn't sent to players' clients. */
    public static final Supplier<AttachmentType<PlacedBlocks>> PLACED_VINES = ATTACHMENTS.register("placed_vines",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, vines -> !vines.isEmpty())
                    .build());

    /** Only for XP too. */
    public static final Supplier<AttachmentType<PlacedBlocks>> PLACED_ORES = ATTACHMENTS.register("placed_ores",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, ores -> !ores.isEmpty())
                    .build());

    /** Only for XP too. */
    public static final Supplier<AttachmentType<PlacedBlocks>> PLACED_STONE = ATTACHMENTS.register("placed_stone",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, stone -> !stone.isEmpty())
                    .build());

    /** Only for the pickaxe perks Mineral Recovery and Motherlode. */
    public static final Supplier<AttachmentType<PlacedBlocks>> GENERATED_STONE = ATTACHMENTS.register("generated_stone",
            () -> AttachmentType.builder(() -> new PlacedBlocks())
                    .serialize(PlacedBlocks.MAP_CODEC, stone -> !stone.isEmpty())
                    .build());

    /** The game time from which the player can use Prospector again (see tools/pick/Prospector). Kept when you die. */
    public static final Supplier<AttachmentType<Long>> PROSPECTOR_READY_AT = ATTACHMENTS.register("prospector_ready_at",
            () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("time"), time -> time > 0)
                    .copyOnDeath()
                    .build());

    /** How much natural stone the player mined since the last XP from it (see tools/pick/StoneMining). Kept when you die. */
    public static final Supplier<AttachmentType<Integer>> STONE_MINED = ATTACHMENTS.register("stone_mined",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("blocks"), blocks -> blocks > 0)
                    .copyOnDeath()
                    .build());

    /** Not sent to players' clients either: the enchanting window shows it. */
    public static final Supplier<AttachmentType<StoredLapis>> STORED_LAPIS = ATTACHMENTS.register("stored_lapis",
            () -> AttachmentType.builder(() -> StoredLapis.EMPTY)
                    .serialize(StoredLapis.MAP_CODEC, stored -> !stored.tables().isEmpty())
                    .build());

    /** The loot table a suspicious block had before the first stroke of a brush (see tools/brush/BrushEvents). Only the server needs it. */
    public static final Supplier<AttachmentType<ResourceKey<LootTable>>> SUSPICIOUS_LOOT_TABLE = ATTACHMENTS.register("suspicious_loot_table",
            () -> AttachmentType.<ResourceKey<LootTable>>builder(() -> BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY) // never used: we only ask for it when it's there
                    .serialize(LootTable.KEY_CODEC.fieldOf("id"))
                    .build());

    /** True once a wandering trader has our trade (see trading/TraderTome). It keeps its old name, from when traders sold gear. Only the server needs it. */
    public static final Supplier<AttachmentType<Boolean>> TRADER_OFFERS_ADDED = ATTACHMENTS.register("trader_gear_added",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("added"), added -> added)
                    .build());

    /** How much damage the player's Guardian barrier can still absorb, in health points. Sent to that player only, for the shield on the screen. */
    public static final Supplier<AttachmentType<Float>> GUARDIAN_BARRIER = ATTACHMENTS.register("guardian_barrier",
            () -> AttachmentType.builder(() -> 0f)
                    .serialize(Codec.FLOAT.fieldOf("health"), barrier -> barrier > 0)
                    .sync((player, to) -> player == to, ByteBufCodecs.FLOAT)
                    .build());

    /** What the perks give a thrown trident (see tools/trident/TridentEvents). Players' games need it too, to draw the faster return. */
    public static final Supplier<AttachmentType<ThrownTridentPerks>> THROWN_TRIDENT = ATTACHMENTS.register("thrown_trident",
            () -> AttachmentType.builder(() -> ThrownTridentPerks.NONE)
                    .serialize(ThrownTridentPerks.MAP_CODEC)
                    .sync(ThrownTridentPerks.STREAM_CODEC)
                    .build());

    /** Who an item or orb flies to, and for how long (see upgrade/magnet/MagnetPull). Players' games need it too, to draw it smoothly. */
    public static final Supplier<AttachmentType<MagnetPull>> MAGNET_PULL = ATTACHMENTS.register("magnet_pull",
            () -> AttachmentType.builder(() -> new MagnetPull(Util.NIL_UUID)) // never used: we only ask for it when it's there
                    .serialize(MagnetPull.MAP_CODEC)
                    .sync(MagnetPull.STREAM_CODEC)
                    .build());

    /** True while Quick Nock makes the player's next bow shot faster (see tools/bow/BowPerkEvents). Sent to that player only, never saved. */
    public static final Supplier<AttachmentType<Boolean>> QUICK_NOCK_READY = ATTACHMENTS.register("quick_nock_ready",
            () -> AttachmentType.builder(() -> false)
                    .sync((player, to) -> player == to, ByteBufCodecs.BOOL)
                    .build());

    /** The recharge time of Guardian and the cooldown of Last Stand. Only the server needs them. */
    public static final Supplier<AttachmentType<ChestplateTimers>> CHESTPLATE_TIMERS = ATTACHMENTS.register("chestplate_timers",
            () -> AttachmentType.builder(() -> ChestplateTimers.EMPTY)
                    .serialize(ChestplateTimers.MAP_CODEC, timers -> !timers.equals(ChestplateTimers.EMPTY))
                    .build());
}
