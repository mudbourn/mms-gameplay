package info.mudbourn.mmsgameplay.combatclass;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class ClassCommand {

    private static final String PLAYERS = "players";

    private ClassCommand() {}

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> dispatcher.register(
            Commands.literal("combatclass")
                .executes(ClassCommand::show)
                .then(Commands.literal("reset")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands
                        .argument(
                            PLAYERS,
                            EntityArgument.players()
                        )
                        .executes(ClassCommand::reset)))
        ));
    }

    private static int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CombatClasses.show(context.getSource().getPlayerOrException());

        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(
            context,
            PLAYERS
        );

        players.forEach(CombatClasses::reset);

        context.getSource().sendSuccess(
            () -> Component.translatable(
                "commands.mms_gameplay.combatclass.reset",
                players.size()
            ),
            true
        );

        return players.size();
    }
}
