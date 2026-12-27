package com.dhtdesign.toolleveling.command;

import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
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
 *
 * /seasonedgear does the same as /toolleveling.
 */
@EventBusSubscriber(modid = "toolleveling")
public class ModCommands {

    /** Every command works under both names. /toolleveling is the older one. */
    static final List<String> NAMES = List.of("seasonedgear", "toolleveling");

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        for (String command : NAMES) {
            event.getDispatcher().register(Commands.literal(command)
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
    }

    private static int addXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (!ToolProgression.isLevelingTool(held)) {
            context.getSource().sendFailure(Component.literal("Hold an item that levels up: a tool, weapon or armor piece with durability. This one doesn't level, or it is on the blacklist (otherGearBlacklist)."));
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
            context.getSource().sendFailure(Component.literal("Hold an item that levels up: a tool, weapon or armor piece with durability. This one doesn't level, or it is on the blacklist (otherGearBlacklist)."));
            return 0;
        }
        int wanted = IntegerArgumentType.getInteger(context, "level");
        int level = ToolProgression.setLevel(held, wanted);
        String note = level != wanted ? " (this item goes from 0 to " + ToolProgression.tierMaxLevel(held.getItem()) + ")" : "";
        context.getSource().sendSuccess(() -> Component.literal("Tool set to level " + level + note + "."), false);
        return 1;
    }
}
