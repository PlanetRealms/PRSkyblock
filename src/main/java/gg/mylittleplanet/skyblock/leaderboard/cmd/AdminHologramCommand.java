package gg.mylittleplanet.skyblock.leaderboard.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologram;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologramData;
import gg.mylittleplanet.toolkit.command.arg.EnumArgument;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Location;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminHologramCommand extends CommandAPICommand {

    public AdminHologramCommand() {
        super("adminhologram");

        this.withPermission("mlp.admin.command.adminhologram")
                .withSubcommand(new CommandAPICommand("create")
                        .withArguments(new EnumArgument<>(LeaderboardType.class))
                        .executesPlayer((sender, args) -> {
                            final Location location = sender.getLocation().clone();
                            final LeaderboardType leaderboardType = args.getUnchecked(0);

                            final LeaderboardHologramData data = new LeaderboardHologramData(LocationData.fromBukkitLocation(location), leaderboardType);
                            final LeaderboardHologram hologram = new LeaderboardHologram(data);

                            INSTANCE.getLeaderboardHologramManager().add(data, hologram);
                            sender.sendMessage(ColorUtils.color("<green>Hologram created!"));
                        }));
    }
}