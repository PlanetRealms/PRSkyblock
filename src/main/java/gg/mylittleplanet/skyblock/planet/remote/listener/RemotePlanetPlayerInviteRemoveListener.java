package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutInviteRemove;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifySenderAboutInviteRemove;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerInviteRemoveEvent.class)
public class RemotePlanetPlayerInviteRemoveListener implements Listener, EventSubscriber<RemotePlanetPlayerInviteRemoveEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteRemoveEvent event) {
        final PlanetInvite invite = event.getInvite();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID inviteRecipientId = invite.getRecipientId();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = remotePlanetData.getPlanetId();

        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            // if this server doesn't have the planet loaded, just notify the members of the planet on this server
            final Set<UUID> members = remotePlanetData.getMembers(true);
            notifyMembersAboutInviteRemove(
                    members,
                    inviteSenderId,
                    inviteRecipientName
            );
            return;
        }

        if (!planetInvitesManager.removeFromList(planetId, inviteRecipientId)) {
            final Player sender = Bukkit.getPlayer(inviteSenderId);
            if (sender != null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                        Placeholder.parsed("player", inviteRecipientName)
                ));
                sounds.get("planet-invite-not-found").play(sender);
            }
            return;
        }

        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        notifyMembersAboutInviteRemove(
                remotePlanetData.getMembers(true),
                inviteSenderId,
                inviteRecipientName
        );
    }
}