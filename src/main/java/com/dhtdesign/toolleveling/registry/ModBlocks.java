package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.cardstation.CardStationBlock;
import com.dhtdesign.toolleveling.upgrade.magma.CrustedLavaBlock;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Our own blocks. The register must be added in the main class constructor: ModBlocks.BLOCKS.register(modEventBus);
 * Every block also needs an item to place it with, see CARD_STATION in ModItems.
 */
public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ToolLeveling.MODID);

    /** Temporary lava crust, intentionally has no obtainable item. */
    public static final DeferredBlock<CrustedLavaBlock> CRUSTED_LAVA =
            BLOCKS.registerBlock("crusted_lava", CrustedLavaBlock::new, properties -> properties
                    .mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).sound(SoundType.STONE)
                    .pushReaction(PushReaction.IMMOVEABLE).noLootTable());

    /** toolleveling:card_station, takes upgrade cards off gear. As hard as a smithing table. */
    public static final DeferredBlock<CardStationBlock> CARD_STATION =
            BLOCKS.registerBlock("card_station", CardStationBlock::new, properties -> properties
                    .mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());
}
