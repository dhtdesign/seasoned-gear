package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * What four of the pickaxe perks do (see PickaxePerk for their levels and chances):
 * - Stone Saver: natural stone sometimes costs no durability.
 * - Mineral Recovery: natural stone in the Overworld sometimes drops a mineral too.
 * - Motherlode: natural deepslate deep underground very rarely drops a treasure too.
 * - Deep Miner: mining underwater and in the air is less slow.
 * Every block is rolled separately, also the extra blocks of 3x3 Mining. The minerals and treasures are loot tables, so a data pack
 * can change them. They give no XP and cost no durability, and Fortune doesn't count for them.
 * ToolEvents calls all of this, at the right moment: before Auto Smelt, Void Filter and Magnet look at the drops.
 */
public class MiningPerks {

    private static final ResourceKey<LootTable> MINERALS = lootTable("gameplay/mineral_recovery");
    private static final ResourceKey<LootTable> TREASURE = lootTable("gameplay/motherlode");

    private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(0xFFC83C, 1.2f);

    private static ResourceKey<LootTable> lootTable(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("toolleveling", path));
    }

    // ---------------- Stone Saver ----------------

    /** The last block that cost no durability, for 3x3 Mining. */
    private static BlockPos freeBlock;

    /**
     * Just before a block breaks: true if Stone Saver could make it free. Then payForStone decides that when the block drops,
     * and also warns about low durability, so there is no warning for a block that turns out to be free.
     */
    public static boolean paysLater(Level level, BlockPos pos, BlockState state, ItemStack pickaxe) {
        freeBlock = null;
        return canBeFree(level, pos, state, pickaxe) && pickaxe.isCorrectToolForDrops(state);
    }

    private static boolean canBeFree(Level level, BlockPos pos, BlockState state, ItemStack pickaxe) {
        return state.is(StoneMining.STONE) && pickaxe.isDamageableItem() && PickaxePerk.STONE_SAVER.valueFor(pickaxe) > 0
                && !StoneMining.isPlaced(level, pos);
    }

    /** The block is gone and the pickaxe has paid for it (unless Unbreaking saved it): sometimes give that durability back. */
    public static void payForStone(ServerPlayer player, ItemStack pickaxe, BlockDropsEvent event) {
        ItemStack before = event.getTool(); // a copy from just before the pickaxe paid
        if (!canBeFree(event.getLevel(), event.getPos(), event.getState(), before)) return;
        if (player.getRandom().nextDouble() < PickaxePerk.STONE_SAVER.valueFor(before)) {
            freeBlock = event.getPos().immutable();
            if (pickaxe.getDamageValue() > before.getDamageValue()) pickaxe.setDamageValue(before.getDamageValue());
        } else {
            ToolProgression.warnDurability(player, pickaxe, ToolProgression.usesLeft(before), ToolProgression.usesLeft(pickaxe));
        }
    }

    /** Did Stone Saver make the block that was just mined here free? 3x3 Mining charges its extra blocks itself, but not these. */
    public static boolean wasFree(BlockPos pos) {
        return pos.equals(freeBlock);
    }

    // ---------------- Mineral Recovery and Motherlode ----------------

    /** Adds the extra items to the drops of a block that was mined with a pickaxe. */
    public static void addFinds(ServerPlayer player, BlockDropsEvent event) {
        ServerLevel level = event.getLevel();
        BlockState state = event.getState();
        boolean stone = state.is(StoneMining.STONE);
        boolean treasureBlock = state.is(StoneMining.MOTHERLODE_BLOCKS) && event.getPos().getY() <= ToolConfig.MOTHERLODE_MAX_Y.get();
        if ((!stone && !treasureBlock) || level.dimension() != Level.OVERWORLD) return;

        // The two chances don't depend on each other: one block can give both.
        ItemStack pickaxe = event.getTool();
        boolean mineral = stone && player.getRandom().nextDouble() < PickaxePerk.MINERAL_RECOVERY.valueFor(pickaxe);
        boolean treasure = treasureBlock && player.getRandom().nextDouble() < PickaxePerk.MOTHERLODE.valueFor(pickaxe);
        if (!mineral && !treasure) return;
        // Not from stone that a player placed, or that keeps coming back where lava meets water.
        if (StoneMining.isPlaced(level, event.getPos()) || StoneMining.isGenerated(level, event.getPos())) return;
        if (AutoSmelt.hasSilkTouch(level, pickaxe)) return;

        if (mineral) addLoot(player, event, MINERALS);
        if (treasure) {
            addLoot(player, event, TREASURE);
            celebrate(level, Vec3.atCenterOf(event.getPos()));
        }
    }

    private static void addLoot(ServerPlayer player, BlockDropsEvent event, ResourceKey<LootTable> table) {
        ServerLevel level = event.getLevel();
        Vec3 center = Vec3.atCenterOf(event.getPos());
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, center)
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.GIFT);
        for (ItemStack item : level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(params)) {
            if (item.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, center.x, center.y, center.z, item);
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }

    /** Motherlode: a short sound and golden sparks where the block was. */
    private static void celebrate(ServerLevel level, Vec3 center) {
        level.playSound(null, center.x, center.y, center.z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 1.6f);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.0f, 1.2f);
        level.sendParticles(GOLD_DUST, center.x, center.y, center.z, 25, 0.35, 0.35, 0.35, 0);
        level.sendParticles(ParticleTypes.WAX_ON, center.x, center.y, center.z, 12, 0.35, 0.35, 0.35, 10);
    }

    // ---------------- Deep Miner ----------------

    /**
     * How much faster the player mines because of Deep Miner (1 = no difference). Minecraft mines at 20% speed underwater, and at
     * 20% while you don't stand on the ground. A 50% smaller penalty makes each of those 60%.
     * Aqua Affinity already takes the underwater penalty away, so then nothing is left to reduce there.
     */
    public static float deepMinerSpeed(Player player, ItemStack pickaxe) {
        double reduction = PickaxePerk.DEEP_MINER.valueFor(pickaxe);
        if (reduction <= 0) return 1;
        double faster = 1;
        // The same two checks as in Player.getDestroySpeed.
        if (player.getFluidInteraction().isEyeInFluidMatching(player, (_, type, _) -> type.getIsWaterLike())) {
            faster *= lessSlow(player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED), reduction);
        }
        if (!player.onGround()) faster *= lessSlow(0.2, reduction);
        return (float) faster;
    }

    /** speed = what is left of the normal speed (0.2 = 20%). Returns how many times faster it gets when the missing part shrinks. */
    private static double lessSlow(double speed, double reduction) {
        return speed <= 0 || speed >= 1 ? 1 : (speed + (1 - speed) * reduction) / speed;
    }
}
