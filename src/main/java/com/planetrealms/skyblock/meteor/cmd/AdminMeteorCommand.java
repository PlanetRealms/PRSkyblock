package com.planetrealms.skyblock.meteor.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.meteor.cmd.arg.MeteorTypeArgument;
import com.planetrealms.skyblock.meteor.config.MeteorConfig;
import com.planetrealms.skyblock.meteor.type.MeteorType;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.Location;

@PRCommand
public class AdminMeteorCommand extends PaperUsageCommandTree {

    public AdminMeteorCommand() {
        super("adminmeteor");

        this.withPermission("pr.admin.command.adminmeteor")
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