package com.dhtdesign.toolleveling.client.trainingdummy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** What TrainingDummyRenderer needs to draw one dummy in one frame. */
public class TrainingDummyRenderState extends LivingEntityRenderState {

    /**
     * A text above or beside the dummy, in font pixels from the middle of its top.
     *
     * @param front how much closer to you than the middle of the dummy
     * @param color with its own see-through part, for numbers that fade out
     */
    record Label(Component text, float x, float y, float front, float scale, int color, boolean background) {
    }

    /** How it leans, in radians, for the model: sideways and forwards. */
    public float leanX;
    public float leanZ;
    /** The same for falling over. The base plate falls with it. */
    public float fallX;
    public float fallZ;
    /** The mob to draw instead of the dummy, or null. */
    public EntityRenderState mob;
    /** The custom armor that the mob wears, and the item in its hand. */
    List<Item> copies = List.of();
    public float mobScale = 1;
    /** How far above the ground the mob floats, in blocks. */
    public float lift;
    /** From its own place to where it sits. */
    public Vec3 seat = Vec3.ZERO;
    public boolean dragon;
    /** The direction in which it leans and falls, on the map, and how far: from a hit, and from a defeat. */
    public float mapX;
    public float mapZ;
    public float mapWobble;
    public float mapFall;
    public boolean down;
    /** 0 to 1, or -1 for no health bar. */
    public float health = -1;
    public float healthBarY;
    public int healthBarWidth;
    /** Height of the lowest text above the ground, in blocks. */
    public float labelHeight;
    /** How much closer to you than the middle all of the texts above it are, in font pixels. */
    public float labelFront;
    final List<Label> labels = new ArrayList<>();
    /** What it says, in lines. Only a dummy that looks like a player with lines of its own talks. */
    List<FormattedCharSequence> speech = List.of();
    /** The lower end of the speech bubble, in font pixels. */
    public float speechY;
    public float speechFront;
}
