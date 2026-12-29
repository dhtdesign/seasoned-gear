package com.dhtdesign.toolleveling.command;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Operator-only commands to read and change the config in-game (works on servers too):
 *
 *   /toolleveling config list                  every value and its current setting
 *   /toolleveling config get <name>            one value, with its description
 *   /toolleveling config set <name> <value>    change it (lists: 24,28,32,36)
 *   /toolleveling config reset <name>          back to the default
 *
 * Changes are saved to the world's config file and sent to every connected player.
 * /seasonedgear does the same as /toolleveling.
 */
@EventBusSubscriber(modid = "toolleveling")
public class ConfigCommands {

    /** Every value in ToolConfig, by its name in the config file (e.g. "speedBonus"). Found automatically. */
    private static Map<String, ModConfigSpec.ConfigValue<?>> values() {
        Map<String, ModConfigSpec.ConfigValue<?>> map = new LinkedHashMap<>();
        for (Field field : ToolConfig.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            try {
                if (field.get(null) instanceof ModConfigSpec.ConfigValue<?> value) {
                    List<String> path = value.getPath();
                    map.put(path.get(path.size() - 1), value);
                }
            } catch (IllegalAccessException ignored) {
            }
        }
        return map;
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        for (String command : ModCommands.NAMES) {
            event.getDispatcher().register(Commands.literal(command)
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("config")
                            .then(Commands.literal("list").executes(ConfigCommands::list))
                            .then(Commands.literal("get")
                                    .then(nameArgument().executes(ConfigCommands::get)))
                            .then(Commands.literal("set")
                                    .then(nameArgument()
                                            .then(Commands.argument("value", StringArgumentType.greedyString())
                                                    .executes(ConfigCommands::set))))
                            .then(Commands.literal("reset")
                                    .then(nameArgument().executes(ConfigCommands::reset)))));
        }
    }

    /** The <name> argument, with tab-completion of all value names. */
    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> nameArgument() {
        return Commands.argument("name", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(values().keySet(), builder));
    }

    private static ModConfigSpec.ConfigValue<?> find(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        ModConfigSpec.ConfigValue<?> value = values().get(name);
        if (value == null) {
            context.getSource().sendFailure(Component.literal("No config value called '" + name + "'. Try /seasonedgear config list"));
        } else if (!ToolConfig.isLoaded()) {
            context.getSource().sendFailure(Component.literal("The config isn't loaded yet."));
            return null;
        }
        return value;
    }

    private static int list(CommandContext<CommandSourceStack> context) {
        if (!ToolConfig.isLoaded()) {
            context.getSource().sendFailure(Component.literal("The config isn't loaded yet."));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.literal("Seasoned Gear config:").withStyle(ChatFormatting.GOLD), false);
        values().forEach((name, value) -> context.getSource().sendSuccess(() -> Component.literal("  " + name + " = ")
                .append(Component.literal(String.valueOf(value.get())).withStyle(ChatFormatting.AQUA)), false));
        return 1;
    }

    private static int get(CommandContext<CommandSourceStack> context) {
        ModConfigSpec.ConfigValue<?> value = find(context);
        if (value == null) return 0;
        String name = StringArgumentType.getString(context, "name");
        String comment = value.getSpec().getComment();
        context.getSource().sendSuccess(() -> Component.literal(name + " = ")
                .append(Component.literal(String.valueOf(value.get())).withStyle(ChatFormatting.AQUA))
                .append(Component.literal(" (default " + value.getDefault() + ")").withStyle(ChatFormatting.GRAY)), false);
        if (comment != null) {
            context.getSource().sendSuccess(() -> Component.literal(comment).withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> context) {
        ModConfigSpec.ConfigValue<?> value = find(context);
        if (value == null) return 0;
        String name = StringArgumentType.getString(context, "name");
        String text = StringArgumentType.getString(context, "value").trim();

        Object parsed = parse(value.getDefault(), text);
        if (parsed == null || !value.getSpec().test(parsed)) {
            context.getSource().sendFailure(Component.literal("'" + text + "' isn't a valid value for " + name
                    + ". Use /seasonedgear config get " + name + " to see what it expects."));
            return 0;
        }
        apply(value, parsed);
        context.getSource().sendSuccess(() -> Component.literal("Set " + name + " to " + parsed + "."), true);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> context) {
        ModConfigSpec.ConfigValue<?> value = find(context);
        if (value == null) return 0;
        String name = StringArgumentType.getString(context, "name");
        apply(value, value.getDefault());
        context.getSource().sendSuccess(() -> Component.literal("Reset " + name + " to " + value.getDefault() + "."), true);
        return 1;
    }

    /** Sets the value and saves the file. Saving also sends the new config to every connected player. */
    @SuppressWarnings("unchecked")
    private static void apply(ModConfigSpec.ConfigValue<?> value, Object newValue) {
        ((ModConfigSpec.ConfigValue<Object>) value).set(newValue);
        ToolConfig.SPEC.save();
    }

    /** Turns the typed text into the same kind of value as the default (number, text, or a list of numbers or text). */
    private static Object parse(Object defaultValue, String text) {
        try {
            if (defaultValue instanceof Integer) return Integer.parseInt(text);
            if (defaultValue instanceof Double) return Double.parseDouble(text);
            if (defaultValue instanceof Boolean) {
                // Only true or false: a typo must not count as false.
                return text.equalsIgnoreCase("true") ? Boolean.TRUE : text.equalsIgnoreCase("false") ? Boolean.FALSE : null;
            }
            if (defaultValue instanceof String) return text;
            if (defaultValue instanceof List<?> defaults) {
                // A list of decimals (e.g. armorHealthSteps 2.0,2.0,1.0) or of whole numbers (e.g. veinMinerSizes 4,8,16,32).
                // Or a list of text (e.g. repairKitMaterials minecraft:iron_ingot=15,minecraft:diamond=200).
                boolean decimals = !defaults.isEmpty() && defaults.get(0) instanceof Double;
                boolean texts = defaults.isEmpty() || defaults.get(0) instanceof String; // empty by default: lunchBoxBlacklist
                List<Object> list = new ArrayList<>();
                for (String part : text.replace("[", "").replace("]", "").split(",")) {
                    if (part.isBlank()) continue;
                    String trimmed = part.trim();
                    if (texts) list.add(trimmed);
                    else list.add(decimals ? Double.parseDouble(trimmed) : Integer.parseInt(trimmed));
                }
                return list;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
}
