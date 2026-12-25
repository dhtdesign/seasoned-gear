package com.dhtdesign.toolleveling.tools.bow;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The arrow that bounces from one mob to the next (Ricochet). It flies straight at its target and goes through everything else.
 * Only the server has this class: players' games see a normal arrow, so it needs no registration. It disappears after its hit,
 * can't be picked up and isn't saved with the world.
 *
 * It carries a copy of the bow without enchantments: that keeps Power, Punch and Flame out of the bounce, and the Void Filter
 * card on the bow still works.
 */
public class RicochetArrow extends Arrow {

    /** Blocks per tick: 6 blocks take 4 ticks. */
    private static final double SPEED = 1.6;
    private static final int MAX_TICKS = 20;

    private final LivingEntity target;
    /** The bow as it was when it shot the first arrow, enchantments included. */
    private final ItemStack shotWith;
    /** 1 = first bounce, 2 = second. */
    private final int bounce;
    /** Damage of the first hit that the bounces take their share of. */
    private final double baseHit;
    private final float damage;
    /** Ids of all mobs this shot was aimed at, the target of this arrow included. */
    private final Set<Integer> alreadyHit;

    public RicochetArrow(ServerLevel level, ServerPlayer owner, Vec3 start, LivingEntity target, ItemStack shotWith,
                         int bounce, double baseHit, float damage, Set<Integer> alreadyHit) {
        super(level, start.x, start.y, start.z, new ItemStack(Items.ARROW), withoutEnchantments(shotWith));
        this.target = target;
        this.shotWith = shotWith;
        this.bounce = bounce;
        this.baseHit = baseHit;
        this.damage = damage;
        this.alreadyHit = alreadyHit;
        setOwner(owner);
        pickup = AbstractArrow.Pickup.DISALLOWED; // after setOwner, which allows it for players
        setNoGravity(true);
        flyToTarget();
        setYRot((float) Math.toDegrees(Math.atan2(getDeltaMovement().x, getDeltaMovement().z)));
        setXRot((float) Math.toDegrees(Math.atan2(getDeltaMovement().y, getDeltaMovement().horizontalDistance())));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    private static ItemStack withoutEnchantments(ItemStack bow) {
        ItemStack copy = bow.copy();
        copy.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        return copy;
    }

    public LivingEntity target() { return target; }
    public ItemStack shotWith() { return shotWith; }
    public int bounce() { return bounce; }
    public double baseHit() { return baseHit; }
    public float damage() { return damage; }
    public Set<Integer> alreadyHit() { return alreadyHit; }

    private void flyToTarget() {
        Vec3 way = target.getBoundingBox().getCenter().subtract(position());
        if (way.lengthSqr() > 1.0E-6) setDeltaMovement(way.normalize().scale(SPEED));
        needsSync = true;
    }

    /** Mobs move, so aim again every tick. */
    @Override
    public void tick() {
        if (!target.isAlive() || target.level() != level() || tickCount > MAX_TICKS) {
            discard();
            return;
        }
        flyToTarget();
        super.tick();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity == target && entity.canBeHitByProjectile();
    }

    /** The hit itself is Minecraft's own. BowPerkEvents sets its damage. */
    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        discard(); // also when the mob took no damage: it would bounce back otherwise
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
