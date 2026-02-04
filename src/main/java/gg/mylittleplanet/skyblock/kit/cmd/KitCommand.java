package gg.mylittleplanet.skyblock.kit.cmd;

import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.kit.cmd.arg.KitArgument;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.gui.KitsGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

@MLPCommand
public class KitCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public KitCommand() {
        super("kit");

        this.executesPlayer((sender, args) -> {
                    final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());
                    new KitsGUI(player).show(sender);
                    sounds.get("kits-gui").play(sender);
                })
                .then(new KitArgument()
                        .executesPlayer((sender, args) -> {
                            final KitConfig kitConfig = args.getUnchecked(0);
                            final String kitId = args.getRaw(0);
                            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

                            KitsGUI.handleTakeOutKit(player, kitId, kitConfig);
                        })
                );
    }
}
