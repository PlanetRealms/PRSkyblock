package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PlaytimeCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public PlaytimeCommand() {
        super("playtime");

        this.executesPlayer((sender, args) -> {
            final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());
            final String playtime = TimeUtils.formatTime(player.getTotalPlayTimeMillis() / 1000);
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_PLAYTIME_CMD.get(),
                    Placeholder.parsed("playtime", playtime)
            ));
            sounds.get("player-playtime-cmd").play(sender);
        });
    }
}
