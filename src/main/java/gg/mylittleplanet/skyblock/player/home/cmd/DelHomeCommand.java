package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.cmd.arg.PlayerHomeArgument;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class DelHomeCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public DelHomeCommand() {
        super("delhome");

        this.withArguments(new PlayerHomeArgument())
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final PlayerHome planetHome = args.getUnchecked(0);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-set-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-del-player-home", 1500))
                        return;

                    final MLPPlayer player = playerManager.get(playerId);

                    System.out.println("BEFORE = " + player.getHomes());
                    if (!player.getHomes().remove(planetHome)) {
                        ErrorLog.unexpectedError(sender, "Failed to remove home: " + planetHome.getName() + " for player: " + sender.getName());
                        return;
                    }
                    System.out.println("AFTER = " + player.getHomes());

                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_HOME_DELETED.getValue(),
                            Placeholder.parsed("home_name", planetHome.getName())
                    ));
                    sounds.get("player-home-deleted").play(sender);
                });
    }
}
