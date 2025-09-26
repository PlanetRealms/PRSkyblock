package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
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

            // FIXME make configurable
            final long expiryMillis = 5 * 60 * 1000L;
            if (player.getLastDeathData() == null
                    || (player.getLastDeathData().deathTime() + expiryMillis < System.currentTimeMillis())) {
                // FIXME add msg and sound
                sender.sendMessage("no loc");
                return;
            }

            // FIXME NOT SAVE. IF THIS IS UNLOADED PLANET THEN BIG WHOOPS. NEED SHARED LOGIC FROM TPOFFLINE SOMEWHERE
            //   AND USE IT FOR WHEN PLAYER JOINS TO PUT HIM INTO HIS LAST LOCATION AS WELL
            sender.teleportAsync(player.getLastDeathData().deathLocation().toBukkitLocation());
            // FIXME add sound and msg
        });
    }
}
