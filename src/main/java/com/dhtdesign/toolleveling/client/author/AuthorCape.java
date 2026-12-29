package com.dhtdesign.toolleveling.client.author;

import com.dhtdesign.toolleveling.author.Author;
import com.dhtdesign.toolleveling.client.trainingdummy.DummyPlayer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/**
 * The author's own cape, on the player and on a Training Dummy that looks like them. It takes the place of their Minecraft cape.
 * Everyone with this mod sees it. The Cape switch in Minecraft's skin settings turns it off like any other cape.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public final class AuthorCape {

    /** The picture has the wings of an elytra on it too, like Minecraft's own capes. */
    private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("toolleveling", "entity/author_cape"));

    private AuthorCape() {
    }

    @SubscribeEvent
    public static void register(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                if (isAuthor(avatar)) state.skin = withCape(state.skin);
            }
        });
    }

    private static boolean isAuthor(Avatar avatar) {
        return avatar instanceof DummyPlayer dummy ? dummy.isAuthor() : avatar.getUUID().equals(Author.ID);
    }

    /** Without a picture of its own, an elytra takes the wings from the cape. */
    private static PlayerSkin withCape(PlayerSkin skin) {
        return new PlayerSkin(skin.body(), CAPE, null, skin.model(), skin.secure());
    }
}
