package gg.mylittleplanet.skyblock.player.afk;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerAFKManager extends DataMapManager<UUID, Long> implements Listener {
    public static final int MIN_AFK_TIME_MILLIS = PlayerConfig.AFK_TIME_MILLIS.getValue();

    public PlayerAFKManager() {
        INSTANCE.registerListener(this);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final UUID uuid = event.getPlayer().getUniqueId();
        this.handleAFKMessage(uuid);

        // Clear AFK data when a player quits
        this.remove(uuid);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final UUID uuid = event.getPlayer().getUniqueId();
        this.add(uuid, System.currentTimeMillis());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        // If the player is moving, remove them from AFK status
        final UUID uuid = event.getPlayer().getUniqueId();

        this.handleAFKMessage(uuid);
        this.add(uuid, System.currentTimeMillis());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChat(AsyncChatEvent event) {
        final UUID uuid = event.getPlayer().getUniqueId();

        this.handleAFKMessage(uuid);
        this.add(uuid, System.currentTimeMillis());
    }

    public boolean isAFK(@NotNull UUID uuid) {
        return this.has(uuid) && (this.get(uuid) + MIN_AFK_TIME_MILLIS <= System.currentTimeMillis());
    }

    private void handleAFKMessage(UUID uuid) {
        if (this.has(uuid)) {
            final long lastMoveTime = this.get(uuid);
            if (System.currentTimeMillis() - lastMoveTime >= MIN_AFK_TIME_MILLIS) {
                final MLPPlayer player = INSTANCE.getPlayerManager().get(uuid);
                final int durationMillis = (int) (System.currentTimeMillis() - lastMoveTime);

                final Player bPlayer = player.getOnlinePlayer();
                if (bPlayer != null) {
                    bPlayer.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_AFK_COMEBACK.getValue(),
                            Placeholder.parsed("time", TimeUtils.formatTime(durationMillis / 1000))
                    ));
                    INSTANCE.getSounds().get("player-afk-comeback").play(bPlayer);
                }
                // Player was AFK, but now they moved, so we remove them from AFK status
                this.remove(uuid);
            }
        }
    }
}
