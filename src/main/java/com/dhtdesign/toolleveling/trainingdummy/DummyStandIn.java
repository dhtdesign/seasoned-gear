package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.slf4j.Logger;

/**
 * A player that nobody sees, for custom armor on a dummy with a player as its target. Some mods, such as Draconic Next, build their
 * energy shields into Minecraft's Player class, so they never see a hit on the dummy. This player wears the very same copies and gets
 * every hit first. What its armor lets through is then a normal hit on the dummy.
 *
 * It isn't part of the world. A hit and a tick only go through the part that belongs to players and stop before the part that all living
 * things share: no damage events (perks would work twice), no picking up items, no death.
 */
class DummyStandIn extends FakePlayer {

    private static final Logger LOGGER = LogUtils.getLogger();
    /** Always the same one, because the server keeps statistics for every player it has seen. */
    private static final GameProfile PROFILE =
            new GameProfile(UUID.nameUUIDFromBytes("toolleveling:training_dummy".getBytes(StandardCharsets.UTF_8)), "[Training Dummy]");

    /** Ends a tick, see updateIsUnderwater. */
    private static final class EndOfTick extends RuntimeException {
        private static final EndOfTick INSTANCE = new EndOfTick();

        private EndOfTick() {
            super(null, null, false, false);
        }
    }

    /**
     * @param passed what is left for the dummy, or a negative number if nothing of the hit is
     * @param taken  what the armor's shield took
     */
    record Result(float passed, float taken) {
    }

    private final TrainingDummy dummy;
    private boolean ticking;
    /** Whether the hit has come through the player's own part. */
    private boolean through;
    private int calls;
    private float passed;
    private int cooldown;
    /** Another mod's code couldn't handle this player. From then on the dummy does without it. */
    private boolean broken;

    DummyStandIn(ServerLevel level, TrainingDummy dummy) {
        super(level, PROFILE);
        this.dummy = dummy;
        getAbilities().invulnerable = false; // in a creative world, new players are
        for (EquipmentSlot slot : DummyArmor.SLOTS) getInventory().setItem(slot.getIndex(Inventory.INVENTORY_SIZE), dummy.getItemBySlot(slot));
    }

    // ---------------- A hit ----------------

    Result take(ServerLevel level, DamageSource source, float damage) {
        if (broken) return new Result(damage, 0);
        List<ItemStack> before = new ArrayList<>();
        for (EquipmentSlot slot : DummyArmor.SLOTS) before.add(getItemBySlot(slot).copy());
        follow();
        through = false;
        cooldown = damageCooldownTime;
        try {
            hurtServer(level, source, damage);
        } catch (RuntimeException | LinkageError error) {
            fail(error);
            return new Result(damage, 0);
        }
        dummy.damageCooldownTime = through ? cooldown : damageCooldownTime;

        // A shield keeps its strength on the armor. A hit that changed nothing there was ignored, like fire with a fireproof set.
        boolean worked = false;
        for (int i = 0; i < before.size(); i++) worked |= !ItemStack.matches(before.get(i), getItemBySlot(DummyArmor.SLOTS.get(i)));
        return new Result(through ? passed : -1, worked ? Math.max(0, damage - (through ? passed : 0)) : 0);
    }

    /** A shield that breaks hits the player again from inside this, with what was too much for it. So the last call counts. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        int call = ++calls;
        through = false;
        super.hurtServer(level, source, damage);
        if (through && call == calls) passed = damage;
        return through;
    }

    /** Minecraft calls this in the middle of a hit on a player, after everything that other mods put at its start. */
    @Override
    protected void removeEntitiesOnShoulder() {
        through = true;
        cooldown = damageCooldownTime;
    }

    /** The dummy has already checked this. Once a hit is through, this keeps it away from the part for all living things. */
    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return through;
    }

    /** Also on a server without fights between players. */
    @Override
    public boolean canHarmPlayer(Player player) {
        return true;
    }

    // ---------------- Between hits ----------------

    /** Lets a shield recharge. */
    void tickArmor() {
        if (broken) return;
        follow();
        tickCount++;
        ticking = true;
        try {
            ((PlayerTick) (Object) this).toolleveling$playerTick();
        } catch (EndOfTick end) {
            // as planned
        } catch (RuntimeException | LinkageError error) {
            fail(error);
        } finally {
            ticking = false;
        }
        dummy.damageCooldownTime = damageCooldownTime;
    }

    /** Minecraft calls this in a player's tick right before the tick of all living things, which would pick up items and so on. */
    @Override
    protected boolean updateIsUnderwater() {
        if (ticking) throw EndOfTick.INSTANCE;
        return super.updateIsUnderwater();
    }

    // ---------------- Like the dummy ----------------

    private void follow() {
        snapTo(dummy.getX(), dummy.getY(), dummy.getZ(), dummy.getYRot(), 0);
        damageCooldownTime = dummy.damageCooldownTime;
    }

    @Override
    public GameType gameMode() {
        return GameType.SURVIVAL;
    }

    private void fail(Throwable error) {
        broken = true;
        LOGGER.warn("A mod's armor doesn't work on a Training Dummy with a player as its target", error);
    }
}
