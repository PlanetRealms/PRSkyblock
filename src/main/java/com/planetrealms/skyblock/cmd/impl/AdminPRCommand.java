package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.item.fake.FakeItemStackHandler;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.command.arg.EnumArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminPRCommand extends PaperUsageCommandTree {


    public AdminPRCommand() {
        super("adminpr");

        this.withPermission("pr.admin.command.adminpr")
                .then(new LiteralArgument("reload")
                        .executes((sender, _) -> {
                            DEBUG_LOGGER.setUnexpectedErrorMessage(PRMessages.UNEXPECTED_ERROR.get());

                            // yaml files
                            INSTANCE.getRegisteredConfigs().values().forEach(ConfigPropertyClass::reload);

                            // json files
                            INSTANCE.getGUIConfigManager().reload();
                            INSTANCE.getPetSkinShardConfigManager().reload();
                            INSTANCE.getPetSkinSocketConfigManager().reload();
                            INSTANCE.getPetSkinTierManager().reload(true);
                            INSTANCE.getPetSkinManager().reload();
                            INSTANCE.getGlowColorConfigManager().reload();
                            INSTANCE.getGlowAnimationConfigManager().reload();
                            INSTANCE.getPetImplConfigManager().reload();
                            INSTANCE.getPlanetSkillManager().reload();
                            INSTANCE.getPlanetConfigManager().reload(true);
                            INSTANCE.getPlanetOreGeneratorTypeManager().reload();
                            INSTANCE.getPlanetMemberSettingsConfigManager().reload(true);
                            INSTANCE.getPlanetSettingsConfigManager().reload(true);
                            INSTANCE.getCommandForwardsManager().reload(true);
                            INSTANCE.getSounds().reload(true);
                            INSTANCE.getKitConfigManager().reload(true);
                            INSTANCE.getPlanetSpawnerTypeManager().reload();
                            INSTANCE.getMomentumBoosterManager().reload(true);
                            INSTANCE.getMeteorTypeManager().reload(true);
                            INSTANCE.getMenuConfigManager().reload();

                            FakeItemStackHandler.reload();

                            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
                                INSTANCE.getLeaderboardManager().reload();

                                sender.sendMessage(ColorUtils.color("<green>Configuration files reloaded."));
                            }));
                        })
                )
                .then(new LiteralArgument("info")
                        .executes((sender, _) -> {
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

                                            PRToolkit.DEBUG_LOGGER.resetSourceLevels();
                                            PRToolkit.DEBUG_LOGGER.setMinLevel(level);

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
                                            PRToolkit.DEBUG_LOGGER.setSourceLevel(source, level);

                                            sender.sendMessage(ColorUtils.color(
                                                    "<green>Set debug level of <yellow><source> to <yellow><level>",
                                                    Placeholder.parsed("source", source.name()),
                                                    Placeholder.parsed("level", level.name())
                                            ));
                                        }
                                )
                )
                .then(new LiteralArgument("reconnect")
                        .executes((sender, _) -> {
                                    sender.sendMessage(ColorUtils.color("<yellow>Attempting to reconnect with proxy..."));
                                    INSTANCE.getServerStartupManager().informServerStartup();
                                }
                        )
                );
    }
}
