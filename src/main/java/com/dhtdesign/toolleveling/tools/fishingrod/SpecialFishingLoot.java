package com.dhtdesign.toolleveling.tools.fishingrod;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.loot.LootCards;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

/**
 * The extra loot sources that Treasure Sense opens. Each json file in data/(any namespace)/fishing_special_loot/ is one source:
 *   { "name": "Ocean ruins", "loot_table": "minecraft:chests/underwater_ruin_big", "chance": 0.01 }
 * chance is per catch, before the Treasure Sense bonus. A data pack can add files, or replace ours by using the same name
 * (chance 0 switches a source off). They load with the world and with /reload.
 * Shipwreck Treasure is not here: it's a perk of its own, with its chance in the config.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class SpecialFishingLoot extends SimpleJsonResourceReloadListener<SpecialFishingLoot.Source> {

    public record Source(String name, ResourceKey<LootTable> lootTable, double chance) {
        static final Codec<Source> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.optionalFieldOf("name", "Special treasure").forGetter(Source::name),
                ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(Source::lootTable),
                Codec.doubleRange(0, 1).fieldOf("chance").forGetter(Source::chance)
        ).apply(instance, Source::new));
    }

    private static Collection<Source> sources = List.of();

    private SpecialFishingLoot() {
        super(Source.CODEC, FileToIdConverter.json("fishing_special_loot"));
    }

    @SubscribeEvent
    public static void register(AddServerReloadListenersEvent event) {
        event.addListener(ToolLeveling.id("fishing_special_loot"), new SpecialFishingLoot());
    }

    @Override
    protected void apply(Map<Identifier, Source> files, ResourceManager manager, ProfilerFiller profiler) {
        sources = List.copyOf(files.values());
    }

    static Collection<Source> sources() {
        return sources;
    }

    /** Fills a chest from the loot table like Minecraft does, and picks one random item from it. EMPTY if there was nothing in it. */
    static ItemStack pickItem(ServerPlayer player, Vec3 position, ResourceKey<LootTable> lootTable) {
        ServerLevel level = player.level();
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, position)
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);
        // No upgrade cards on the gear: only real chests have those.
        List<ItemStack> loot = LootCards.without(() -> level.getServer().reloadableRegistries().getLootTable(lootTable).getRandomItems(params));
        return loot.isEmpty() ? ItemStack.EMPTY : loot.get(player.getRandom().nextInt(loot.size()));
    }
}
