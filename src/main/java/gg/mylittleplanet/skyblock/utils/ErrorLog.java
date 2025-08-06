package gg.mylittleplanet.skyblock.utils;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class ErrorLog {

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
}
