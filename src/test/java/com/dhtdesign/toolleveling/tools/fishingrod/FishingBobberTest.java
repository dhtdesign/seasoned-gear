package com.dhtdesign.toolleveling.tools.fishingrod;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.projectile.FishingHook;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** The bobber's state can only be found by name. This fails when a new Minecraft version renames it. */
@ExtendWith(EphemeralTestServerProvider.class)
class FishingBobberTest {

    @Test
    void minecraftStillHasTheseStates() throws ReflectiveOperationException {
        List<String> states = Arrays.stream(FishingHook.class.getDeclaredField("currentState").getType().getEnumConstants())
                .map(state -> ((Enum<?>) state).name()).toList();
        assertTrue(states.containsAll(List.of(FishingBobber.FLYING, FishingBobber.BOBBING)), states.toString());
    }
}
