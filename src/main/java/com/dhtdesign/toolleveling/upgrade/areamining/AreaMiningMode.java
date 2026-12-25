package com.dhtdesign.toolleveling.upgrade.areamining;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import net.minecraft.world.item.ItemStack;

/**
 * The mining patterns: 1x1 (normal mining), 3x3 (the 3x3 or the 5x5 card) and 5x5 (only the 5x5 card).
 * Chosen in Tool Settings and saved on the tool in two components:
 *   area_mining      true = a pattern is on, false = 1x1. Missing = no card.
 *   area_mining_5x5  true = 5x5, false = 3x3. Missing = the tool has no 5x5 card, so the pattern is 3x3.
 */
public enum AreaMiningMode {
    ONE, THREE, FIVE;

    /** The pattern this tool mines with now. One that is turned off on the server falls back to the next smaller one. */
    public static AreaMiningMode of(ItemStack stack) {
        if (!stack.getOrDefault(ModComponents.AREA_MINING.get(), false)) return ONE;
        if (stack.getOrDefault(ModComponents.AREA_MINING_5X5.get(), false) && FIVE.isAllowed()) return FIVE;
        return THREE.isAllowed() ? THREE : ONE;
    }

    /** False = turned off in the server config. */
    public boolean isAllowed() {
        return switch (this) {
            case ONE -> true;
            case THREE -> ToolConfig.AREA_MINING_ENABLED.get();
            case FIVE -> ToolConfig.AREA_MINING_5X5_ENABLED.get();
        };
    }

    /** Saves this pattern on the tool. 1x1 on a tool with the 5x5 card also remembers which bigger pattern was used last. */
    void choose(ItemStack stack) {
        stack.set(ModComponents.AREA_MINING.get(), this != ONE);
        if (this == FIVE) stack.set(ModComponents.AREA_MINING_5X5.get(), true);
        else if (this == THREE && AreaMiner.has5x5Upgrade(stack)) stack.set(ModComponents.AREA_MINING_5X5.get(), false);
    }

    /** How many blocks the pattern reaches to each side of its middle. */
    public int radius() {
        return switch (this) {
            case ONE -> 0;
            case THREE -> 1;
            case FIVE -> ToolConfig.AREA_MINING_5X5_SIZE.get() / 2;
        };
    }

    /** How many blocks the pattern moves up on a wall. Never so far that the block you hit falls outside it. */
    public int verticalOffset() {
        return this == FIVE ? Math.min(ToolConfig.AREA_MINING_5X5_VERTICAL_OFFSET.get(), radius()) : 0;
    }

    /** Durability each extra block costs. */
    public int durabilityPerBlock() {
        return switch (this) {
            case ONE -> 0;
            case THREE -> ToolConfig.AREA_MINING_DURABILITY_PER_BLOCK.get();
            case FIVE -> ToolConfig.AREA_MINING_5X5_EXTRA_DURABILITY.get();
        };
    }

    /** The most blocks that break at once, with the one you hit. */
    public int maxBlocks() {
        int size = 2 * radius() + 1;
        return size * size;
    }

    /** 1x1, 3x3 or 5x5 (or another number when areaMining5x5Size is changed). */
    public String label() {
        int size = 2 * radius() + 1;
        return size + "x" + size;
    }
}
