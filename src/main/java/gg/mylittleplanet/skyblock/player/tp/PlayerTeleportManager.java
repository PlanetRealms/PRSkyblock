package gg.mylittleplanet.skyblock.player.tp;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPRequestAcceptEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// handle requests
// store last location before accepting a teleport
@RequiredArgsConstructor
public class PlayerTeleportManager {
    private final MLPPlayerManager playerManager;
    private final RemotePlayerManager remotePlayerManager;
    private final MLPSounds sounds;

    // <targetId, <senderId, expiryTimestamp>>
    // FIXME need to run some expiry task
    // FIXME this will need to be synced on server start! So new servers have all the data
    // FIXME add message when request expires
    private final Cache<UUID, Map<UUID, Long>> pendingRequests = CacheBuilder.newBuilder()
            .build();

    public PlayerTeleportManager(@NotNull MLPSkyblock mlpSkyblock) {
        this.playerManager = mlpSkyblock.getPlayerManager();
        this.remotePlayerManager = mlpSkyblock.getRemotePlayerManager();
        this.sounds = mlpSkyblock.getSounds();
    }

    @Unmodifiable
    public @NotNull Map<@NotNull UUID, @NotNull List<@NotNull UUID>> getPendingRequests() {
        return pendingRequests.asMap().entrySet().stream()
                .map(entry -> Map.entry(entry.getKey(), entry.getValue().keySet().stream().toList()))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getPendingRequests(@NotNull UUID targetId) {
        final Map<UUID, Long> requests = pendingRequests.getIfPresent(targetId);
        if (requests == null) return Set.of();
        return Set.copyOf(requests.keySet());
    }

    public boolean hasTPRequest(@NotNull UUID targetId, @NotNull UUID senderId) {
        final Map<UUID, Long> requests = pendingRequests.getIfPresent(targetId);
        if (requests == null) return false;
        final Long expiry = requests.get(senderId);
        if (expiry == null) return false;
        if (expiry < System.currentTimeMillis()) {
            requests.remove(senderId);
            pendingRequests.put(targetId, requests);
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
                this.notifyAboutRequestReceived(target, senderId);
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

    public boolean acceptTPRequest(@NotNull Player target, @NotNull UUID senderId) {
        final UUID targetId = target.getUniqueId();
        if (!this.hasTPRequest(targetId, senderId)) {
            ErrorLog.unexpectedError(target, "Tried to accept non-existing TPA request from " + playerManager.getPlayerNameById(senderId));
            return false;
        }

        this.removeTPRequest(senderId, targetId);

        final String senderServer = playerManager.getServerByPlayerId(senderId);
        if (senderServer == null && Bukkit.getPlayer(senderId) == null) {
            final String senderName = playerManager.getPlayerNameById(senderId);
            target.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_SENDER_OFFLINE.get(),
                    Placeholder.parsed("player", senderName)
            ));
            return true;
        }

        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(new RemotePlayerTPRequestAcceptEvent(targetId, senderId, senderServer));

        final String targetName = playerManager.getPlayerNameById(senderId);
        target.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_ACCEPTED.get(),
                Placeholder.parsed("player", targetName)
        ));
        remotePlayerManager.teleportToRemotePlayer(senderServer, target, targetId);

        return true;
    }

    public void removeTPRequest(@NotNull UUID targetId, @NotNull UUID senderId) {
        final Map<UUID, Long> requests = pendingRequests.getIfPresent(targetId);
        if (requests != null) {
            requests.remove(senderId);
            if (!requests.isEmpty())
                pendingRequests.put(targetId, requests);
            else
                pendingRequests.invalidate(targetId);
        }
    }

    public void addTPRequest(@NotNull UUID senderId, @NotNull UUID targetId) {
        final Map<UUID, Long> requests = pendingRequests.getIfPresent(targetId);
        final int expiryTime = PlayerConfig.TP_REQUEST_EXPIRY_MILLIS.get();
        final long expireAt = System.currentTimeMillis() + expiryTime;
        if (requests != null) {
            requests.put(senderId, expireAt);
            pendingRequests.put(targetId, requests);
        } else
            pendingRequests.put(targetId, new HashMap<>(Map.of(senderId, expireAt)));
    }

    public void notifyAboutRequestReceived(@NotNull Player target, @NotNull UUID senderId) {
        final String senderName = playerManager.getPlayerNameById(senderId);
        target.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_RECEIVED.get(),
                Placeholder.parsed("player", senderName)
        ));
        sounds.get("player-tpa-received").play(target);
    }

    public void notifyAboutRequestAccepted(@NotNull Player sender, @NotNull UUID targetId) {
        final String targetName = playerManager.getPlayerNameById(targetId);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_ACCEPTED_SENDER.get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-accepted-sender").play(sender);
    }
}
