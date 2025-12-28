package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.cmd.arg.PlayerHomeArgument;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class DelHomeCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public DelHomeCommand() {
        super("delhome");

        this.then(new PlayerHomeArgument()
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final PlayerHome planetHome = args.getUnchecked(0);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-set-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-del-player-home", 1500))
                        return;

                    final MLPPlayer player = playerManager.getFromCache(playerId);

                    if (!player.getHomes().remove(planetHome)) {
                        ErrorLog.unexpectedError(
                                DebugSource.PLAYER_HOMES,
                                sender,
                                "Failed to remove home: " + planetHome.getName() + " for player: " + sender.getName()
                        );
                        return;
                    }

                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_HOME_DELETED.get(),
                            Placeholder.parsed("home_name", planetHome.getName())
                    ));
                    sounds.get("player-home-deleted").play(sender);
                })
        );
    }
}
