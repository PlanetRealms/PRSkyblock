package gg.mylittleplanet.skyblock.utils;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.logging.Level;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class ErrorLog {

    public static void unexpectedError(@Nullable UUID senderId, @NotNull String message, @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            INSTANCE.getLogger().log(Level.SEVERE, message, throwable);
        }));
    }

    public static void unexpectedError(@Nullable UUID senderId, @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            INSTANCE.getLogger().log(Level.SEVERE, message);
        }));
    }

    public static void unexpectedError(@Nullable MLPPlayer sender, @NotNull String message, @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                INSTANCE.getSounds().get("unexpected-error").play(player);
            }
            INSTANCE.getLogger().log(Level.SEVERE, message, throwable);
        }));
    }

    public static void unexpectedError(@Nullable MLPPlayer sender, @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                INSTANCE.getSounds().get("unexpected-error").play(player);
            }
            INSTANCE.getLogger().log(Level.SEVERE, message);
        }));
    }

    public static void unexpectedError(@Nullable CommandSender sender, @NotNull String message, @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            INSTANCE.getLogger().log(Level.SEVERE, message, throwable);
        }));
    }

    public static void unexpectedError(@Nullable CommandSender sender, @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null)
                sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("unexpected-error").play(player);
            INSTANCE.getLogger().log(Level.SEVERE, message);
        }));
    }

    public static void unexpectedError(@NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                INSTANCE.getLogger().log(Level.SEVERE, message)
        ));
    }

    public static void unexpectedError(@NotNull String message, @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                INSTANCE.getLogger().log(Level.SEVERE, message, throwable)
        ));
    }
}
