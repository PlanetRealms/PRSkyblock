package gg.mylittleplanet.skyblock.player.tp.data.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class RemoteTeleportPlanetData extends RemoteTeleportData<UUID> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final boolean warp;

    public RemoteTeleportPlanetData(@NotNull UUID target, boolean warp) {
        super(RemoteTeleportDataType.PLANET, target);
        this.warp = warp;
    }

    @Override
    public void handleTeleport(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();
        final PlanetInstance planet = this.planetManager.get(this.getTarget());

        if (warp)
            planet.warpPlayer(player);
        else
            planet.joinPlayer(player, null);
    }
}
