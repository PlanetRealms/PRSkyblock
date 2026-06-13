package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetInviteListCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final Set<PlanetInvite> pendingInvites = PLANET_INVITES_MANAGER.getInvitesForSender(planetId);

            if (pendingInvites.isEmpty()) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLANET_INVITE_LIST_EMPTY.get()
                ));
                SOUNDS.get("planet-invite-list-empty").play(sender);
                return;
            }

            SOUNDS.get("planet-invite-list").play(sender);

            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_INVITE_LIST.get(),
                    Placeholder.parsed("count", pendingInvites.size() + ""),
                    Placeholder.component("invite_list", this.getInviteListEntries(pendingInvites))
            ));
        }));
    }

    private Component getInviteListEntries(@NotNull Collection<@NotNull PlanetInvite> invites) {
        final List<Component> inviteComponents = new ArrayList<>();
        final String entryTemplate = PRMessages.PLANET_INVITE_LIST_ENTRY.get();

        for (PlanetInvite invite : invites) {
            final String recipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(invite.getRecipientId());

            inviteComponents.add(ColorUtils.color(
                    entryTemplate,
                    Placeholder.parsed("player", recipientName)
            ));
        }

        return Component.join(JoinConfiguration.newlines(), inviteComponents);
    }
}