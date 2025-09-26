package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class BackCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public BackCommand() {
        super("back");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

            final long expiryMillis = PlayerConfig.BACK_CMD_EXPIRY_MILLIS.get();
            if (player.getLastDeathData() == null
                    || (player.getLastDeathData().deathTime() + expiryMillis < System.currentTimeMillis())) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BACK_NO_LOCATION.get()));
                sounds.get("player-back-no-location").play(sender);
                return;
            }

            // FIXME NOT SAVE. IF THIS IS UNLOADED PLANET THEN BIG WHOOPS. NEED SHARED LOGIC FROM TPOFFLINE SOMEWHERE
            //   AND USE IT FOR WHEN PLAYER JOINS TO PUT HIM INTO HIS LAST LOCATION AS WELL
            sender.teleportAsync(player.getLastDeathData().deathLocation().toBukkitLocation());
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_BACK_SUCCESS.get()));
            sounds.get("player-back-success").play(sender);
        });
    }
}
