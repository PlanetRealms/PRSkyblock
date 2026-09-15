package com.planetrealms.skyblock.player.home.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.home.cmd.arg.PlayerHomeArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class DelHomeCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final PRSounds sounds = INSTANCE.getSounds();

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

                    final PRPlayer player = playerManager.getFromCache(playerId);

                    if (!player.getHomes().remove(planetHome)) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_HOMES,
                                sender,
                                "Failed to remove home: " + planetHome.getName() + " for player: " + sender.getName()
                        );
                        return;
                    }

                    sender.sendMessage(ColorUtils.color(
                            PRMessages.PLAYER_HOME_DELETED.get(),
                            Placeholder.parsed("home_name", planetHome.getName())
                    ));
                    sounds.get("player-home-deleted").play(sender);
                })
        );
    }
}
