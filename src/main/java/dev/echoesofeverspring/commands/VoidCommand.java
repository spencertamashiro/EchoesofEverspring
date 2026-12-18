package dev.echoesofeverspring.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.echoesofeverspring.world.voidworld.VoidTravel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * {@code /voidworld enter [targets]} and {@code /voidworld leave [targets]}, for operators (level 2). Plain teleport
 * also works: {@code /execute in voidworld:the_void run tp @s 0.5 65 0.5}, but does not remember the way back.
 */
public final class VoidCommand {
    private VoidCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("voidworld")
                .requires(source -> source.hasPermission(2))
                .then(action("enter", VoidTravel::enter))
                .then(action("leave", VoidTravel::leave)));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> action(
            String name, Function<ServerPlayer, VoidTravel.Result> move) {
        return Commands.literal(name)
                .executes(context -> run(context, List.of(context.getSource().getPlayerOrException()), move))
                .then(Commands.argument("targets", EntityArgument.players())
                        .executes(context -> run(context, EntityArgument.getPlayers(context, "targets"), move)));
    }

    private static int run(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players,
                           Function<ServerPlayer, VoidTravel.Result> move) throws CommandSyntaxException {
        int moved = 0;
        for (ServerPlayer player : players) {
            VoidTravel.Result result = move.apply(player);
            switch (result) {
                case ENTERED, LEFT -> moved++;
                case MISSING_DIMENSION -> {
                    context.getSource().sendFailure(Component.translatable("commands.voidworld.missing_dimension"));
                    return 0;
                }
                default -> context.getSource().sendFailure(Component.translatable(
                        "commands.voidworld." + result.name().toLowerCase(java.util.Locale.ROOT), player.getDisplayName()));
            }
        }
        int count = moved;
        if (count > 0) context.getSource().sendSuccess(() -> Component.translatable("commands.voidworld.moved", count), true);
        return count;
    }
}
