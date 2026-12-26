package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

/**
 * What the player chose in the window of an Advanced Repair Kit, saved on the kit as toolleveling:repair_kit_settings.
 * A kit without it follows the defaults in the config.
 * It never changes by itself: every with... method returns a changed copy that must be put back on the item.
 *
 * @param auto    automatic repairs on or off
 * @param mode    how far automatic repairs go
 * @param reserve stored durability that automatic repairs keep for broken equipment
 * @param counter true = show the counter next to the hotbar
 * @param messages which chat messages automatic repairs send
 * @param rules   one for each category, the one that is repaired first at the top
 */
public record RepairKitSettings(boolean auto, Mode mode, int reserve, boolean counter, Messages messages, List<Rule> rules) {

    /** The reserves to choose from. The names in the window are toolleveling.repair_kit.reserve.0, .500 and so on. */
    public static final List<Integer> RESERVES = List.of(0, 500, 1000, 2500, 5000);

    public enum Mode implements StringRepresentable {
        /** Repairs to 100%. */
        FULL("full"),
        /** Repairs to a bit above the threshold (advancedRepairKitMaintenanceIncrease). */
        MAINTENANCE("maintenance"),
        /** Repairs only broken equipment, and only a part (advancedRepairKitEmergencyTarget). */
        EMERGENCY("emergency");

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        private final String id;

        Mode(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        public Component label() {
            return Component.translatable("toolleveling.repair_kit.mode." + id);
        }

        /** The mode with this number, or FULL for a number that doesn't exist. */
        public static Mode byNumber(int number) {
            return number >= 0 && number < values().length ? values()[number] : FULL;
        }

        /** The mode with this name, or null. */
        public static Mode byName(String name) {
            for (Mode mode : values()) {
                if (mode.id.equals(name)) return mode;
            }
            return null;
        }
    }

    /** The chat messages of automatic repairs, see RepairKitEvents.notifyPlayer. */
    public enum Messages implements StringRepresentable {
        /** Low, reserve reached and empty. */
        WARNINGS("warnings"),
        /** The warnings, and one message for every repaired item. */
        ALL("all"),
        OFF("off");

        public static final Codec<Messages> CODEC = StringRepresentable.fromEnum(Messages::values);
        private final String id;

        Messages(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        public Component label() {
            return Component.translatable("toolleveling.repair_kit.messages." + id);
        }

        /** The choice with this number, or WARNINGS for a number that doesn't exist. */
        public static Messages byNumber(int number) {
            return number >= 0 && number < values().length ? values()[number] : WARNINGS;
        }

        /** The choice with this name, or null. */
        public static Messages byName(String name) {
            for (Messages messages : values()) {
                if (messages.id.equals(name)) return messages;
            }
            return null;
        }
    }

    /** The kinds of equipment, in the order they are repaired if the player didn't change it. */
    public enum Category implements StringRepresentable {
        /** Worn armor. Also damaged items in Curios slots, which only other mods have. */
        ARMOR("armor"),
        HELD("held"),
        TOOL_BELT("tool_belt");

        private final String id;

        Category(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        public Component label() {
            return Component.translatable("toolleveling.repair_kit.category." + id);
        }

        /** The category with this name, or null. */
        private static Category byName(String name) {
            for (Category category : values()) {
                if (category.id.equals(name)) return category;
            }
            return null;
        }

        static Category byNumber(int number) {
            return number >= 0 && number < values().length ? values()[number] : ARMOR;
        }
    }

    /** One category. threshold: it is repaired when its durability left is at or below this percentage. */
    public record Rule(Category category, boolean on, int threshold) {

        static final StreamCodec<ByteBuf, Rule> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.map(Category::byNumber, Category::ordinal), Rule::category,
                ByteBufCodecs.BOOL, Rule::on,
                ByteBufCodecs.VAR_INT, Rule::threshold,
                Rule::new);

        public Rule {
            threshold = Mth.clamp(threshold, 1, 100);
        }
    }

    /** A rule the way it is saved. The category is a name, so that a kit with a category that is gone (curios) still loads. */
    private record SavedRule(String category, boolean on, int threshold) {

        static final Codec<SavedRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("category").forGetter(SavedRule::category),
                Codec.BOOL.optionalFieldOf("on", true).forGetter(SavedRule::on),
                Codec.INT.fieldOf("threshold").forGetter(SavedRule::threshold)
        ).apply(instance, SavedRule::new));

        static final Codec<List<Rule>> LIST_CODEC = CODEC.listOf().xmap(
                saved -> saved.stream()
                        .filter(rule -> Category.byName(rule.category) != null)
                        .map(rule -> new Rule(Category.byName(rule.category), rule.on, rule.threshold))
                        .toList(),
                rules -> rules.stream()
                        .map(rule -> new SavedRule(rule.category().getSerializedName(), rule.on(), rule.threshold()))
                        .toList());
    }

