package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyLinesPayload;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lets server owners make the Training Dummy of a player talk. Each json file in data/(any namespace)/training_dummy_lines/ is one player:
 *   { "player": "Steve", "hit": ["Ouch!", "Not the face!"], "defeated": ["I'll be back."] }
 * All groups are in DummyLines. The files load with the world and with /reload, and every player gets them from the server.
 * The mod itself has none. The lines of its author are in client/author/AuthorLines, and files can't change those.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class DummyLinesLoader extends SimpleJsonResourceReloadListener<DummyLines> {

    private static final String FOLDER = "training_dummy_lines";

    private static List<DummyLines> lines = List.of();

    private DummyLinesLoader() {
        super(DummyLines.CODEC, FileToIdConverter.json(FOLDER));
    }

    @SubscribeEvent
    public static void register(AddServerReloadListenersEvent event) {
        event.addListener(ToolLeveling.id(FOLDER), new DummyLinesLoader());
    }

    /** In the order of their names: with two files for the same player, it is always the first one that counts. */
    @Override
    protected void apply(Map<Identifier, DummyLines> files, ResourceManager manager, ProfilerFiller profiler) {
        lines = files.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue).toList();
    }

    /** When a player joins, and for everyone after /reload. */
    @SubscribeEvent
    public static void onSync(OnDatapackSyncEvent event) {
        DummyLinesPayload payload = new DummyLinesPayload(lines);
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }
}
