package onani.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import onani.LegitSpectator;
import onani.OnaniSettings;

public final class SpecCommand {
    private SpecCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spec").executes(ctx -> toggle(ctx.getSource())));
    }

    private static int toggle(CommandSourceStack source) {
        if (!OnaniSettings.legitspectatorcommand) {
            source.sendFailure(Component.literal("legitspectatorcommand is disabled. Enable it with /carpet legitspectatorcommand true"));
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can use /spec"));
            return 0;
        }
        if (LegitSpectator.isReturning(player.getUUID())) {
            if (!LegitSpectator.restore(player)) {
                source.sendFailure(Component.literal("Stored position is no longer available"));
                return 0;
            }
            source.sendSuccess(() -> Component.literal("Returned to your saved position"), false);
            return 1;
        }
        if (player.gameMode() == GameType.SPECTATOR) {
            source.sendFailure(Component.literal("You are already a spectator with no saved position"));
            return 0;
        }
        LegitSpectator.store(player);
        player.setGameMode(GameType.SPECTATOR);
        source.sendSuccess(() -> Component.literal("Spectator mode on. Use /spec again to return"), false);
        return 1;
    }
}
