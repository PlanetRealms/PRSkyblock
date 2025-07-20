package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerLeaveEvent;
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
@MLPRemoteListener(eventType = RemotePlanetPlayerLeaveEvent.class)
public class RemotePlanetPlayerLeaveListener implements Listener, EventSubscriber<RemotePlanetPlayerLeaveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetData().getPlanetId();

        if (!event.getInstanceId().equals(MLPConfig.SERVER_ID.getValue())) {
            this.notifyOnlineMembers(event.getPlanetData(), playerId);
            return;
        }

        final PlanetData planetData = planetDataManager.get(planetId);
        planetData.getMembers().remove(playerId);

        planetDataManager.saveValue(planetData);
        System.out.println("REMOVED PLANET MEMBER ON REMOTE: " + playerId + " from planet: " + planetId);

        this.notifyOnlineMembers(event.getPlanetData(), playerId);
    }

    private void notifyOnlineMembers(@NotNull RemotePlanetData remotePlanetData, @NotNull UUID playerId) {
        final Set<UUID> members = remotePlanetData.getMembers(true);
        final String senderName = playerManager.getPlayerNameById(playerId);

        members.stream()
                .filter(uuid -> !playerId.equals(uuid))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName)
                    ));
                    sounds.get("planet-join-success-notify-members").play(member);
                });
    }
}