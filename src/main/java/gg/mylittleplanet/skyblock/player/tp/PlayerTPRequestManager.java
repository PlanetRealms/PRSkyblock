package gg.mylittleplanet.skyblock.player.tp;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPARequestEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPRequestAcceptEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTPRequestDeniedEvent;
import gg.mylittleplanet.skyblock.player.tp.TPRequest.Type;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlayerTPRequestManager {
    private final MLPPlayerManager playerManager;
    private final RemotePlayerManager remotePlayerManager;
    private final MLPSounds sounds;
    private final TaskScheduler taskScheduler;

    // <targetId, <senderId, expiryTimestamp>>
    private final @NotNull Map<@NotNull UUID, @NotNull List<@NotNull TPRequest>> pendingRequests = new ConcurrentHashMap<>();

    public PlayerTPRequestManager(@NotNull MLPSkyblock mlpSkyblock) {
        this.playerManager = mlpSkyblock.getPlayerManager();
        this.remotePlayerManager = mlpSkyblock.getRemotePlayerManager();
        this.sounds = mlpSkyblock.getSounds();
        this.taskScheduler = mlpSkyblock.getTaskScheduler();

        this.runExpiryTask();
    }

    private void runExpiryTask() {
        taskScheduler.schedule(Tasks.timerAsync(INSTANCE, 2L, 2L, ctx -> {
            final long now = System.currentTimeMillis();
            final Set<UUID> toRemove = new HashSet<>();
            for (Map.Entry<UUID, List<TPRequest>> entry : pendingRequests.entrySet()) {
                final UUID targetId = entry.getKey();
                final List<TPRequest> requests = entry.getValue();
                final Set<UUID> expiredSenders = requests.stream()
                        .filter(e -> e.expirationTime() < now)
                        .map(TPRequest::senderId)
                        .collect(Collectors.toSet());

                requests.removeIf(req -> {
                    if (expiredSenders.contains(req.senderId())) {
                        this.sendRequestExpiredMessage(targetId, req.senderId());
                        return true;
                    }
                    return false;
                });
                if (requests.isEmpty())
                    toRemove.add(targetId);
            }
            toRemove.forEach(pendingRequests::remove);
        }));
    }

    private void sendRequestExpiredMessage(@NotNull UUID targetId, @NotNull UUID senderId) {
        if (Bukkit.getPlayer(targetId) != null) {
            final Player target = Bukkit.getPlayer(targetId);
            final String senderName = playerManager.getPlayerNameByIdSafe(senderId);
            target.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_EXPIRED_TARGET.get(),
                    Placeholder.parsed("player", senderName)
            ));
            sounds.get("player-tpa-expired-target").play(target);
        }

        if (Bukkit.getPlayer(senderId) != null) {
            final Player sender = Bukkit.getPlayer(senderId);
            final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_EXPIRED.get(),
                    Placeholder.parsed("player", targetName)
            ));
            sounds.get("player-tpa-expired").play(sender);
        }
    }

    @Unmodifiable
    public @NotNull List<@NotNull TPRequest> getPendingRequests() {
        return pendingRequests.values().stream()
                .flatMap(Collection::stream)
                .toList();
    }

    @Unmodifiable
    public @NotNull List<@NotNull TPRequest> getPendingRequests(@NotNull UUID targetId) {
        final List<TPRequest> requests = pendingRequests.get(targetId);
        if (requests == null) return List.of();
        return List.copyOf(requests);
    }

    public boolean hasTPRequest(@NotNull UUID targetId, @NotNull UUID senderId, @Nullable Type type) {
        final List<TPRequest> requests = pendingRequests.get(targetId);
        if (requests == null) return false;

        return requests.stream()
                .filter(req -> req.senderId().equals(senderId))
                .anyMatch(req -> type == null || req.type().equals(type));
    }

    public boolean sendTPRequest(@NotNull Player sender, @NotNull UUID targetId, @NotNull Type type) {
        final String targetServer = playerManager.getServerByPlayerId(targetId);
        if (targetServer == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Tried to send TPA request from " + sender.getUniqueId() + " to offline player " + targetId
            );
            return false;
        }

        final UUID senderId = sender.getUniqueId();
        final TPRequest request = this.addTPRequest(senderId, targetId, type);

        final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
        sender.sendMessage(ColorUtils.color(
                type.getRequestMessageSender().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-sent").play(sender);

        final var eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(new RemotePlayerTPARequestEvent(senderId, request, targetServer));

        if (targetServer.equals(INSTANCE.getServerId()))
            notifyAboutRequestReceived(request);

        return true;
    }

    public boolean acceptTPRequest(@NotNull MLPPlayer targetMlpPlayer, @NotNull TPRequest request) {
        final Player target = targetMlpPlayer.getOnlinePlayer();

        final UUID targetId = target.getUniqueId();
        final UUID senderId = request.senderId();

        final String senderServer = playerManager.getServerByPlayerId(senderId);
        if (senderServer == null) {
            final String senderName = playerManager.getPlayerNameByIdSafe(senderId);
            target.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_SENDER_OFFLINE.get(),
                    Placeholder.parsed("player", senderName)
            ));
            this.removeTPRequest(request);
            return true;
        }

        var event = new RemotePlayerTPRequestAcceptEvent(targetId, request, senderServer);

        final var localEventBus = INSTANCE.getLocalEventBus();
        localEventBus.post(event);

        final var eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(event);

        final String targetName = playerManager.getPlayerNameByIdSafe(senderId);
        target.sendMessage(ColorUtils.color(
                request.type().getAcceptedMessageTarget().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-accepted-target").play(target);

        // both on same server (current server)
        if (INSTANCE.getServerId().equals(senderServer)) {
            final Player sender = Bukkit.getPlayer(senderId);
            if (sender == null) {
                ErrorLog.unexpectedError(
                        DebugSourceImpl.PLAYER_TP,
                        target,
                        "Tried to accept TPA request on server where sender is offline"
                );
                return false;
            }

            if (request.type() == Type.TP_HERE)
                target.teleportAsync(sender.getLocation());
            else if (request.type() == Type.TP_AWAY)
                sender.teleportAsync(target.getLocation());
        } else {
            if (request.type() == Type.TP_HERE) {
                remotePlayerManager.teleportToRemotePlayer(senderServer, targetMlpPlayer, senderId);
            } else if (request.type() == Type.TP_AWAY) {
                // FIXME add support for remote players
                //remotePlayerManager.teleportToRemotePlayer(INSTANCE.getServerId(), senderId, targetId);
            }
        }

        return true;
    }

    public boolean denyRequest(@NotNull Player target, @NotNull TPRequest request) {
        final UUID senderId = request.senderId();
        final String senderServer = playerManager.getServerByPlayerId(senderId);
        if (senderServer == null) {
            target.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_DENY_SENDER_OFFLINE.get(),
                    Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(senderId))
            ));
            this.removeTPRequest(request);
            return true;
        }

        final var event = new RemotePlayerTPRequestDeniedEvent(senderId, request, senderServer);

        final var localEventBus = INSTANCE.getLocalEventBus();
        localEventBus.post(event);

        final var remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(event);

        return true;
    }

    public boolean removeTPRequest(@NotNull TPRequest tpRequest) {
        final UUID targetId = tpRequest.targetId();
        final List<TPRequest> requests = pendingRequests.get(targetId);
        if (requests == null) return false;

        final boolean removed = requests.remove(tpRequest);
        if (requests.isEmpty())
            pendingRequests.remove(targetId);

        return removed;
    }

    public @NotNull TPRequest addTPRequest(@NotNull UUID senderId, @NotNull UUID targetId, @NotNull Type type) {
        final int expiryTime = PlayerConfig.TP_REQUEST_EXPIRY_MILLIS.get();
        final long expireAt = System.currentTimeMillis() + expiryTime;
        final TPRequest tpRequest = new TPRequest(senderId, targetId, type, expireAt);

        this.addTPRequest(tpRequest);
        return tpRequest;
    }

    public void addTPRequest(@NotNull TPRequest tpRequest) {
        final UUID targetId = tpRequest.targetId();
        final List<TPRequest> requests = pendingRequests.get(targetId);
        if (requests != null) {
            requests.add(tpRequest);
            pendingRequests.put(targetId, requests);
        } else
            pendingRequests.put(targetId, new ArrayList<>(List.of(tpRequest)));
    }

    public void notifyAboutRequestReceived(@NotNull TPRequest request) {
        final Player target = Bukkit.getPlayer(request.targetId());
        if (target == null) return;

        final UUID senderId = request.senderId();
        final String senderName = playerManager.getPlayerNameByIdSafe(senderId);

        target.sendMessage(ColorUtils.color(
                request.type().getRequestMessageTarget().get(),
                Placeholder.parsed("player", senderName)
        ));
        sounds.get("player-tpa-received").play(target);
    }

    public void notifyAboutRequestAccepted(@NotNull TPRequest request) {
        final Player sender = Bukkit.getPlayer(request.senderId());
        if (sender == null) return;

        final String targetName = playerManager.getPlayerNameByIdSafe(request.targetId());
        sender.sendMessage(ColorUtils.color(
                request.type().getAcceptedMessageSender().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-accepted-sender").play(sender);
    }

    public void notifyAboutRequestDenied(@NotNull TPRequest request) {
        final Player sender = Bukkit.getPlayer(request.senderId());
        if (sender == null) return;

        final String targetName = playerManager.getPlayerNameByIdSafe(request.targetId());
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPA_DENY_SENDER.get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-deny-sender").play(sender);
    }
}
