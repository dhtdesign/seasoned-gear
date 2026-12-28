package com.dhtdesign.toolleveling.trainingdummy;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * One part of a Training Dummy in the shape of the Ender Dragon. Like the real dragon it is too long for one box, so you hit its parts.
 * Every dummy has these parts, because the game only asks for them when an entity comes into the world. Without a dragon they are out of reach.
 */
public class DummyPart extends PartEntity<TrainingDummy> {

    /** The parts of Minecraft's own dragon: the same sizes and places, and the same ones that take full damage. */
    enum Kind {
        HEAD(1, 1, 6.5, 0, 0, true),
        NECK(3, 3, 5.5, 0, 0, true),
        BODY(5, 3, 0.5, 0, 0, false),
        TAIL_1(2, 2, -3.5, 1.5, 0, false),
        TAIL_2(2, 2, -5.5, 1.5, 0, false),
        TAIL_3(2, 2, -7.5, 1.5, 0, false),
        RIGHT_WING(4, 2, 0, 2, 4.5, false),
        LEFT_WING(4, 2, 0, 2, -4.5, false);

        private final EntityDimensions size;
        private final double front;
        private final double up;
        private final double right;
        private final boolean fullDamage;

        Kind(float width, float height, double front, double up, double right, boolean fullDamage) {
            size = EntityDimensions.scalable(width, height);
            this.front = front;
            this.up = up;
            this.right = right;
            this.fullDamage = fullDamage;
        }
    }

    /** A dragon's own middle is near its tail end. It stands this far behind the dummy's place, so that place is between its neck and its body. */
    public static final double DRAGON_BACK = 2.95;
    /** Far below the world. */
    private static final double OUT_OF_REACH = -10_000_000;

    private final Kind kind;
    private float scale = 1;

    private DummyPart(TrainingDummy dummy, Kind kind) {
        super(dummy);
        this.kind = kind;
        refreshDimensions();
    }

    static DummyPart[] all(TrainingDummy dummy) {
        Kind[] kinds = Kind.values();
        DummyPart[] parts = new DummyPart[kinds.length];
        for (int i = 0; i < kinds.length; i++) parts[i] = new DummyPart(dummy, kinds[i]);
        return parts;
    }

    /** The server and the client work out the same ID for each part. Below zero, because no entity in the world has an ID there. */
    static int id(int dummyId, int part) {
        return -(dummyId * Kind.values().length + part + 2); // -1 is taken: it means "no entity" in some places
    }

    boolean takesFullDamage() {
        return kind.fullDamage;
    }

    /** To where it belongs on a dragon in the dummy's place, or out of reach. */
    void place(boolean dragon) {
        TrainingDummy dummy = getParent();
        if (dragon) {
            if (scale != dummy.getScale()) {
                scale = dummy.getScale();
                refreshDimensions();
            }
            Vec3 front = Vec3.directionFromRotation(0, dummy.getYRot());
            Vec3 right = new Vec3(-front.z, 0, front.x);
            Vec3 place = front.scale(kind.front - DRAGON_BACK).add(right.scale(kind.right)).add(0, kind.up, 0).scale(scale);
            setPos(dummy.position().add(place).add(0, dummy.lift(), 0));
        } else {
            setPos(dummy.getX(), OUT_OF_REACH, dummy.getZ());
        }
        setOldPosAndRot();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return kind == null ? super.getDimensions(pose) : kind.size.scale(scale);
    }

    @Override
    public boolean isPickable() {
        return getParent().isDragon();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return !getParent().isDecoration() && super.canBeHitByProjectile();
    }

    @Override
    public boolean isAttackable() {
        return !getParent().isDecoration();
    }

    @Override
    public boolean is(Entity other) {
        return this == other || getParent() == other;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return getParent().hurtPart(level, this, source, damage);
    }

    /** As if the player clicked on the dummy itself. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        return player.interactOn(getParent(), hand, location);
    }

    @Override
    public ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        throw new UnsupportedOperationException();
    }
}
