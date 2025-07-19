package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerSetWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerSetWarpEvent.class)
public class RemotePlanetPlayerSetWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerSetWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerSetWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = playerManager.getPlayerNameById(playerId);
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final Set<UUID> members = remotePlanetData.getMembers(true);

        final Location warpLoc = event.getPlanetWarp().location();

        members.stream()
                .filter(uuid -> !playerId.equals(uuid))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_SET_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", playerName),
                            Placeholder.parsed("x", String.valueOf(warpLoc.getX())),
                            Placeholder.parsed("y", String.valueOf(warpLoc.getY())),
                            Placeholder.parsed("z", String.valueOf(warpLoc.getZ()))
                    ));
                    sounds.get("planet-warp-set-notify-members").play(member);
                });
    }
}