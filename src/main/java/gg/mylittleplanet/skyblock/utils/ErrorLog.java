package gg.mylittleplanet.skyblock.utils;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class ErrorLog {

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            DEBUG_LOGGER.error(debugSource, message, throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            DEBUG_LOGGER.error(debugSource, message);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable MLPPlayer sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                INSTANCE.getSounds().get("unexpected-error").play(player);
            }
            DEBUG_LOGGER.error(debugSource, message, throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable MLPPlayer sender,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                INSTANCE.getSounds().get("unexpected-error").play(player);
            }
            DEBUG_LOGGER.error(debugSource, message);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            DEBUG_LOGGER.error(debugSource, message, throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            DEBUG_LOGGER.error(debugSource, message);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource, @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, message)
        ));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, message, throwable)
        ));
    }
}
