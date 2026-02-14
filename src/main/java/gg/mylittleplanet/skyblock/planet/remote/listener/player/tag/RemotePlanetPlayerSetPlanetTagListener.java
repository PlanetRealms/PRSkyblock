package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerSetPlanetTagEvent;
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

@MLPRemoteListener(RemotePlanetPlayerSetPlanetTagEvent.class)
public class RemotePlanetPlayerSetPlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerSetPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();
        final String tag = event.getTag();

        if (!event.getTargetServer().equals(INSTANCE.getServerId())) {
            planetDataManager.setCachedPlanetTag(planetId, tag);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetDataManager.setPlanetTag(planetData, tag);
        notifyEveryoneAboutTagSet(
                event.getPlayerId(),
                planetId,
                planetData.getMembersUUIDs(true),
                tag
        );
    }

    private void notifyEveryoneAboutTagSet(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull String tag
    ) {
        playerManager.sendSoundToProxyPlayers(
                Set.of(senderId),
                sounds.get("planet-tag-success")
        );
        playerManager.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        MLPMessages.PLANET_TAG_SUCCESS.get(),
                        Placeholder.parsed("tag", tag)
                )
        );
        notifyMembersAboutTagSet(
                senderId,
                planetId,
                members,
                tag
        );
    }

    private void notifyMembersAboutTagSet(
            @NotNull UUID senderId,
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull String tag
    ) {
        final Component message = ColorUtils.color(
                MLPMessages.PLANET_TAG_SUCCESS_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("tag", tag),
                Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(senderId))
        );

        final String soundName = "planet-tag-success-notify-members";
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
                "planet_tag_set",
                Map.of(
                        "tag", tag,
                        "planetId", planetId.toString()
                )
        );
    }
}