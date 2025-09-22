package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import org.bukkit.Bukkit;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminMLPCommand extends CommandAPICommand {


    public AdminMLPCommand() {
        super("adminmlp");

        this.withPermission("mlp.admin.command.adminmlp")
                .withSubcommand(new CommandAPICommand("reload")
                        .executes((sender, args) -> {
                            // yaml files
                            INSTANCE.getRegisteredConfigs().forEach(ConfigPropertyClass::reload);

                            // json files
                            INSTANCE.getGUIConfigManager().reload();
                            INSTANCE.getLeaderboardManager().reload();
                            INSTANCE.getPetSkinTierManager().reload(true);
                            INSTANCE.getPetSkinManager().reload();
                            INSTANCE.getPetImplConfigManager().reload();
                            INSTANCE.getPlanetSkillManager().reload();
                            INSTANCE.getPlanetConfigManager().reload(true);
                            INSTANCE.getPlanetOreGeneratorTypeManager().reload(true);
                            INSTANCE.getPlanetMemberSettingsConfigManager().reload(true);
                            INSTANCE.getPlanetSettingsConfigManager().reload(true);
                            INSTANCE.getShopConfigManager().reload();
                            INSTANCE.getCommandForwardsManager().reload(true);
                            INSTANCE.getSounds().reload(true);
                            INSTANCE.getKitConfigManager().reload();
                            INSTANCE.getPlanetSpawnerTypeManager().reload(true);
                            INSTANCE.getMomentumBoosterManager().reload(true);

                            sender.sendMessage(ColorUtils.color("<green>Configuration files reloaded successfully."));
                        })
                )
                .withSubcommand(new CommandAPICommand("info")
                        .executes((sender, args) -> {
                            sender.sendMessage(ColorUtils.color(
                                    "<yellow>Planets: " + INSTANCE.getPlanetManager().getKeys().size() + "<newline>" +
                                            "<yellow>Worlds loaded: " + Bukkit.getWorlds().size()
                            ));
                        })
                );
    }
}
