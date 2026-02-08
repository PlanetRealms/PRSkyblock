
package gg.mylittleplanet.skyblock.player.tp;

import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.impl.CountdownTask;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

@Setter
public class PlayerTeleportCountdownTask extends CountdownTask implements Listener {
    private @Nullable TaskContext countdownContext;

    public PlayerTeleportCountdownTask(@NotNull JavaPlugin plugin,
                                       @NotNull Set<@NotNull Player> players,
                                       int seconds,
                                       int[] messagesAtSeconds,
                                       @NotNull Function<@NotNull Integer, @NotNull Component> messageSupplier,
                                       @Nullable Consumer<@NotNull CompletionReason> onComplete) {
        super(plugin, players, seconds, messagesAtSeconds, messageSupplier, onComplete);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent event) {
        final Player p = event.getPlayer();
        if (!this.players.contains(p)) return;

        // Allow small movements (e.g., less than 0.1 blocks)
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) {
            double distance = event.getFrom().distance(event.getTo());
            if (distance < 0.1) return;
        }

        this.unregister();
        if (countdownContext != null)
            countdownContext.cancel();
    }


    public void unregister() {
        HandlerList.unregisterAll(this);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        this.unregister();
        super.onComplete(context, reason);
    }
}
