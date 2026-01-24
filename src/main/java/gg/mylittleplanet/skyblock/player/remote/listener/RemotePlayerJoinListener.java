package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerJoinEvent.class)
public class RemotePlayerJoinListener implements SkyblockRemoteEventSubscriber<RemotePlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();
        final RemotePlayerData playerData = event.getRemotePlayerData();

        this.playerManager.updateCachedDatabasePlayerName(playerId, playerName, event.getOldPlayerName());
        this.playerManager.addOnlinePlayer(event.getOriginServerId(), playerData);
        // remove from local cache if it exists
        // could be for example because we needed to load the data for the player here for some reason,
        // and he was offline but from now on we can use the remote player data
        this.playerManager.removeFromCache(playerId);

        if (event.isInitialJoin())
            notifyPlanetMembers(playerId, playerName, playerData.getMemberPlanet());
    }

    // FIXME can be done on the one server and just send proxy-wide msg and sounds. No other remote event needed at all, just handle locally and send msg and sound to proxy
//    public static void notifyPlanetMembers(@NotNull UUID playerId, @NotNull String playerName, @Nullable UUID memberPlanet) {
//        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
//        final MLPSounds sounds = INSTANCE.getSounds();
//
//        final List<UUID> involvingPlanets = new ArrayList<>();
//        involvingPlanets.add(playerId);
//        if (memberPlanet != null)
//            involvingPlanets.add(memberPlanet);
//
//        // had concurrency issues, so copying to a new list first
//        List.copyOf(Bukkit.getOnlinePlayers()).stream()
//                .filter(member -> !member.getUniqueId().equals(playerId))
//                .filter(player -> involvingPlanets.contains(playerManager.getPlanetIdForPlayer(player.getUniqueId())))
//                .forEach(memberPlayer -> {
//                    memberPlayer.sendMessage(ColorUtils.color(
//                            MLPMessages.PLANET_PLAYER_NETWORK_JOIN.get(),
//                            Placeholder.parsed("player", playerName)
//                    ));
//                    sounds.get("planet-player-network-join").play(memberPlayer);
//                });
//    }
}
