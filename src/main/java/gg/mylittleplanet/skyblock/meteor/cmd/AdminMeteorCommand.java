package gg.mylittleplanet.skyblock.meteor.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.meteor.cmd.arg.MeteorTypeArgument;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.type.MeteorType;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.Location;

@MLPCommand
public class AdminMeteorCommand extends PaperUsageCommandTree {

    public AdminMeteorCommand() {
        super("adminmeteor");

        this.withPermission("mlp.admin.command.adminmeteor")
                .thenNestedWithUsage(
                        new LiteralArgument("create"),
                        new MeteorTypeArgument()
                                .executesPlayer((sender, args) -> {
                                    final Location location = sender.getLocation().clone();
                                    final MeteorType meteorType = args.getUnchecked(0);

                                    location.setY(MeteorConfig.METEOR_SPAWN_HEIGHT.get());

                                    meteorType.spawnMeteorite(location);
                                    sender.sendMessage(ColorUtils.color("<green>Meteor spawned!"));
                                })
                );
    }
}