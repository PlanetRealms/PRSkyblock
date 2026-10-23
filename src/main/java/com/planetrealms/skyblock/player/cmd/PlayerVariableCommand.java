package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.cmd.arg.PlayerVariableArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PlayerVariableCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public PlayerVariableCommand() {
        super("playervar");

        this.withPermission("pr.admin.command.playervar")
                .thenNestedWithUsage(
                        new LiteralArgument("set"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument(),
                        new GreedyStringArgument("value").executes(this::set)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument().executes(this::remove)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("get"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument().executes(this::get)
                );
    }

    private void set(CommandSender sender, CommandArguments args) {
        final String key = args.getUnchecked(1);

        final String value = args.getUnchecked(2);
        if (value == null || value.length() > 1024) {
            sender.sendMessage(ColorUtils.color("<red>Variable values must be at most 1024 characters."));
            return;
        }

        this.modify(sender, args.getUnchecked(0), key, value);
    }

    private void remove(CommandSender sender, CommandArguments args) {
        final String key = args.getUnchecked(1);
        this.modify(sender, args.getUnchecked(0), key, null);
    }

    private void modify(CommandSender sender, String playerName, String key, String value) {
        final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
        if (playerId == null) {
            sender.sendMessage(ColorUtils.color("<red>Unknown player."));
            return;
        }

        this.playerManager.modifyPlayerVariable(playerId, key, value)
                .thenAccept(success -> sender.sendMessage(ColorUtils.color(
                        success ? "<green>Player variable updated for <player>: <key>."
                                : "<red>Failed to update player variable for <player>: <key>.",
                        Placeholder.unparsed("player", playerName),
                        Placeholder.unparsed("key", key)
                )));
    }

    private void get(CommandSender sender, CommandArguments args) {
        final String key = args.getUnchecked(1);
        assert key != null;

        final String playerName = args.getUnchecked(0);
        assert playerName != null;
        
        final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
        if (playerId == null) {
            sender.sendMessage(ColorUtils.color("<red>Unknown player."));
            return;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
            final PRPlayer cached = this.playerManager.getFromCache(playerId);
            final RemotePlayerData remote = cached == null
                    ? this.playerManager.getRemotePlayerData(playerId, true)
                    : null;
            final String value = cached != null
                    ? cached.getPlayerVariable(key)
                    : remote == null ? PlayerVariablesConfig.getDefaultValue(key) : remote.getPlayerVariable(key);

            sender.sendMessage(ColorUtils.color(
                    "<green><player>'s <key>: <white><value>",
                    Placeholder.unparsed("player", playerName),
                    Placeholder.unparsed("key", key),
                    Placeholder.unparsed("value", value == null ? "" : value)
            ));
        }));
    }

}
