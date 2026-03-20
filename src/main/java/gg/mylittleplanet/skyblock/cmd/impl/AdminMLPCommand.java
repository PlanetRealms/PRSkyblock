package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.logger.DebugLevel;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.item.fake.FakeItemStackHandler;
import gg.mylittleplanet.toolkit.MLPToolkit;
import gg.mylittleplanet.toolkit.command.arg.EnumArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminMLPCommand extends PaperUsageCommandTree {


    public AdminMLPCommand() {
        super("adminmlp");

        this.withPermission("mlp.admin.command.adminmlp")
                .then(new LiteralArgument("reload")
                        .executes((sender, args) -> {
                            // yaml files
                            INSTANCE.getRegisteredConfigs().values().forEach(ConfigPropertyClass::reload);

                            // json files
                            INSTANCE.getGUIConfigManager().reload();
                            INSTANCE.getLeaderboardManager().reload();
                            INSTANCE.getPetSkinShardConfigManager().reload();
                            INSTANCE.getPetSkinSocketConfigManager().reload();
                            INSTANCE.getPetSkinTierManager().reload(true);
                            INSTANCE.getPetSkinManager().reload();
                            INSTANCE.getPetImplConfigManager().reload();
                            INSTANCE.getPlanetSkillManager().reload();
                            INSTANCE.getPlanetConfigManager().reload(true);
                            INSTANCE.getPlanetOreGeneratorTypeManager().reload(true);
                            INSTANCE.getPlanetMemberSettingsConfigManager().reload(true);
                            INSTANCE.getPlanetSettingsConfigManager().reload(true);
                            INSTANCE.getCommandForwardsManager().reload(true);
                            INSTANCE.getSounds().reload(true);
                            INSTANCE.getKitConfigManager().reload();
                            INSTANCE.getPlanetSpawnerTypeManager().reload(true);
                            INSTANCE.getMomentumBoosterManager().reload(true);
                            INSTANCE.getMeteorTypeManager().reload(true);
                            INSTANCE.getMenuConfigManager().reload();

                            FakeItemStackHandler.reload();

                            sender.sendMessage(ColorUtils.color("<green>Configuration files reloaded successfully."));
                        })
                )
                .then(new LiteralArgument("info")
                        .executes((sender, args) -> {
                            sender.sendMessage(ColorUtils.color(
                                    "<yellow>Planets: " + INSTANCE.getPlanetManager().getKeys().size() + "<newline>" +
                                            "<yellow>Worlds loaded: " + Bukkit.getWorlds().size()
                            ));
                        })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("debuglevel"),
                        new EnumArgument<>(DebugLevel.class)
                                .executes((sender, args) -> {
                                            final DebugLevel level = args.getUnchecked(0);
                                            assert level != null;

                                            DEBUG_LOGGER.resetSourceLevels();
                                            DEBUG_LOGGER.setMinLevel(level);

                                            MLPToolkit.DEBUG_LOGGER.resetSourceLevels();
                                            MLPToolkit.DEBUG_LOGGER.setMinLevel(level);

                                            sender.sendMessage(ColorUtils.color(
                                                    "<green>Set global debug level to <yellow><level>",
                                                    Placeholder.parsed("level", level.name())
                                            ));
                                        }
                                )
                )
                .thenNestedWithUsage(
                        new LiteralArgument("debug"),
                        new EnumArgument<>(DebugSourceImpl.class),
                        new EnumArgument<>(DebugLevel.class)
                                .executes((sender, args) -> {
                                            final DebugSourceImpl source = args.getUnchecked(0);
                                            final DebugLevel level = args.getUnchecked(1);
                                            assert source != null && level != null;

                                            DEBUG_LOGGER.setSourceLevel(source, level);
                                            MLPToolkit.DEBUG_LOGGER.setSourceLevel(source, level);

                                            sender.sendMessage(ColorUtils.color(
                                                    "<green>Set debug level of <yellow><source> to <yellow><level>",
                                                    Placeholder.parsed("source", source.name()),
                                                    Placeholder.parsed("level", level.name())
                                            ));
                                        }
                                )
                )
                .then(new LiteralArgument("reconnect")
                        .executes((sender, args) -> {
                                    sender.sendMessage(ColorUtils.color("<yellow>Attempting to reconnect with proxy..."));
                                    INSTANCE.getServerStartupManager().informServerStartup(0);
                                }
                        )
                );
    }
}
