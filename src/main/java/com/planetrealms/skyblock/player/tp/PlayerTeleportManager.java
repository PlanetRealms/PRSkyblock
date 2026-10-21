package com.planetrealms.skyblock.player.tp;

import com.planetrealms.commons.map.ExpiringMap;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerManager;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.task.id.IDTaskScheduler;
import com.planetrealms.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerTeleportManager {
    private final PlanetWorldManager planetWorldManager;
    private final PlanetManager planetManager;
    private final RemotePlanetManager remotePlanetManager;
    private final RemotePlayerManager remotePlayerManager;
    private final PRPlayerManager playerManager;
    private final PRSounds sounds;
    private final ProtocolServerType serverType;
    private final IDTaskScheduler teleportScheduler = new IDTaskScheduler();
    private final RemoteServerManager remoteServerManager;
    private final ExpiringMap<UUID, RemoteTeleportData<?>> pendingTeleports = new ExpiringMap<>(10000);

    public PlayerTeleportManager(@NotNull PRSkyblock plugin) {
        this.planetWorldManager = plugin.getPlanetWorldManager();
        this.planetManager = plugin.getPlanetManager();
        this.remotePlanetManager = plugin.getRemotePlanetManager();
        this.remotePlayerManager = plugin.getRemotePlayerManager();
        this.playerManager = plugin.getPlayerManager();
        this.sounds = plugin.getSounds();
        this.serverType = plugin.getServerType();
        this.remoteServerManager = plugin.getRemoteServerManager();
    }

    public void addTeleportData(@NotNull UUID playerId, @NotNull RemoteTeleportData<?> teleportData) {
        this.pendingTeleports.add(playerId, teleportData);
    }

    /**
     * Teleports a player away from a planet world to the server spawn if they are currently
     * located in a world associated with the specified planet ID.
     *
     * @param targetId The UUID of the player to teleport.
     * @param planetId The UUID of the planet to check against.
     */
    public void teleportPlayerAwayFromPlanet(@NotNull UUID targetId, @NotNull UUID planetId) {
        final @Nullable Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        if (planetWorldManager.isPlanetWorld(planetId, player.getWorld().getName()))
            this.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
    }

    /**
     * Teleports the player to the spawn location of the specified server type.
     * If the current server is the same as the target server type, it teleports the player
     * to the local spawn location.
     * Otherwise, it redirects the player to the appropriate server.
     *
     * @param sender     The player to teleport.
     * @param serverType The type of server to teleport to (e.g., LOBBY).
     * @return A CompletableFuture that resolves to the server ID the player was teleported to, or null if teleportation failed.
     */
    public @NotNull CompletableFuture<@Nullable String> teleportToServerSpawn(@NotNull Player sender, @NotNull ProtocolServerType serverType) {
        if (!remoteServerManager.isServerTypeAvailable(serverType)) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Attempted to teleport player " + sender.getUniqueId() + " to server type " + serverType +
                            " but no servers of that type are currently available."
            );
            return CompletableFuture.completedFuture(null);
        }

        if (serverType.isHostMode()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Attempted to teleport player " + sender.getUniqueId() + " to HOST server spawn. " +
                            "This is not allowed since PLANETS servers don't have a spawn and players should instead be moved" +
                            "to the LOBBY server."
            );
            return this.teleportToServerSpawn(sender, ProtocolServerType.LOBBY);
        }

        if (serverType == ProtocolServerType.PROXY) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    sender,
                    "Attempted to teleport player " + sender.getUniqueId() + " to PROXY server spawn. " +
                            "This is not allowed since the PROXY server is not an actual server and players should instead be moved" +
                            "to the LOBBY server."
            );
            return this.teleportToServerSpawn(sender, ProtocolServerType.LOBBY);
        }

        if (this.serverType == serverType) {
            return sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get())
                    .thenApply(success -> {
                        if (!success) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_TP,
                                    sender,
                                    "Failed to teleport player " + sender.getUniqueId() + " to local spawn location on server type " + serverType
                            );
                        }
                        return INSTANCE.getServerId();
                    });
        }

        return remotePlayerManager.switchToRemoteServer(sender.getUniqueId(), serverType);
    }

    /**
     * Handles teleportation logic for a player upon joining the server.
     * <p>
     * This method determines where a player should be teleported when they join a server,
     * based on their remote teleport data, last known location, and the type of server
     * (e.g., Planet server). It ensures the player is placed at an appropriate location
     * or falls back to the server spawn if no valid destination can be resolved.
     * </p>
     *
     * <p><b>Logic overview:</b></p>
     * <ul>
     *     <li>If the player has remote teleport data, it is used to directly teleport the player.</li>
     *     <li>If the player has a saved last location the method attempts to restore them to that world and position.</li>
     *     <li>If the corresponding planet instance is located on another server, the player is sent to the server spawn as a fallback.
     *     This is something that should not happen though and indicated a failure in the proxy logic</li>
     *     <li>If the planet instance is not currently loaded anywhere, it attempts to load it locally
     *     and teleport the player there.</li>
     *     <li>Planet instance resolution may occur asynchronously to avoid blocking the main thread.</li>
     * </ul>
     *
     * <p>Error conditions and unusual cases (such as missing planet instances or inconsistent proxy bindings)
     * are logged through the debug and error logging systems for diagnostics.</p>
     *
     * @param prPlayer the {@link PRPlayer} object representing the player being handled; provides access to
     *                 both in-game and persisted player data
     */
    public void handleJoinLocation(PRPlayer prPlayer) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_TP,
                String.format(
                        "Handling join location for player %s. Is initial join: %s",
                        prPlayer.getPlayerId(),
                        prPlayer.isInitialJoin()
                )
        );
        final var player = prPlayer.getOnlinePlayer();
        final var teleportData = this.pendingTeleports.remove(prPlayer.getPlayerId());

        // player is supposed to go somewhere specific here
        if (teleportData != null) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_TP,
                    "Teleport data found for player " + prPlayer.getPlayerId() + ", handling teleport."
            );
            teleportData.handleTeleport(prPlayer);
            return;
            // we should move him to his last location on the planet
        } else if (serverType == ProtocolServerType.PLANETS) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_TP,
                    "Player " + prPlayer.getPlayerId() + " is on initial join to a PLANETS server, checking last known location."
            );
            final LocationData lastLoc = prPlayer.getLastSeenLocations().get(serverType);
            if (lastLoc != null) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_TP,
                        "Last known location found for player " + prPlayer.getPlayerId() + ": " + lastLoc +
                                ". Attempting to resolve planet instance and teleport."
                );
                final var worldName = lastLoc.worldName();
                final var planetInstance = this.planetManager.getInstanceFromWorld(worldName);
                if (planetInstance != null) {
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_TP,
                            "Planet instance found for world " + worldName + ". Teleporting player " + prPlayer.getPlayerId() + " to last known location."
                    );
                    planetInstance.joinPlayer(player, LocationDataParser.toBukkitLocation(lastLoc));
                } else {
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_TP,
                            "No planet instance found for world " + worldName + ". Attempting to resolve planet ID and load instance."
                    );
                    final UUID planetId = planetWorldManager.getPlanetOwnerId(worldName);
                    if (planetId == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TP,
                                "Failed to resolve planet ID for world " + worldName + " when attempting to teleport player " + prPlayer.getPlayerId() + " to last known location."
                        );
                        // should be impossible
                        this.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
                        return;
                    }

                    if (remotePlanetManager.getServerByPlanetId(planetId) != null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TP,
                                "Planet the player (" + player.getUniqueId() + ") was supposed to be teleported to on his first join is loaded on a different server." +
                                        " This means there is a flaw within the proxy backend server binding system."
                        );
                        this.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
                        return;
                    }

                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_TP,
                            "Planet instance for planet ID " + planetId + " is not loaded on this server. Attempting to load it locally and teleport player " + prPlayer.getPlayerId() + "."
                    );
                    // the planet should be loaded, and it's not loaded anywhere else
                    planetManager.resolveLocalPlanetInstanceAsync(player, planetId).
                            thenAccept(newPlanetInstance -> {
                                if (newPlanetInstance != null) {
                                    DEBUG_LOGGER.debug(
                                            DebugSourceImpl.PLAYER_TP,
                                            "Successfully loaded planet instance for planet ID " + planetId + ". Teleporting player " + prPlayer.getPlayerId() + " to last known location."
                                    );
                                    newPlanetInstance.joinPlayer(player, LocationDataParser.toBukkitLocation(lastLoc));
                                } else {
                                    // should not happen
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLANET_INSTANCE,
                                            "Failed to resolve local planet instance when initially joining planet server for player " + player.getUniqueId() + "(1)"
                                    );
                                    this.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
                                }
                            })
                            .exceptionally(ex -> {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        "Failed to resolve local planet instance when initially joining planet server for player " + player.getUniqueId() + "(2)",
                                        ex
                                );
                                return null;
                            });
                }
                return;
            }
        }


        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_TP,
                "No teleport data or last known location found for player " + prPlayer.getPlayerId() + ". Teleporting to server spawn."
        );
        if (!serverType.isHostMode()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_TP,
                    "Server type is not a host mode, teleporting player " + prPlayer.getPlayerId() + " to server spawn."
            );
            this.teleportToServerSpawn(player, serverType);
        }
    }

    public void teleportWithCountdown(@NotNull Player player, @NotNull PlayerTeleportCountdownTask tpTask) {
        final String taskId = "player-tp-" + player.getUniqueId();
        final var ctx = teleportScheduler.schedule(taskId, tpTask, (id, existingCtx) -> {
            // cancel silently so the countdown doesn't send a cancel message
            existingCtx.cancelSilently();
        });
        tpTask.setCountdownContext(ctx);
    }

    /**
     * Handles the warp attempt of a visitor to a planet, checking for public warp settings
     * and visitor's ban status. Already sends appropriate messages and plays sounds based on the outcome.
     *
     * @param visitor          The player attempting to warp.
     * @param remotePlanetData The remote planet data containing settings and ban list.
     * @return True if the warp checks failed (i.e., the visitor cannot warp), false if the visitor is allowed to warp.
     * @implNote Does not actually teleport the player anywhere, it just performs the checks to allow or deny the warp,
     * sending messages and playing sounds as needed and returning the result.
     */
    public boolean handleFailedPlanetWarpChecks(
            @NotNull Player visitor,
            @NotNull RemotePlanetData remotePlanetData
    ) {
        final boolean isMember = remotePlanetData.getMembersUUIDs(true).contains(visitor.getUniqueId());
        // members can always warp
        if (isMember) return false;

        final String ownerName = playerManager.getPlayerNameByIdSafe(remotePlanetData.getPlanetId());
        final boolean publicWarp = Boolean.TRUE.equals(remotePlanetData.getSettings()
                .getSetting(PlanetSettingImpl.PUBLIC_WARP)
                .getValue());
        if (!publicWarp) {
            visitor.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("planet_owner", ownerName)
            ));

            sounds.get("planet-warp-not-public").play(visitor);
            return true;
        }

        final int visitorLimit = remotePlanetData.getPlanetConfig().visitorLimit();
        if (remotePlanetData.getVisitorsUUIDs().size() >= visitorLimit) {
            visitor.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_WARP_VISITOR_LIMIT_REACHED.get(),
                    Placeholder.parsed("planet_owner", ownerName),
                    Placeholder.parsed("visitor_limit", String.valueOf(visitorLimit))
            ));
            sounds.get("planet-warp-visitor-limit-reached").play(visitor);
            return true;
        }

        final boolean visitorNotBanned = !remotePlanetData.getBannedVisitors().contains(visitor.getUniqueId());
        if (!visitorNotBanned) {
            visitor.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_WARP_VISITOR_BANNED.get(),
                    Placeholder.parsed("planet_owner", ownerName)
            ));
            sounds.get("planet-warp-visitor-banned").play(visitor);
            return true;
        }
        return false;
    }

    /**
     * Teleports a player to a specified location safely, ensuring that if the location
     * is on a planet world, the planet is loaded and the player has permission to warp there.
     *
     * @param player                 The player to teleport.
     * @param locationData           The target location data to teleport to.
     * @param bypassPlanetWarpChecks If true, skips the planet warp access checks.
     * @return A CompletableFuture that resolves to true if the teleportation was successful,
     * or false if it failed for any reason (e.g., planet couldn't be loaded, no permission).
     * @implNote Exceptions on the CompletableFuture are already handled here, so no need to run .exceptionally again.
     */
    public @NotNull CompletableFuture<@NotNull Boolean> teleportSafelyAsync(@NotNull Player player,
                                                                            @NotNull LocationData locationData,
                                                                            boolean bypassPlanetWarpChecks) {
        final String worldName = locationData.worldName();
        // this need to make sure that either the planet is loaded (locally or remotely)
        // or needs to preload the planet here
        if (planetWorldManager.isPlanetWorld(worldName)) {
            final UUID planetId = planetWorldManager.getPlanetOwnerId(worldName);
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            if (!bypassPlanetWarpChecks && this.handleFailedPlanetWarpChecks(player, remotePlanetData))
                return CompletableFuture.completedFuture(false);

            return CompletableFuture.supplyAsync(() -> {
                final AtomicBoolean teleported = new AtomicBoolean(false);
                planetManager.runActionLocalOrRemoteSync(
                        "teleport-safely-check-loaded",
                        player,
                        planetId,
                        planetInstance ->
                                player.teleportAsync(LocationDataParser.toBukkitLocation(locationData))
                                        .thenRun(() -> teleported.set(true)),
                        (server, remotePlanetData2) -> {
                            remotePlayerManager.teleportToRemoteLocation(player.getUniqueId(), server, locationData);
                            teleported.set(true);
                        },
                        () -> {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_TP,
                                    player,
                                    "Failed to load planet " + planetId + " to teleport to. The planet is missing it seems."
                            );
                            teleported.set(false);
                        },
                        remotePlanetData.getMembersUUIDs(true).contains(player.getUniqueId())
                );
                return teleported.get();
            }).exceptionally(
                    ex -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TP,
                                player,
                                "Failed exceptionally to teleport safely to planet location " + locationData,
                                ex
                        );
                        return false;
                    }
            );
        }

        player.teleportAsync(LocationDataParser.toBukkitLocation(locationData));
        return CompletableFuture.completedFuture(true);
    }
}
