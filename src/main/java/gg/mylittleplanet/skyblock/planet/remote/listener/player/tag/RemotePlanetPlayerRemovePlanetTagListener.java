package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerRemovePlanetTagEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

@MLPRemoteListener(RemotePlanetPlayerRemovePlanetTagEvent.class)
public class RemotePlanetPlayerRemovePlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerRemovePlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerRemovePlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();

        if (!event.getTargetServer().equals(INSTANCE.getServerId())) {
            planetDataManager.setCachedPlanetTag(planetId, null);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetDataManager.setPlanetTag(planetData, null);
        notifyEveryoneAboutTagRemove(
                event.getPlayerId(),
                planetId,
                planetData.getMembersUUIDs(true)
        );
    }

    private void notifyEveryoneAboutTagRemove(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        playerManager.sendSoundToProxyPlayers(
                Set.of(senderId),
                sounds.get("planet-tag-remove")
        );
        playerManager.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(MLPMessages.PLANET_TAG_REMOVE.get())
        );
        notifyMembersAboutTagRemove(
                senderId,
                planetId,
                members
        );
    }

    private void notifyMembersAboutTagRemove(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_TAG_REMOVE_NOTIFY_MEMBERS.get());

        final String soundName = "planet-tag-remove-notify-members";
        notifyAllOnlineMembers(
                members,
                senderId,
                message,
                sounds.get(soundName)
        );
        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                null,
                "planet_tag_remove",
                Map.of(
                        "planetId", planetId.toString()
                )
        );
    }
}