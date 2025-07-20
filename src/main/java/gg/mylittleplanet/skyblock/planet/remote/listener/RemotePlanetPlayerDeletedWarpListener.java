package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerDeletedWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerDeletedWarpEvent.class)
public class RemotePlanetPlayerDeletedWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerDeletedWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerDeletedWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID planetId = remotePlanetData.getPlanetId();

        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            // If this server doesn't have the planet loaded, just notify the members of the planet on this server
            this.notifyOnlineMembers(remotePlanetData, playerId);
            return;
        }

        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            final String senderName = playerManager.getPlayerNameById(playerId);

            final PlanetData planetData = planet.getPlanetData();
            planetData.setPlanetWarp(null);
            planetDataManager.saveValue(planetData);

            this.notifyOnlineMembers(remotePlanetData, playerId);
        });
    }

    private void notifyOnlineMembers(@NotNull RemotePlanetData remotePlanetData, @NotNull UUID playerId) {
        final Set<UUID> members = remotePlanetData.getMembers(true);
        final String playerName = playerManager.getPlayerNameById(playerId);

        members.stream()
                .filter(uuid -> !playerId.equals(uuid))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_DELETED_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", playerName)
                    ));
                    sounds.get("planet-warp-deleted-notify-members").play(member);
                });
    }
}