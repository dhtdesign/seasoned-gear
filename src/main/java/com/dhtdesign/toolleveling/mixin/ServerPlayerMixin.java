package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trainingdummy.PlayerTick;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** Lets the Training Dummy's hidden player run Player's tick without everything a real player on the server does around it. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements PlayerTick {

    private ServerPlayerMixin(Level level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public void toolleveling$playerTick() {
        super.tick();
    }
}
