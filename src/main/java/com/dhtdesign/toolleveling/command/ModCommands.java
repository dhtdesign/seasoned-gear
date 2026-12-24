package com.dhtdesign.toolleveling.command;

import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * In-game commands (need cheats / operator), acting on the leveling tool in your main hand:
 *
 *   /toolleveling xp add <amount>    adds XP like mining would (level-up messages, perks, stops at the tier's top level)
 *   /toolleveling level set <level>  jumps straight to a level (kept inside the tool's tier) with the matching perks
 */
@EventBusSubscriber(modid = "toolleveling")
public class ModCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("toolleveling")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("xp")
                        .then(Commands.literal("add")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ModCommands::addXp))))
                .then(Commands.literal("level")
                        .then(Commands.literal("set")
                                .then(Commands.argument("level", IntegerArgumentType.integer(0))
                                        .executes(ModCommands::setLevel)))));
    }

    private static int addXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (!ToolProgression.isLevelingTool(held)) {
            context.getSource().sendFailure(Component.literal("Hold a leveling item: a stone, copper, iron, diamond or netherite tool, sword or spear, an armor piece (not gold), a shield, a bow, a crossbow, a trident, a fishing rod, shears or a brush."));
            return 0;
        }
        int amount = IntegerArgumentType.getInteger(context, "amount");
        ToolProgression.addXp(player, held, amount);
        int level = ToolProgression.getLevel(held);
        context.getSource().sendSuccess(() -> Component.literal(
                "Added " + amount + " XP. Tool is now level " + level + "."), false);
        return 1;
    }

    private static int setLevel(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (!ToolProgression.isLevelingTool(held)) {
            context.getSource().sendFailure(Component.literal("Hold a leveling item: a stone, copper, iron, diamond or netherite tool, sword or spear, an armor piece (not gold), a shield, a bow, a crossbow, a trident, a fishing rod, shears or a brush."));
            return 0;
        }
        int wanted = IntegerArgumentType.getInteger(context, "level");
        int level = ToolProgression.setLevel(held, wanted);
        String note = level != wanted ? " (this tier goes from 0 to " + ToolProgression.tierMaxLevel(held.getItem()) + ")" : "";
        context.getSource().sendSuccess(() -> Component.literal("Tool set to level " + level + note + "."), false);
        return 1;
    }
}
