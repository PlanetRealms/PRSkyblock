package gg.mylittleplanet.skyblock.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.leaderboard.hologram.PlanetLeaderboardHologram;
import gg.mylittleplanet.skyblock.player.leaderboard.hologram.PlayerHologramData;
import gg.mylittleplanet.skyblock.player.leaderboard.hologram.PlayerLeaderboardHologram;
import gg.mylittleplanet.toolkit.command.arg.EnumArgument;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminHologramCommand extends CommandAPICommand {

    public AdminHologramCommand() {
        super("adminhologram");

        this.withPermission("mlp.admin.command.hologram")
                .withSubcommand(new CommandAPICommand("create")
                        .withSubcommand(new CommandAPICommand("planet")
                                .executesPlayer((sender, args) -> {
                                    final Location location = sender.getLocation().clone();
                                    final PlanetLeaderboardHologram hologram = new PlanetLeaderboardHologram(location);

                                    for (Player player : Bukkit.getOnlinePlayers())
                                        hologram.show(player);

                                    INSTANCE.getPlanetLeaderboardHologramManager().add(location, hologram);
                                    sender.sendMessage(ColorUtils.color("<green>Hologram created!"));
                                }))
                        .withSubcommand(new CommandAPICommand("player")
                                .withArguments(new EnumArgument<>(MLPEconomyType.class))
                                .executesPlayer((sender, args) -> {
                                    final Location location = sender.getLocation().clone();
                                    final MLPEconomyType economyType = args.getUnchecked(0);

                                    final PlayerHologramData data = new PlayerHologramData(location, economyType);
                                    final PlayerLeaderboardHologram hologram = new PlayerLeaderboardHologram(data);

                                    for (Player player : Bukkit.getOnlinePlayers())
                                        hologram.show(player);

                                    INSTANCE.getPlayerLeaderboardHologramManager().add(data, hologram);
                                    sender.sendMessage(ColorUtils.color("<green>Hologram created!"));
                                }))
                );
    }
}