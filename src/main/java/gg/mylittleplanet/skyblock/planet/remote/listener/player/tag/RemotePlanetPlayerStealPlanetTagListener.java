package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerStealPlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

@MLPRemoteListener(RemotePlanetPlayerStealPlanetTagEvent.class)
public class RemotePlanetPlayerStealPlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerStealPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerStealPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();

        if (!event.getTargetServer().equals(INSTANCE.getServerId())) {
            planetDataManager.setCachedPlanetTag(planetId, null);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetDataManager.setPlanetTag(planetData, null);
        notifyMembersAboutTagSteal(
                planetId,
                planetData.getMembersUUIDs(true),
                event.getOtherPlanetId()
        );
    }

    private void notifyMembersAboutTagSteal(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID otherPlanetId
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_STOLEN_NOTIFY_MEMBERS.get(),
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