package onani;

import carpet.CarpetExtension;
import carpet.CarpetServer;
import carpet.api.settings.CarpetRule;
import carpet.api.settings.SettingsManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import onani.command.HideArmorCommand;
import onani.command.SpecCommand;

import java.util.HashMap;
import java.util.Map;

public class OnaniExtension implements CarpetExtension {
    private static final String HIDE_ARMOR_KEY = "carpet.rule.hideArmor.";
    private static final String LEGIT_SPECTATOR_KEY = "carpet.rule.legitspectatorcommand.";
    private boolean rulesRegistered;

    @Override
    public void onGameStarted() {
        if (rulesRegistered) {
            return;
        }
        rulesRegistered = true;
        CarpetServer.settingsManager.parseSettingsClass(OnaniSettings.class);
        SettingsManager.registerGlobalRuleObserver(OnaniExtension::onRuleChanged);
    }

    private static void onRuleChanged(CommandSourceStack source, CarpetRule<?> rule, String userInput) {
        if (OnaniSettings.HIDE_ARMOR_RULE.equals(rule.name())) {
            HiddenArmor.refreshAll();
        } else if (OnaniSettings.LEGIT_SPECTATOR_RULE.equals(rule.name()) && !OnaniSettings.legitspectatorcommand) {
            LegitSpectator.restoreAll();
        }
    }

    @Override
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        HideArmorCommand.register(dispatcher);
        SpecCommand.register(dispatcher);
    }

    @Override
    public void onServerLoadedWorlds(MinecraftServer server) {
        HiddenArmor.load(server);
        LegitSpectator.load(server);
    }

    @Override
    public void onServerClosed(MinecraftServer server) {
        HiddenArmor.save();
        LegitSpectator.save();
    }

    @Override
    public void onPlayerLoggedIn(ServerPlayer player) {
        if (!OnaniSettings.legitspectatorcommand && LegitSpectator.isReturning(player.getUUID())) {
            LegitSpectator.restore(player);
        }
    }

    @Override
    public Map<String, String> canHasTranslations(String lang) {
        Map<String, String> translations = new HashMap<>();
        translations.put(HIDE_ARMOR_KEY + "name", "hideArmor");
        translations.put(LEGIT_SPECTATOR_KEY + "name", "legitspectatorcommand");
        if ("zh_cn".equals(lang)) {
            translations.put(HIDE_ARMOR_KEY + "desc", "允许玩家用 /hidearmor 隐藏自己指定部位的盔甲，其他玩家看不到这些盔甲");
            translations.put(HIDE_ARMOR_KEY + "extra.0", "每个玩家的隐藏设置只影响自己，被隐藏的盔甲对其他玩家不可见");
            translations.put(HIDE_ARMOR_KEY + "extra.1", "使用 /hidearmor helmet|chestplate|leggings|boots 切换对应部位");
            translations.put(LEGIT_SPECTATOR_KEY + "desc", "允许玩家用 /spec 记录当前位置并切换到旁观者模式，再次使用 /spec 返回记录的坐标和维度");
            translations.put(LEGIT_SPECTATOR_KEY + "extra.0", "首次使用会记录坐标、维度和朝向并切换为旁观者");
            translations.put(LEGIT_SPECTATOR_KEY + "extra.1", "再次使用会恢复原来的游戏模式和记录的位置");
        } else {
            translations.put(HIDE_ARMOR_KEY + "desc", "Allows players to hide chosen armor pieces from other players with /hidearmor");
            translations.put(HIDE_ARMOR_KEY + "extra.0", "Each player controls only their own hidden armor, other players see nothing on those slots");
            translations.put(HIDE_ARMOR_KEY + "extra.1", "Use /hidearmor helmet|chestplate|leggings|boots to toggle a slot");
            translations.put(LEGIT_SPECTATOR_KEY + "desc", "Lets players save their position with /spec and enter spectator mode, then return with another /spec");
            translations.put(LEGIT_SPECTATOR_KEY + "extra.0", "First use stores position, dimension and rotation, then switches to spectator");
            translations.put(LEGIT_SPECTATOR_KEY + "extra.1", "Using it again restores the previous game mode and the stored position");
        }
        return translations;
    }

    @Override
    public String version() {
        return "1.0.0";
    }
}
