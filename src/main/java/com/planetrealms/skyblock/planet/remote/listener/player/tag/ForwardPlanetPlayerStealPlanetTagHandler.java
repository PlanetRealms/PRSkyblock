package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.tag.ForwardPlanetStealPlanetTagEvent;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

@PRRequestListener(ForwardPlanetStealPlanetTagEvent.class)
public class ForwardPlanetPlayerStealPlanetTagHandler implements RequestHandler<ForwardPlanetStealPlanetTagEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetStealPlanetTagEvent request) {
        try {
            return CompletableFuture.completedFuture(this.execute(request));
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    private boolean execute(@NotNull ForwardPlanetStealPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not handle steal tag for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        planetDataManager.setPlanetTag(planetData, null);
        notifyMembersAboutTagSteal(
                planetId,
                planetData.getMembersUUIDs(true),
                event.getOtherPlanetId()
        );
        return true;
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