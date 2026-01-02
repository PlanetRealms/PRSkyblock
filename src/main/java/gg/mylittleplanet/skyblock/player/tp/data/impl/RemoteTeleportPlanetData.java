package gg.mylittleplanet.skyblock.player.tp.data.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteTeleportPlanetData extends RemoteTeleportData<UUID> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    public RemoteTeleportPlanetData(@NotNull UUID target) {
        super(RemoteTeleportDataType.PLANET, target);
    }

    @Override
    public void handleTeleport(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();
        final PlanetInstance planet = this.planetManager.get(this.getTarget());

        // FIXME could be warp as well
        planet.joinPlayer(player, null);
    }
}
