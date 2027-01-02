package com.dhtdesign.toolleveling.rocketpouch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Which rocket the Rocket Pouch uses. */
class RocketFlightSelectionTest {

    private static int choose(int manual, int... counts) {
        return RocketFlightSelection.choose(manual, counts);
    }

    @Test
    void automaticTakesTheShortestFlight() {
        assertEquals(1, choose(0, 5, 5, 5));
        assertEquals(2, choose(0, 0, 1, 5));
        assertEquals(3, choose(0, 0, 0, 1));
    }

    @Test
    void chosenFlightWinsWhileThereAreRockets() {
        assertEquals(3, choose(3, 64, 64, 1));
        assertEquals(1, choose(3, 64, 64, 0));
    }

    @Test
    void emptyPouchAndWrongNumbers() {
        assertEquals(0, choose(0, 0, 0, 0));
        assertEquals(0, choose(2, 0, 0, 0));
        assertEquals(1, choose(4, 1, 0, 0));
        assertEquals(1, choose(-1, 1, 0, 0));
    }
}
