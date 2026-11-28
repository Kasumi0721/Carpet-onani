package onani.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import onani.HiddenArmor;
import onani.OnaniSettings;

import java.util.List;
import java.util.stream.Collectors;

public final class HideArmorCommand {
    private HideArmorCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("hidearmor")
            .executes(ctx -> status(ctx.getSource()));
        root.then(slot("helmet", EquipmentSlot.HEAD));
        root.then(slot("chestplate", EquipmentSlot.CHEST));
        root.then(slot("leggings", EquipmentSlot.LEGS));
        root.then(slot("boots", EquipmentSlot.FEET));
        root.then(Commands.literal("show").executes(ctx -> show(ctx.getSource())));
        dispatcher.register(root);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> slot(String name, EquipmentSlot slot) {
        return Commands.literal(name)
            .executes(ctx -> toggle(ctx.getSource(), slot))
            .then(Commands.literal("true").executes(ctx -> apply(ctx.getSource(), slot, true)))
            .then(Commands.literal("false").executes(ctx -> apply(ctx.getSource(), slot, false)));
    }

    private static boolean ruleEnabled(CommandSourceStack source) {
        if (OnaniSettings.hideArmor) {
            return true;
        }
        source.sendFailure(Component.literal("hideArmor is disabled. Enable it with /carpet hideArmor true"));
        return false;
    }

    private static int toggle(CommandSourceStack source, EquipmentSlot slot) {
        if (!ruleEnabled(source)) {
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can hide armor"));
            return 0;
        }
        boolean hidden = !HiddenArmor.isHidden(player.getUUID(), slot);
        return apply(source, slot, hidden);
    }

    private static int apply(CommandSourceStack source, EquipmentSlot slot, boolean hidden) {
        if (!ruleEnabled(source)) {
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can hide armor"));
            return 0;
        }
        HiddenArmor.set(player.getUUID(), slot, hidden);
        HiddenArmor.refresh(player);
        source.sendSuccess(() -> Component.literal(
            "Hiding " + HiddenArmor.slotName(slot) + ": " + (hidden ? "ON" : "OFF")
        ), false);
        return 1;
    }

    private static int show(CommandSourceStack source) {
        if (!ruleEnabled(source)) {
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can hide armor"));
            return 0;
        }
        HiddenArmor.clear(player.getUUID());
        HiddenArmor.refresh(player);
        source.sendSuccess(() -> Component.literal("All armor is visible again"), false);
        return 1;
    }

    private static int status(CommandSourceStack source) {
        if (!ruleEnabled(source)) {
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can hide armor"));
            return 0;
        }
        List<EquipmentSlot> hidden = HiddenArmor.hiddenSlots(player.getUUID());
        if (hidden.isEmpty()) {
            source.sendSuccess(() -> Component.literal("No hidden armor"), false);
            return 1;
        }
        String names = hidden.stream().map(HiddenArmor::slotName).collect(Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal("Hidden armor: " + names), false);
        return 1;
    }
}
