package com.planetrealms.skyblock.utils;

import com.planetrealms.commons.logger.DebugSource;
import com.planetrealms.text.RandomStringGenerator;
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
    private static final RandomStringGenerator STRING_GEN = RandomStringGenerator.builder()
            .withinRange('A', 'Z')
            .get();

    /**
     * Generates a human-reportable error code prefixed with the source system.
     * e.g. "ISLAND_SERVICE-AB3F9C12"
     */
    private static String generateErrorCode(DebugSource source) {
        final String shortId = STRING_GEN.generate(8);
        return source.errorCodePrefix() + "-" + shortId;
    }

    /**
     * Builds the message shown to the player, appending the error code so they
     * can report it back to you.
     */
    private static Component playerMessage(String errorCode) {
        return ColorUtils.color(
                PRMessages.UNEXPECTED_ERROR.get(),
                Placeholder.parsed("error_code", errorCode)
        );
    }

    /**
     * Prefixes the internal log message with the error code for easy grepping.
     */
    private static String logMessage(String errorCode, String message) {
        return "[" + errorCode + "] " + message;
    }

    private static void playErrorSound(Player player) {
        INSTANCE.getSounds().get("unexpected-error").play(player);
    }
    
    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null) {
                sender.sendMessage(playerMessage(code));
                playErrorSound(sender);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable UUID senderId,
                                       @NotNull String message) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player sender = senderId != null ? Bukkit.getPlayer(senderId) : null;
            if (sender != null) {
                sender.sendMessage(playerMessage(code));
                playErrorSound(sender);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message));
        }));
    }
    
    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable PRPlayer sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(playerMessage(code));
                playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable PRPlayer sender,
                                       @NotNull String message) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null && sender.getOnlinePlayer().isOnline()) {
                final Player player = sender.getOnlinePlayer();
                player.sendMessage(playerMessage(code));
                playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message));
        }));
    }
    
    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null) {
                sender.sendMessage(playerMessage(code));
                if (sender instanceof Player player) playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message), throwable);
        }));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @Nullable CommandSender sender,
                                       @NotNull String message) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (sender != null) {
                sender.sendMessage(playerMessage(code));
                if (sender instanceof Player player) playErrorSound(player);
            }
            DEBUG_LOGGER.error(debugSource, logMessage(code, message));
        }));
    }
    
    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @NotNull String message) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, logMessage(code, message))
        ));
    }

    public static void unexpectedError(@NotNull DebugSource debugSource,
                                       @NotNull String message,
                                       @NotNull Throwable throwable) {
        final String code = generateErrorCode(debugSource);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                DEBUG_LOGGER.error(debugSource, logMessage(code, message), throwable)
        ));
    }
}