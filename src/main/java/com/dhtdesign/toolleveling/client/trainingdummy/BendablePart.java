package com.dhtdesign.toolleveling.client.trainingdummy;

/** Every part of a model can bend, such as an arm at its elbow. Added by ModelPartMixin. */
public interface BendablePart {

    /** Until Minecraft resets the part, which it does before it draws anything else with it. An angle in radians, around x. */
    void toolleveling$bend(float angle, float joint);
}
