package com.dhtdesign.toolleveling.rocketpouch;

/** Shared selection rule for the server boost, tooltip and radial menu. Zero means no available rockets. */
final class RocketFlightSelection {

    private RocketFlightSelection() {}

    static int choose(int manual, int[] counts) {
        if (manual >= 1 && manual <= 3 && counts[manual - 1] > 0) return manual;
        for (int flight = 1; flight <= 3; flight++) {
            if (counts[flight - 1] > 0) return flight;
        }
        return 0;
    }
}
