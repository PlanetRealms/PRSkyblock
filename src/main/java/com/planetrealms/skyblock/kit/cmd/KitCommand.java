package com.planetrealms.skyblock.kit.cmd;

import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.kit.cmd.arg.KitArgument;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.kit.gui.KitsGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

@PRCommand
public class KitCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    public KitCommand() {
        super("kit");

        this.executesPlayer((sender, args) -> {
                    final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());
                    new KitsGUI(player).show(sender);
                    sounds.get("kits-gui").play(sender);
                })
                .then(new KitArgument()
                        .executesPlayer((sender, args) -> {
                            final KitConfig kitConfig = args.getUnchecked(0);
                            final String kitId = args.getRaw(0);
                            final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());

                            KitsGUI.handleTakeOutKit(player, kitId, kitConfig);
                        })
                );
    }
}
