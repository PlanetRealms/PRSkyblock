package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.member.RemotePlanetMemberKickEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlanetFromPlayerData;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlayerFromPlanetData;
import static com.planetrealms.skyblock.planet.cmd.sub.PlanetKickCmdExecutor.handlePlayerKick;

@PRRemoteListener(RemotePlanetMemberKickEvent.class)
public class RemotePlanetMemberKickListener implements PlanetEventSubscriber<RemotePlanetMemberKickEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetMemberKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID targetId = event.getKickedPlayerId();

        // if the player data is handled here, we can remove the planet from the player data here
        switch (event.getHandlingType()) {
            case PLAYER -> {
                final PRPlayer targetPlayer = playerManager.getFromCache(targetId);
                removePlanetFromPlayerData(
                        targetPlayer,
                        planetId
                );
            }
            case PLANET -> {
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                // if the planet instance is handled here, we can remove the player from the planet data here
                removePlayerFromPlanetData(
                        targetId,
                        planetData
                );
                handlePlayerKick(
                        planetId,
                        targetId,
                        playerId,
                        planetData.getMembersUUIDs(true)
                );
            }
        }
    }
}