package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.author.Author;
import com.mojang.authlib.GameProfile;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A player for DummyLook to draw. Minecraft looks up the skin by name on Mojang's servers, in the background, and remembers it.
 * Until it is there, or when there is no such player, it has one of the default skins.
 */
public final class DummyPlayer extends ClientMannequin {

    private String name = "";

    DummyPlayer(Level level) {
        super(level, Minecraft.getInstance().playerSkinRenderCache());
        setId(-1); // the same as in a monster spawner
    }

    void setName(String name) {
        avatarState().tick(position(), Vec3.ZERO); // the cape comes along instead of flying behind
        if (this.name.equals(name)) return;
        this.name = name;
        setComponent(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name));
    }

    /** The mannequin itself only looks for its skin when it ticks, and this one never does. */
    @Override
    public PlayerSkin getSkin() {
        try {
            return Minecraft.getInstance().playerSkinRenderCache().getOrDefault(getProfile()).playerSkin();
        } catch (CompletionException | CancellationException noAnswer) {
            return DefaultPlayerSkin.get(getProfile().partialProfile());
        }
    }

    /** Whether this is the account of the mod's author. False until Mojang's servers have answered. */
    public boolean isAuthor() {
        GameProfile account = account();
        return account != null && account.id().equals(Author.ID);
    }

    /** The account that belongs to the name. Null while the game is still looking it up. Without an answer, or for a made-up name, it only has the name. */
    GameProfile account() {
        PlayerSkinRenderCache cache = Minecraft.getInstance().playerSkinRenderCache();
        try {
            return cache.lookup(getProfile()).isDone() ? cache.getOrDefault(getProfile()).gameProfile() : null;
        } catch (CompletionException | CancellationException noAnswer) {
            return getProfile().partialProfile();
        }
    }

    /** No "NPC" below its name. */
    @Override
    public Component belowNameDisplay() {
        return null;
    }
}
