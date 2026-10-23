package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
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
                        new StringArgument("key"),
                        new GreedyStringArgument("value").executes(this::set)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new KnownPlayerNameArgument("player", false),
                        new StringArgument("key").executes(this::remove)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("get"),
                        new KnownPlayerNameArgument("player", false),
                        new StringArgument("key").executes(this::get)
                );
    }

    private void set(CommandSender sender, CommandArguments args) {
        final String key = this.keyOrNotify(sender, args.getUnchecked(1));
        if (key == null) return;

        final String value = args.getUnchecked(2);
        if (value == null || value.length() > 1024) {
            sender.sendMessage(ColorUtils.color("<red>Variable values must be at most 1024 characters."));
            return;
        }

        this.modify(sender, args.getUnchecked(0), key, value);
    }

    private void remove(CommandSender sender, CommandArguments args) {
        final String key = this.keyOrNotify(sender, args.getUnchecked(1));
        if (key != null) this.modify(sender, args.getUnchecked(0), key, null);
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
        final String key = this.keyOrNotify(sender, args.getUnchecked(1));
        if (key == null) return;

        final String playerName = args.getUnchecked(0);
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
            final String value = cached != null ? cached.getPlayerVariable(key)
                    : remote == null ? null : remote.getPlayerVariable(key);

            sender.sendMessage(ColorUtils.color(
                    value == null ? "<yellow><player> has no variable <key>."
                            : "<green><player>'s <key>: <white><value>",
                    Placeholder.unparsed("player", playerName),
                    Placeholder.unparsed("key", key),
                    Placeholder.unparsed("value", value == null ? "" : value)
            ));
        }));
    }

    private String keyOrNotify(@NotNull CommandSender sender, String input) {
        if (input == null || !input.matches("[A-Za-z0-9_.-]{1,64}")) {
            sender.sendMessage(ColorUtils.color(
                    "<red>Variable keys must be 1-64 letters, numbers, underscores, dots or hyphens."
            ));
            return null;
        }
        return input.toLowerCase(Locale.ROOT);
    }
}
