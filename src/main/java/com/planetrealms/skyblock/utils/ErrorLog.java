package com.planetrealms.skyblock.utils;

import com.planetrealms.commons.logger.DebugSource;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class ErrorLog {

    /**
     * Builds the message shown to the player, appending the error code so they
     * can report it back to you.
     */
    private static Component playerMessage() {
        return ColorUtils.color(
                PRMessages.UNEXPECTED_ERROR.get(),
                Placeholder.parsed("timestamp", String.valueOf(System.currentTimeMillis()))
        );
    }

    /**
     * Prefixes the internal log message with the error code for easy grepping.
     */
    private static String logMessage(String message) {
        return message;
    }

    private static void playErrorSound(Player player) {
        INSTANCE.getSounds().get("unexpected-error").play(player);
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null) {
                sender.sendMessage(playerMessage());
                playErrorSound(sender);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null) {
                sender.sendMessage(playerMessage());
                playErrorSound(sender);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message));
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable PRPlayer sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(playerMessage());
                playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable PRPlayer sender,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(playerMessage());
                playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message));
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null) {
                sender.sendMessage(playerMessage());
                if (sender instanceof Player player) playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null) {
                sender.sendMessage(playerMessage());
                if (sender instanceof Player player) playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(message));
        }));
    }

    // FIXME these are completely useless. Only leave methods with player. THIS CAN BE DONE IN THE DEBUG LOGGER CLASS IMPL and this class can be removed completely I think!
    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @NotNull String message) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, logMessage(message))
        ));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, logMessage(message), throwable)
        ));
    }
}