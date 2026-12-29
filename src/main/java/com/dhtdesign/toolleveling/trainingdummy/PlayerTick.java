package com.dhtdesign.toolleveling.trainingdummy;

/** Every ServerPlayer is one, see mixin/ServerPlayerMixin. */
public interface PlayerTick {

    /** Only the tick of the Player class, not the one of ServerPlayer. */
    void toolleveling$playerTick();
}
