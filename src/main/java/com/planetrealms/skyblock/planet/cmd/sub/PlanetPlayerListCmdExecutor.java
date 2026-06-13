package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetPlayerListCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-playerlist"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-playerlist", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_playerlist_cmd",
                    sender,
                    planetId,
                    planetInstance -> this.printList(RemotePlanetData.of(planetInstance), sender),
                    (server, remotePlanetData) -> this.printList(remotePlanetData, sender),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-playerlist", 3000),
                    true
            );
        }));
    }

    private void printList(RemotePlanetData planetData, Player sender) {
        final UUID planetId = planetData.getPlanetId();
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        final boolean ownerOnline = PLAYER_MANAGER.isOnline(planetId);
        final Component ownerEntry = ColorUtils.color(
                ownerOnline
                        ? PRMessages.PLANET_PLAYERLIST_OWNER_ONLINE_ENTRY.get()
                        : PRMessages.PLANET_PLAYERLIST_OWNER_OFFLINE_ENTRY.get(),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );

        // Members
        final Set<UUID> members = planetData.getMembersUUIDs(false);
        Component membersEntries;
        if (members.isEmpty()) {
            membersEntries = Component.empty();
        } else {
            final List<Component> memberList = members.stream()
                    .map(m -> {
                        final String memberName = PLAYER_MANAGER.getPlayerNameByIdSafe(m);
                        final boolean memberOnline = PLAYER_MANAGER.isOnline(m);
                        return ColorUtils.color(
                                memberOnline
                                        ? PRMessages.PLANET_PLAYERLIST_MEMBER_ONLINE_ENTRY.get()
                                        : PRMessages.PLANET_PLAYERLIST_MEMBER_OFFLINE_ENTRY.get(),
                                Placeholder.parsed("planet_member", memberName)
                        );
                    })
                    .toList();
            membersEntries = Component.join(JoinConfiguration.newlines(), memberList);
        }

        // Visitors
        final Set<UUID> visitors = planetData.getVisitorsUUIDs();
        Component visitorsEntries;
        if (visitors.isEmpty()) {
            visitorsEntries = Component.empty();
        } else {
            final List<Component> visitorList = visitors.stream()
                    .map(v -> {
                        final String visitorName = PLAYER_MANAGER.getPlayerNameByIdSafe(v);
                        return ColorUtils.color(
                                PRMessages.PLANET_PLAYERLIST_VISITOR_ENTRY.get(),
                                Placeholder.parsed("planet_visitor", visitorName)
                        );
                    })
                    .collect(Collectors.toList());
            visitorsEntries = Component.join(JoinConfiguration.newlines(), visitorList);
        }

        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_PLAYERLIST.get(),
                Placeholder.component("owner_entry", ownerEntry),
                Placeholder.parsed("members_count", String.valueOf(members.size())),
                Placeholder.parsed("max_members_count", String.valueOf(planetData.getUpgrades().getMemberLimit())),
                Placeholder.component("members_list_entries", membersEntries),
                Placeholder.parsed("visitors_count", String.valueOf(visitors.size())),
                Placeholder.parsed("max_visitors_count", String.valueOf(planetData.getPlanetConfig().visitorLimit())),
                Placeholder.component("visitors_list_entries", visitorsEntries)
        ));
    }
}
