package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.chat.config.ChatConfig;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetPlayerOwnableBlocksConfig;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig;
import gg.mylittleplanet.skyblock.player.lost_items.PlayerLostItemsConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminMLPCommand extends CommandAPICommand {


    public AdminMLPCommand() {
        super("adminmlp");

        this.withPermission("mlp.admin.command.adminmlp")
                // FIXME use the set from main class and just do this for the json things
                .withSubcommand(new CommandAPICommand("reload")
                        .executes((sender, args) -> {
                            INSTANCE.getGUIConfigManager().reload();
                            INSTANCE.getLeaderboardManager().reload();
                            INSTANCE.getPetSkinTierManager().reload(true);
                            INSTANCE.getPetSkinManager().reload();
                            INSTANCE.getPetImplConfigManager().reload();
                            PetConfig.INSTANCE.reload();
                            INSTANCE.getPlanetSkillManager().reload();
                            INSTANCE.getPlanetConfigManager().reload(true);
                            INSTANCE.getPlanetOreGeneratorTypeManager().reload(true);
                            PlanetGlobalConfig.INSTANCE.reload();
                            INSTANCE.getPlanetMemberSettingsConfigManager().reload(true);
                            INSTANCE.getPlanetSettingsConfigManager().reload(true);
                            PlanetPlayerOwnableBlocksConfig.INSTANCE.reload();
                            PlayerHomeConfig.INSTANCE.reload();
                            PlayerVaultConfig.INSTANCE.reload();
                            PlayerConfig.INSTANCE.reload();
                            PlayerLostItemsConfig.INSTANCE.reload();
                            TradeConfig.INSTANCE.reload();
                            INSTANCE.getShopConfigManager().reload();
                            AuctionHouseConfig.INSTANCE.reload();
                            ChatConfig.INSTANCE.reload();
                            INSTANCE.getCommandForwardsManager().reload(true);
                            MLPConfig.INSTANCE.reload();
                            MLPMessages.INSTANCE.reload();
                            INSTANCE.getSounds().reload(true);
                            WorldManagerConfig.INSTANCE.reload();
                            INSTANCE.getKitConfigManager().reload();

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