    public static final Codec<RepairKitSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("auto", true).forGetter(RepairKitSettings::auto),
            Mode.CODEC.optionalFieldOf("mode", Mode.FULL).forGetter(RepairKitSettings::mode),
            Codec.INT.optionalFieldOf("reserve", 0).forGetter(RepairKitSettings::reserve),
            Codec.BOOL.optionalFieldOf("counter", true).forGetter(RepairKitSettings::counter),
            Messages.CODEC.optionalFieldOf("messages", Messages.WARNINGS).forGetter(RepairKitSettings::messages),
            SavedRule.LIST_CODEC.optionalFieldOf("rules", List.of()).forGetter(RepairKitSettings::rules)
    ).apply(instance, RepairKitSettings::new));

    public static final StreamCodec<ByteBuf, RepairKitSettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RepairKitSettings::auto,
            ByteBufCodecs.VAR_INT.map(Mode::byNumber, Mode::ordinal), RepairKitSettings::mode,
            ByteBufCodecs.VAR_INT, RepairKitSettings::reserve,
            ByteBufCodecs.BOOL, RepairKitSettings::counter,
            ByteBufCodecs.VAR_INT.map(Messages::byNumber, Messages::ordinal), RepairKitSettings::messages,
            Rule.STREAM_CODEC.apply(ByteBufCodecs.list(16)), RepairKitSettings::rules,
            RepairKitSettings::new);

    /** Makes sure every category is in the list exactly once. */
    public RepairKitSettings {
        List<Rule> complete = new ArrayList<>();
        for (Rule rule : rules) {
            if (find(complete, rule.category()) < 0) complete.add(rule);
        }
        for (Category category : Category.values()) {
            if (find(complete, category) < 0) complete.add(new Rule(category, true, defaultThreshold()));
        }
        rules = List.copyOf(complete);
        reserve = Math.max(0, reserve);
    }

    private static int find(List<Rule> rules, Category category) {
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).category() == category) return i;
        }
        return -1;
    }

    // ---------------- Defaults ----------------

    private static int defaultThreshold() {
        return ToolConfig.isLoaded() ? (int) Math.round(ToolConfig.ADVANCED_REPAIR_KIT_THRESHOLD.get() * 100) : 10;
    }

    /** The settings of a kit the player hasn't changed yet. */
    public static RepairKitSettings defaults() {
        if (!ToolConfig.isLoaded()) return new RepairKitSettings(true, Mode.FULL, 0, true, Messages.WARNINGS, List.of());
        return new RepairKitSettings(true, Mode.byName(ToolConfig.ADVANCED_REPAIR_KIT_MODE.get()),
                ToolConfig.ADVANCED_REPAIR_KIT_RESERVE.get(), true,
                Messages.byName(ToolConfig.ADVANCED_REPAIR_KIT_MESSAGES.get()), List.of());
    }

    // ---------------- Changing ----------------

    public RepairKitSettings withAuto(boolean on) {
        return new RepairKitSettings(on, mode, reserve, counter, messages, rules);
    }

    public RepairKitSettings withMode(Mode newMode) {
        return new RepairKitSettings(auto, newMode, reserve, counter, messages, rules);
    }

    public RepairKitSettings withReserve(int durability) {
        return new RepairKitSettings(auto, mode, durability, counter, messages, rules);
    }

    public RepairKitSettings withCounter(boolean on) {
        return new RepairKitSettings(auto, mode, reserve, on, messages, rules);
    }

    public RepairKitSettings withMessages(Messages newMessages) {
        return new RepairKitSettings(auto, mode, reserve, counter, newMessages, rules);
    }

    private RepairKitSettings withRules(List<Rule> newRules) {
        return new RepairKitSettings(auto, mode, reserve, counter, messages, newRules);
    }

    /** Switches the category in this place of the list on or off. */
    public RepairKitSettings withSwitched(int place) {
        Rule old = rules.get(place);
        return withRule(place, new Rule(old.category(), !old.on(), old.threshold()));
    }

    public RepairKitSettings withThreshold(int place, int percent) {
        Rule old = rules.get(place);
        return withRule(place, new Rule(old.category(), old.on(), percent));
    }

    private RepairKitSettings withRule(int place, Rule rule) {
        List<Rule> changed = new ArrayList<>(rules);
        changed.set(place, rule);
        return withRules(changed);
    }

    /** Trades places with the category above it, so it is repaired earlier. */
    public RepairKitSettings withMovedUp(int place) {
        List<Rule> changed = new ArrayList<>(rules);
        changed.add(place - 1, changed.remove(place));
        return withRules(changed);
    }
}
