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
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.server.remote.RequestContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

/**
 * Coordinates planet tag changes. Callers request an operation here, regardless
 * of which backend owns the planet. Incoming RPC handlers only call the local
 * operation; they must not route the same request again.
 */
@NotNullByDefault
public final class PlanetTagService {
    private final PRSkyblock plugin;
    private final BackendRequestExecutor requestExecutor;
    private final TaskScheduler taskScheduler;
    private final PlanetDataManager planetDataManager;
    private final PRPlayerManager playerManager;
    private final PlayerDeferredMessagesManager deferredMessagesManager;
    private final PRSounds sounds;

    public PlanetTagService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.taskScheduler = plugin.getTaskScheduler();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.playerManager = plugin.getPlayerManager();
        this.deferredMessagesManager = plugin.getPlayerDeferredMessagesManager();
        this.sounds = plugin.getSounds();
    }

    public CompletableFuture<Boolean> setTag(
            UUID planetId,
            @Nullable String tag,
            String targetServer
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

    public CompletableFuture<Boolean> stealTag(
            UUID planetId,
            UUID newOwnerId,
            String targetServer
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
    public CompletableFuture<Boolean> setTagLocally(
            UUID planetId,
            @Nullable String tag
    ) {
        return taskScheduler.supplyAsync(plugin, () -> {
            final PlanetData planetData = planetDataManager.getFromCache(planetId);
            return planetData != null && planetDataManager.setPlanetTagPersisted(planetData, tag);
        });
    }

    /** Local implementation of a tag steal, including the original notification. */
    public CompletableFuture<Boolean> stealTagLocally(
            UUID planetId,
            UUID newOwnerId
    ) {
        return this.setTagLocally(planetId, null).thenCompose(success -> {
            if (!Boolean.TRUE.equals(success))
                return CompletableFuture.completedFuture(false);

            return taskScheduler.supplySync(plugin, () -> {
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
            UUID planetId,
            Set<UUID> members,
            UUID otherPlanetId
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
        deferredMessagesManager.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                message,
                soundName,
                null,
                "planet_tag_steal",
                Map.of(
                        "otherPlanetId", otherPlanetId.toString()
                )
        );
    }
}
