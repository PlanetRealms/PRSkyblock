package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteSentEvent;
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
@MLPRemoteListener(eventType = RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements Listener, EventSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID inviteRecipientId = invite.getRecipientId();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        final UUID inviteSenderId = invite.getSenderId();
        final String inviteSenderName = playerManager.getPlayerNameById(inviteSenderId);

        if (!event.getInstanceId().equals(MLPConfig.SERVER_ID.getValue())) {
            // if this server doesn't have the planet loaded, just notify the members of the planet on this server
            this.notifyOnlineMembers(remotePlanetData, inviteRecipientId, inviteSenderName, inviteRecipientName);
            return;
        }

        final Player recipient = Bukkit.getPlayer(inviteRecipientId);
        if (recipient != null && recipient.isOnline()) {
            recipient.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_RECEIVED.getValue(),
                    Placeholder.parsed("planet_owner", inviteSenderName),
                    Placeholder.parsed("sender", inviteRecipientName)
            ));
            sounds.get("planet-invite-received").play(recipient);
        }

        // add it to the cache in all remote servers so it's up to date
        planetInvitesManager.addToList(remotePlanetData.getPlanetId(), invite);
        planetInvitesManager.saveAction();

        this.notifyOnlineMembers(remotePlanetData, inviteRecipientId, inviteSenderName, inviteRecipientName);
    }

    private void notifyOnlineMembers(@NotNull RemotePlanetData remotePlanetData, @NotNull UUID senderId, @NotNull String senderName, @NotNull String recipientName) {
        final Set<UUID> members = remotePlanetData.getMembers(true);

        members.stream()
                .filter(uuid -> !senderId.equals(uuid)) // Exclude the sender
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("invited_player", recipientName)
                    ));
                    sounds.get("planet-invite-notify-members").play(member);
                });
    }
}