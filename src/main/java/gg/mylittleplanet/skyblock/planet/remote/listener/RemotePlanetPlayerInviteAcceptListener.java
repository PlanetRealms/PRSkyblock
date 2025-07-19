package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteAcceptEvent;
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

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerInviteAcceptEvent.class)
public class RemotePlanetPlayerInviteAcceptListener implements Listener, EventSubscriber<RemotePlanetPlayerInviteAcceptEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteAcceptEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID inviteRecipientId = invite.getRecipientId();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        final UUID inviteSenderId = invite.getSenderId();
        final String inviteSenderName = playerManager.getPlayerNameById(inviteSenderId);

        final Player recipient = Bukkit.getPlayer(inviteRecipientId);
        if (recipient != null && recipient.isOnline()) {
            recipient.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_RECEIVED.getValue(),
                    Placeholder.parsed("planet_owner", inviteSenderName),
                    Placeholder.parsed("sender", inviteRecipientName)
            ));
            sounds.get("planet-invite-received").play(recipient);
        }

        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();

        // add it to the cache in all remote servers so it's up to date
        planetInvitesManager.addToList(remotePlanetData.getPlanetId(), invite);

        final Set<UUID> members = remotePlanetData.getMembers(true);

        members.stream()
                .filter(uuid -> !playerId.equals(uuid))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", inviteSenderName),
                            Placeholder.parsed("invited_player", inviteRecipientName)
                    ));
                    sounds.get("planet-invite-notify-members").play(member);
                });
    }
}