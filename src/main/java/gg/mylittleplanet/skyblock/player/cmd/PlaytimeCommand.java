package gg.mylittleplanet.skyblock.player.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PlaytimeCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public PlaytimeCommand(@NotNull String commandName) {
        super(commandName);

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());
            final String playtime = TimeUtils.formatTime(player.getTotalPlayTimeMillis() / 1000);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_PLAYTIME_CMD.get(),
                    Placeholder.parsed("playtime", playtime)
            ));
            sounds.get("player-playtime-cmd").play(sender);
        });
    }
}
