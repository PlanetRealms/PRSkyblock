package gg.mylittleplanet.skyblock.player.remote.forwarded.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedActionType;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedPlayerAction;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class ForwardedCreatePlanetAction extends ForwardedPlayerAction {

    private final @NotNull String requestedTemplate;
    public ForwardedCreatePlanetAction(@NotNull String requestedTemplate) {
        super(ForwardedActionType.CREATE_PLANET);
        this.requestedTemplate = requestedTemplate;
    }

    @Override
    public void handle(@NotNull MLPPlayer player) {
        final Player bukkitPlayer = player.getOnlinePlayer();
        final PlanetData newPlanetData = new PlanetData(player.getPlayerId(), this.requestedTemplate);

        // will create the world and the planet instance
        INSTANCE.getPlanetManager().createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
            // something unexpected happened probably when creating the world
            if (planet == null) {
                ErrorLog.unexpectedError(player, "Error while creating new planet instance");
                return;
            }

            bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.get()));
            INSTANCE.getSounds().get("planet-creation-success").play(bukkitPlayer);

            planet.joinPlayer(bukkitPlayer, null);
        }).exceptionally(throwable -> {
            ErrorLog.unexpectedError(player, "Error while creating new planet instance", throwable);
            return null;
        });
    }
}
