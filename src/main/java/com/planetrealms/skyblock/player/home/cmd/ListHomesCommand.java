package com.planetrealms.skyblock.player.home.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class ListHomesCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public ListHomesCommand() {
        super("listhomes");

        this.executesPlayer((sender, args) -> {
            final UUID playerId = sender.getUniqueId();
            final PRPlayer player = playerManager.getFromCache(playerId);

            final Set<PlayerHome> homes = player.getHomes();

            if (homes.isEmpty()) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLAYER_NO_HOMES.get()
                ));
                sounds.get("player-no-homes").play(sender);
                return;
            }

            sounds.get("player-home-list").play(sender);
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_HOME_LIST.get(),
                    Placeholder.component("homes_list", getHomeListEntries(homes))
            ));
        });
    }

    public static Component getHomeListEntries(@NotNull Collection<@NotNull PlayerHome> homes) {
        final List<Component> homesComponents = new ArrayList<>();
        final String codeEntry = PRMessages.PLAYER_HOME_LIST_ENTRY.get();

        for (PlayerHome home : homes) {
            final LocationData locData = home.getLocationData();
            homesComponents.add(ColorUtils.color(
                    codeEntry,
                    Placeholder.parsed("home_name", home.getName()),
                    Placeholder.parsed("x", String.valueOf(locData.x())),
                    Placeholder.parsed("y", String.valueOf(locData.y())),
                    Placeholder.parsed("z", String.valueOf(locData.z()))
            ));
        }

        return Component.join(JoinConfiguration.newlines(), homesComponents);
    }
}
