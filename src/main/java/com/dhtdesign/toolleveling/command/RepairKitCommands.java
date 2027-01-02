package com.dhtdesign.toolleveling.command;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.repair.RepairKitMaterials;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Operator commands for the shared charging material list. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class RepairKitCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        for (String command : ModCommands.NAMES) {
            event.getDispatcher().register(Commands.literal(command)
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("repairkit")
                            .then(Commands.literal("add")
                                    .then(itemArgument(false)
                                            .then(valueArgument().executes(context -> change(context, false)))))
                            .then(Commands.literal("set")
                                    .then(itemArgument(true)
                                            .then(valueArgument().executes(context -> change(context, true)))))
                            .then(Commands.literal("remove")
                                    .then(itemArgument(true).executes(RepairKitCommands::remove)))
                            .then(Commands.literal("list").executes(RepairKitCommands::list))
                            .then(Commands.literal("reset").executes(RepairKitCommands::reset))));
        }
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Identifier> itemArgument(boolean existingOnly) {
        return Commands.argument("item", IdentifierArgument.id())
                .suggests((context, builder) -> existingOnly
                        ? SharedSuggestionProvider.suggestResource(RepairKitMaterials.acceptedMaterials().keySet().stream()
                                .map(Identifier::parse), builder)
                        : SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet().stream()
                                .filter(RepairKitMaterials::isMaterial), builder));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> valueArgument() {
        return Commands.argument("value", IntegerArgumentType.integer(1, ToolConfig.MAX_REPAIR_KIT_CAPACITY));
    }

    private static boolean configLoaded(CommandSourceStack source) {
        if (ToolConfig.isLoaded()) return true;
        source.sendFailure(Component.literal("The config isn't loaded yet."));
        return false;
    }

    private static Identifier material(CommandContext<CommandSourceStack> context) {
        Identifier id = IdentifierArgument.getId(context, "item");
        if (RepairKitMaterials.isMaterial(id)) return id;
        context.getSource().sendFailure(Component.literal("Not a valid repair kit material: " + id));
        return null;
    }

    private static int change(CommandContext<CommandSourceStack> context, boolean existingOnly) {
        CommandSourceStack source = context.getSource();
        if (!configLoaded(source)) return 0;
        Identifier item = material(context);
        if (item == null) return 0;
        String id = item.toString();
        if (RepairKitMaterials.blacklisted(item)) {
            source.sendFailure(Component.literal(id + " is blocked by #toolleveling:repair_kit_blacklist."));
            return 0;
        }
        int previous = RepairKitMaterials.durabilityFor(id);
        if (existingOnly && previous <= 0) {
            source.sendFailure(Component.literal(id + " is not a charging material. Use repairkit add."));
            return 0;
        }
        if (!existingOnly && previous > 0) {
            source.sendFailure(Component.literal(id + " already adds " + previous + " durability. Use repairkit set."));
            return 0;
        }
        int value = IntegerArgumentType.getInteger(context, "value");
        RepairKitMaterials.setValue(id, value);
        source.sendSuccess(() -> Component.literal(id + " now adds " + value + " durability per item to repair kits."), true);
        return 1;
    }

    private static int remove(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!configLoaded(source)) return 0;
        Identifier item = material(context);
        if (item == null) return 0;
        String id = item.toString();
        if (RepairKitMaterials.durabilityFor(id) <= 0) {
            source.sendFailure(Component.literal(id + " is not a charging material."));
            return 0;
        }
        RepairKitMaterials.setValue(id, 0);
        source.sendSuccess(() -> Component.literal("Removed repair kit material " + id + "."), true);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!configLoaded(source)) return 0;
        Map<String, Integer> materials = RepairKitMaterials.acceptedMaterials();
        source.sendSuccess(() -> Component.literal("Repair kit materials (" + materials.size() + "):")
                .withStyle(ChatFormatting.GOLD), false);
        materials.forEach((id, value) -> source.sendSuccess(() -> Component.literal("  " + id + " = ")
                .append(Component.literal(value + " durability").withStyle(ChatFormatting.AQUA)), false));
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!configLoaded(source)) return 0;
        RepairKitMaterials.reset();
        source.sendSuccess(() -> Component.literal("Reset repair kit charging materials to their defaults."), true);
        return 1;
    }
}
