package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.member.ForwardPlanetMemberKickEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlanetFromPlayerData;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlayerFromPlanetData;
import static com.planetrealms.skyblock.planet.cmd.sub.PlanetKickCmdExecutor.handlePlayerKick;

@PRRemoteListener(ForwardPlanetMemberKickEvent.class)
public class ForwardPlanetMemberKickListener implements PlanetEventSubscriber<ForwardPlanetMemberKickEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetMemberKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID targetId = event.getKickedPlayerId();

        // if the player data is handled here, we can remove the planet from the player data here
        switch (event.getHandlingType()) {
            case PLAYER -> {
                final PRPlayer targetPlayer = playerManager.getFromCache(targetId);
                if (targetPlayer == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not remove planet " + planetId + " from player " + targetId + " because player data is null in cache"
                    );
                    return;
                }
                removePlanetFromPlayerData(
                        targetPlayer,
                        planetId
                );
            }
            case PLANET -> {
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                if (planetData == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not kick player " + targetId + " from planet " + planetId + " because planet data is null in cache"
                    );
                    return;
                }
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