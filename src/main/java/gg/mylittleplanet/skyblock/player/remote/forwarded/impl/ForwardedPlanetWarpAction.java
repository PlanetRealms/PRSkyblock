package gg.mylittleplanet.skyblock.player.remote.forwarded.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedActionType;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedPlayerAction;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetWarpCmdExecutor.handlePlayerWarp;

@Getter
public class ForwardedPlanetWarpAction extends ForwardedPlayerAction {

    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final @NotNull String targetName;
    private final @NotNull UUID planetId;
    public ForwardedPlanetWarpAction(@NotNull String targetName, @NotNull UUID planetId) {
        super(ForwardedActionType.PLANET_WARP);
        this.targetName = targetName;
        this.planetId = planetId;
    }

    @Override
    public void handle(@NotNull MLPPlayer player) {
        final Player sender = player.getOnlinePlayer();

        PLANET_MANAGER.resolveLocalPlanetInstanceAsync(sender, planetId).thenAccept(planet -> {
            if (planet == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-warp", 3000);
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("player-planet-not-found").play(sender);
                return;
            }

            if (handlePlayerWarp(sender, planet, targetName)) {
                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                        planetId,
                        player.getPlayerId(),
                        INSTANCE.getServerId()
                ));
            }
        }).exceptionally(throwable -> {
            ErrorLog.unexpectedError(sender, "Error while warping to planet", throwable);
            return null;
        });
    }
}
