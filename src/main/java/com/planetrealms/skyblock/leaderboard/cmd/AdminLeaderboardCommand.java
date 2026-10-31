package com.planetrealms.skyblock.leaderboard.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.leaderboard.cmd.arg.LeaderboardHologramArgument;
import com.planetrealms.skyblock.leaderboard.cmd.arg.LeaderboardHologramConfigArgument;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologram;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramData;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
@NotNullByDefault
public class AdminLeaderboardCommand extends PaperUsageCommandTree {
    private final LeaderboardHologramManager leaderboardHologramManager = INSTANCE.getLeaderboardHologramManager();

    public AdminLeaderboardCommand() {
        super("adminleaderboard");

        this.withPermission("pr.admin.command.adminleaderboard")
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("create"),
                        new StringArgument("id"),
                        new LeaderboardHologramConfigArgument()
                                .executesPlayer((sender, args) -> {
                                    final String id = args.getUnchecked(0);
                                    final LeaderboardHologramConfig config = args.getUnchecked(1);
                                    if (!id.matches("[a-zA-Z0-9_-]{1,48}")) {
                                        sender.sendMessage(ColorUtils.color("<red>IDs must contain 1-48 letters, digits, underscores or hyphens."));
                                        return;
                                    }
                                    if (this.leaderboardHologramManager.has(id.toLowerCase(Locale.ROOT))) {
                                        sender.sendMessage(ColorUtils.color("<red>A hologram with the ID " + id + " already exists."));
                                        return;
                                    }

                                    final LeaderboardHologramData data = new LeaderboardHologramData(
                                            id,
                                            LocationDataParser.fromBukkitLocation(sender.getLocation().clone()),
                                            config.id()
                                    );
                                    if (this.leaderboardHologramManager.add(id.toLowerCase(Locale.ROOT), new LeaderboardHologram(data, config))) {
                                        this.leaderboardHologramManager.saveAction();
                                        sender.sendMessage(ColorUtils.color("<green>Created hologram <yellow>" + id + "<green> (" + config.id() + ")."));
                                    } else
                                        sender.sendMessage(ColorUtils.color("<red>Could not create the hologram. The leaderboard may not be loaded yet."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("list")
                                .executes((sender, args) -> {
                                    this.listHolograms(sender);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("remove"),
                        new LeaderboardHologramArgument()
                                .executes((sender, args) -> {
                                    final LeaderboardHologram hologram = args.getUnchecked(0);
                                    final String id = hologram.getHologramData().id();
                                    this.leaderboardHologramManager.remove(id.toLowerCase(Locale.ROOT));
                                    sender.sendMessage(ColorUtils.color("<green>Removed hologram <yellow>" + id + "<green>."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("tp"),
                        new LeaderboardHologramArgument()
                                .executesPlayer((sender, args) -> {
                                    final LeaderboardHologram hologram = args.getUnchecked(0);
                                    final String id = hologram.getHologramData().id();
                                    final Location location = LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData());
                                    if (location.getWorld() == null) {
                                        sender.sendMessage(ColorUtils.color("<red>The hologram world is not loaded."));
                                        return;
                                    }
                                    sender.teleport(location);
                                    sender.sendMessage(ColorUtils.color("<green>Teleported to hologram <yellow>" + id + "<green>."));
                                })
                );
    }

    private void listHolograms(CommandSender sender) {
        final List<LeaderboardHologram> holograms = this.leaderboardHologramManager.getValues().stream()
                .sorted(Comparator.comparing(hologram -> hologram.getHologramData().id(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        if (holograms.isEmpty()) {
            sender.sendMessage(ColorUtils.color("<gray>No leaderboard holograms have been created."));
            return;
        }

        sender.sendMessage(ColorUtils.color(
                "<gold>Leaderboard holograms <gray>(<count>)",
                Placeholder.unparsed("count", String.valueOf(holograms.size()))
        ));

        for (LeaderboardHologram hologram : holograms) {
            final LeaderboardHologramData data = hologram.getHologramData();
            final Location location = LocationDataParser.toBukkitLocation(data.locationData());
            final String world = location.getWorld() == null ? "unknown" : location.getWorld().getName();
            final String coords = location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ();

            sender.sendMessage(ColorUtils.color(
                    "<yellow><id> <gray>(<type>) <dark_gray>- <white><world> <gray>(<coords>) "
                            + "<remove><red>[Remove]</red></remove> <teleport><aqua>[TP]</aqua></teleport>",
                    Placeholder.unparsed("id", data.id()),
                    Placeholder.unparsed("type", data.configId()),
                    Placeholder.unparsed("world", world),
                    Placeholder.unparsed("coords", coords),
                    Placeholder.styling(
                            "remove",
                            ClickEvent.suggestCommand("/adminleaderboard hologram remove " + data.id()),
                            HoverEvent.showText(ColorUtils.color(
                                    "<gray>Suggest removal of <id>",
                                    Placeholder.unparsed("id", data.id())
                            ))
                    ),
                    Placeholder.styling(
                            "teleport",
                            ClickEvent.suggestCommand("/adminleaderboard hologram tp " + data.id()),
                            HoverEvent.showText(ColorUtils.color(
                                    "<gray>Suggest teleport to <world> at <coords>",
                                    Placeholder.unparsed("world", world),
                                    Placeholder.unparsed("coords", coords)
                            ))
                    )
            ));
        }
    }

}
