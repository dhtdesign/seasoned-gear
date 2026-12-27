package com.dhtdesign.toolleveling.registry;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Gearsmith: the job a villager gets at a Card Station. What it trades is in trading/GearsmithTrades.
 * Both registers must be added in the main class constructor:
 *   ModVillagers.JOB_SITES.register(modEventBus);
 *   ModVillagers.PROFESSIONS.register(modEventBus);
 *
 * Villagers only look for job blocks that are in data/minecraft/tags/point_of_interest_type/acquirable_job_site.json.
 * The clothes are assets/toolleveling/textures/entity/villager/profession/gearsmith.png, and the same under zombie_villager.
 */
public class ModVillagers {

    public static final DeferredRegister<PoiType> JOB_SITES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, "toolleveling");

    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, "toolleveling");

    /** The Card Station, whichever way it faces. One villager per block (first 1), who has to stand next to it (second 1). */
    public static final DeferredHolder<PoiType, PoiType> CARD_STATION_SITE = JOB_SITES.register("gearsmith",
            () -> new PoiType(Set.copyOf(ModBlocks.CARD_STATION.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> GEARSMITH = PROFESSIONS.register("gearsmith", () -> {
        Predicate<Holder<PoiType>> cardStation = site -> site.is(CARD_STATION_SITE.getId());
        return new VillagerProfession(Component.translatable("entity.toolleveling.villager.gearsmith"),
                cardStation, cardStation, ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_TOOLSMITH, extraTrades());
    });

    /**
     * Trade sets where a data pack can add trades: toolleveling:gearsmith/level_1 to level_5. The mod has no files for them,
     * because the normal trades come from GearsmithTrades, where the prices can follow the config.
     */
    private static Int2ObjectMap<ResourceKey<TradeSet>> extraTrades() {
        Int2ObjectMap<ResourceKey<TradeSet>> sets = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            sets.put(level, ResourceKey.create(Registries.TRADE_SET, Identifier.fromNamespaceAndPath("toolleveling", "gearsmith/level_" + level)));
        }
        return sets;
    }
}
