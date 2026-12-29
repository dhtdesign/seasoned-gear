package com.dhtdesign.toolleveling.client.author;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.trainingdummy.DummyLines;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.network.chat.Component;

/**
 * What a Training Dummy that looks like the author of this mod says. A server can turn it off with trainingDummyAuthorLines.
 * The texts are in en_us.json. To add one: the text there, and the number of texts here.
 */
public final class AuthorLines {

    private AuthorLines() {
    }

    public static DummyLines lines() {
        return new DummyLines("", texts("hit", 8), texts("weak", 2), texts("strong", 2),
                texts("lucky", 1, percent(ToolConfig.RANDOM_CRITICAL_CHANCE.get())), texts("defeated", 1), texts("self", 1));
    }

    private static List<String> texts(String group, int count, Object... values) {
        return IntStream.rangeClosed(1, count).mapToObj(number -> Component.translatable("toolleveling.author." + group + "." + number, values).getString()).toList();
    }

    /** 0.03 becomes 3%. */
    private static String percent(double chance) {
        double percent = Math.round(chance * 1000) / 10.0;
        return (percent == Math.rint(percent) ? String.valueOf((long) percent) : String.valueOf(percent)) + "%";
    }
}
