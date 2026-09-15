package com.planetrealms.skyblock.player.tp.data.impl;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportDataType;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@Getter
public class RemoteTeleportPlanetData extends RemoteTeleportData<UUID> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final boolean warp;

    public RemoteTeleportPlanetData(@NotNull UUID target, boolean warp) {
        super(RemoteTeleportDataType.PLANET, target);
        this.warp = warp;
    }

    @Override
    public void handleTeleport(@NotNull PRPlayer prPlayer) {
        final Player player = prPlayer.getOnlinePlayer();
        final PlanetInstance planet = this.planetManager.get(this.getTarget());

        if (warp)
            planet.warpPlayer(player);
        else
            planet.joinPlayer(player, null);
    }
}
