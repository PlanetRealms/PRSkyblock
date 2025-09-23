package gg.mylittleplanet.skyblock.player.tp;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// handle requests
// store last location before accepting a teleport
@RequiredArgsConstructor
public class PlayerTeleportManager {
    private final MLPPlayerManager playerManager;
    private final MLPSounds sounds;
    // <targetId, <senderId, expiryTimestamp>>
    // FIXME need to run some expiry task
    // FIXME this will need to be synced on server start! So new servers have all the data
    private final Cache<UUID, Map<UUID, Long>> pendingTPRequests = CacheBuilder.newBuilder()
            .build();

    public boolean hasTPRequest(@NotNull UUID targetId, @NotNull UUID senderId) {
        final Map<UUID, Long> requests = pendingTPRequests.getIfPresent(targetId);
        if (requests == null) return false;
        final Long expiry = requests.get(senderId);
        if (expiry == null) return false;
        if (expiry < System.currentTimeMillis()) {
            requests.remove(senderId);
            pendingTPRequests.put(targetId, requests);
            return false;
        }
        return true;
    }

    public boolean sendTPRequest(@NotNull Player sender, @NotNull UUID targetId) {
        if (!playerManager.isOnline(targetId)) return false;

        String targetServer = playerManager.getServerByPlayerId(targetId);
        System.out.println("TARGET SERVER = " + targetServer);

        final UUID senderId = sender.getUniqueId();
        if (targetServer == null) {
            if (Bukkit.getPlayer(targetId) != null) {
                targetServer = INSTANCE.getServerId();

                final Player target = Bukkit.getPlayer(targetId);
                this.addTPRequest(senderId, targetId);
                this.notifyAboutRequest(target, senderId);
            } else return false;
        }

        final String targetName = playerManager.getPlayerNameById(targetId);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_SENT.get(),
                Placeholder.parsed("player", targetName)
        ));

        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(new RemotePlayerTPARequestEvent(senderId, targetId, targetServer));

        return true;
    }

    // FIXME finish
    public void addTPRequest(@NotNull UUID senderId, @NotNull UUID targetId) {
        final Map<UUID, Long> requests = pendingTPRequests.getIfPresent(targetId);
        if (requests != null) {
            // FIXME add expiry time to config
            requests.put(senderId, System.currentTimeMillis() + 120_000L);
            pendingTPRequests.put(targetId, requests);
        } else {
            // FIXME add expiry time to config
            pendingTPRequests.put(targetId, new HashMap<>(Map.of(senderId, System.currentTimeMillis() + 120_000L)));
        }
    }

    public void notifyAboutRequest(@NotNull Player target, @NotNull UUID senderId) {
        final String senderName = playerManager.getPlayerNameById(senderId);
        target.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_RECEIVED.get(),
                Placeholder.parsed("player", senderName)
        ));
        sounds.get("player-tpa-received").play(target);
    }
}
