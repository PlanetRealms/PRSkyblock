package com.planetrealms.skyblock.planet.tag;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetSetPlanetTagRequest;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetStealPlanetTagRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.server.remote.RequestContext;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

/**
 * Coordinates planet tag changes. Callers request an operation here, regardless
 * of which backend owns the planet. Incoming RPC handlers only call the local
 * operation; they must not route the same request again.
 */
public final class PlanetTagService {
    private final PRSkyblock plugin;
    private final BackendRequestExecutor requestExecutor;
    private final PlanetDataManager planetDataManager;
    private final PRPlayerManager playerManager;
    private final PRSounds sounds;

    public PlanetTagService(@NotNull PRSkyblock plugin) {
        this.plugin = plugin;
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.playerManager = plugin.getPlayerManager();
        this.sounds = plugin.getSounds();
    }

    public @NotNull CompletableFuture<Boolean> setTag(
            @NotNull UUID planetId,
            @Nullable String tag,
            @NotNull String targetServer
    ) {
        return requestExecutor.execute(
                targetServer,
                new PlanetSetPlanetTagRequest(planetId, tag),
                () -> this.setTagLocally(planetId, tag),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_TAG,
                        "set planet tag for " + planetId
                )
        ).thenApply(success -> {
            if (Boolean.TRUE.equals(success) && !targetServer.equals(plugin.getServerId()))
                planetDataManager.setCachedPlanetTag(planetId, tag);
            return success;
        });
    }

    public @NotNull CompletableFuture<Boolean> stealTag(
            @NotNull UUID planetId,
            @NotNull UUID newOwnerId,
            @NotNull String targetServer
    ) {
        return requestExecutor.execute(
                targetServer,
                new PlanetStealPlanetTagRequest(planetId, newOwnerId),
                () -> this.stealTagLocally(planetId, newOwnerId),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_TAG,
                        "release inactive planet tag for " + planetId
                )
        );
    }

    /**
     * The authoritative operation called by both the local route and the RPC
     * handler. Saving is asynchronous; success is reported after persistence.
     */
    public @NotNull CompletableFuture<Boolean> setTagLocally(
            @NotNull UUID planetId,
            @Nullable String tag
    ) {
        return ForwardRequestExecution.onAsyncThread(() -> {
            final PlanetData planetData = planetDataManager.getFromCache(planetId);
            return planetData != null && planetDataManager.setPlanetTagPersisted(planetData, tag);
        });
    }

    /** Local implementation of a tag steal, including the original notification. */
    public @NotNull CompletableFuture<Boolean> stealTagLocally(
            @NotNull UUID planetId,
            @NotNull UUID newOwnerId
    ) {
        return this.setTagLocally(planetId, null).thenCompose(success -> {
            if (!Boolean.TRUE.equals(success))
                return CompletableFuture.completedFuture(false);

            return ForwardRequestExecution.onMainThread(() -> {
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                if (planetData == null)
                    return false;
                this.notifyMembersAboutTagSteal(
                        planetId,
                        planetData.getMembersUUIDs(true),
                        newOwnerId
                );
                return true;
            });
        });
    }

    private void notifyMembersAboutTagSteal(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID otherPlanetId
    ) {
        final Component message = ColorUtils.color(
                PRMessages.PLANET_TAG_STOLEN_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("stoler", playerManager.getPlayerNameByIdSafe(otherPlanetId))
        );

        final String soundName = "planet-tag-stolen-notify-members";
        notifyAllOnlineMembers(
                members,
                null,
                message,
                sounds.get(soundName)
        );
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                null,
                "planet_tag_steal",
                Map.of(
                        "planetId", planetId.toString(),
                        "otherPlanetId", otherPlanetId.toString()
                )
        );
    }
}
