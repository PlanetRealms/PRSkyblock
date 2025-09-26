package gg.mylittleplanet.skyblock.player.tp;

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

// FIXME store last location before accepting a teleport
// FIXME add back command
// FIXME add tpacancel command
@RequiredArgsConstructor
public class PlayerTeleportManager {
    private final MLPPlayerManager playerManager;
    private final RemotePlayerManager remotePlayerManager;
    private final MLPSounds sounds;
    private final TaskScheduler taskScheduler;

    // <targetId, <senderId, expiryTimestamp>>
    // FIXME this will need to be synced on server start! So new servers have all the data
    private final Map<UUID, List<TPRequest>> pendingRequests = new ConcurrentHashMap<>();

    public PlayerTeleportManager(@NotNull MLPSkyblock mlpSkyblock) {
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
            final String senderName = playerManager.getPlayerNameById(senderId);
            target.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_TPA_EXPIRED_TARGET.get(),
                    Placeholder.parsed("player", senderName)
            ));
            sounds.get("player-tpa-expired-target").play(target);
        }

        if (Bukkit.getPlayer(senderId) != null) {
            final Player sender = Bukkit.getPlayer(senderId);
            final String targetName = playerManager.getPlayerNameById(targetId);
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

        final TPRequest request = requests.stream()
                .filter(req -> req.senderId().equals(senderId))
                .filter(req -> type == null || req.type().equals(type))
                .findFirst()
                .orElse(null);
        if (request == null) return false;
        final long expiry = request.expirationTime();
        if (expiry < System.currentTimeMillis()) {
            requests.remove(request);
            pendingRequests.put(targetId, requests);
            return false;
        }
        return true;
    }

    public boolean sendTPRequest(@NotNull Player sender, @NotNull UUID targetId, @NotNull Type type) {
        if (!playerManager.isOnline(targetId)) return false;

        String targetServer = playerManager.getServerByPlayerId(targetId);
        System.out.println("TARGET SERVER = " + targetServer);

        final UUID senderId = sender.getUniqueId();
        final TPRequest request = this.addTPRequest(senderId, targetId, type);

        if (targetServer == null) {
            if (Bukkit.getPlayer(targetId) != null) {
                targetServer = INSTANCE.getServerId();
                this.notifyAboutRequestReceived(request);
            } else return false;
        }

        final String targetName = playerManager.getPlayerNameById(targetId);
        sender.sendMessage(ColorUtils.color(
                type.getRequestMessageSender().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-sent").play(sender);

        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(new RemotePlayerTPARequestEvent(senderId, request, targetServer));

        return true;
    }

    public boolean acceptTPRequest(@NotNull Player target, @NotNull TPRequest request) {
        final UUID targetId = target.getUniqueId();
        final UUID senderId = request.senderId();

        String senderServer = playerManager.getServerByPlayerId(senderId);
        if (senderServer == null) {
            if (Bukkit.getPlayer(senderId) == null) {
                final String senderName = playerManager.getPlayerNameById(senderId);
                target.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_TPA_SENDER_OFFLINE.get(),
                        Placeholder.parsed("player", senderName)
                ));
                return true;
            } else senderServer = INSTANCE.getServerId();
        }

        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
        eventBus.post(new RemotePlayerTPRequestAcceptEvent(targetId, request, senderServer));

        final String targetName = playerManager.getPlayerNameById(senderId);
        target.sendMessage(ColorUtils.color(
                request.type().getAcceptedMessageTarget().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-accepted-target").play(target);

        // both on same server (current server)
        if (INSTANCE.getServerId().equals(senderServer)) {
            final Player sender = Bukkit.getPlayer(senderId);
            if (sender == null) {
                ErrorLog.unexpectedError(target, "Tried to accept TPA request on server where sender is offline");
                return false;
            }
            this.notifyAboutRequestAccepted(request);
            taskScheduler.schedule(Tasks.later(INSTANCE, 10L, ctx ->
                    sender.teleportAsync(target.getLocation())
            ));
        } else {
            final String finalSenderServer = senderServer;
            taskScheduler.schedule(Tasks.later(INSTANCE, 10L, ctx -> {
                if (request.type() == Type.TP_HERE)
                    remotePlayerManager.teleportToRemotePlayer(finalSenderServer, targetId, senderId);
                else if (request.type() == Type.TP_AWAY)
                    remotePlayerManager.teleportToRemotePlayer(finalSenderServer, senderId, targetId);
            }));
        }

        return true;
    }

    public boolean removeTPRequest(@NotNull TPRequest tpRequest) {
        final UUID targetId = tpRequest.targetId();
        final List<TPRequest> requests = pendingRequests.get(targetId);
        if (requests == null) return false;

        final boolean removed = requests.removeIf(req ->
                req.senderId().equals(tpRequest.senderId())
                        && req.type().equals(tpRequest.type())
                        && req.expirationTime() == tpRequest.expirationTime()
        );
        if (requests.isEmpty())
            pendingRequests.remove(targetId);
        else
            pendingRequests.put(targetId, requests);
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
        final String senderName = playerManager.getPlayerNameById(senderId);

        target.sendMessage(ColorUtils.color(
                request.type().getRequestMessageTarget().get(),
                Placeholder.parsed("player", senderName)
        ));
        sounds.get("player-tpa-received").play(target);
    }

    public void notifyAboutRequestAccepted(@NotNull TPRequest request) {
        final Player sender = Bukkit.getPlayer(request.senderId());
        if (sender == null) return;

        final String targetName = playerManager.getPlayerNameById(request.targetId());
        sender.sendMessage(ColorUtils.color(
                request.type().getAcceptedMessageSender().get(),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("player-tpa-accepted-sender").play(sender);
    }
}
