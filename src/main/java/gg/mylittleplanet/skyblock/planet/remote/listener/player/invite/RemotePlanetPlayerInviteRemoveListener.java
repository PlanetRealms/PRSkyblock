package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetDeInviteCmdExecutor.handleDeInvite;

@MLPRemoteListener(RemotePlanetPlayerInviteRemoveEvent.class)
public class RemotePlanetPlayerInviteRemoveListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteRemoveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteRemoveEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        final UUID inviteRecipientId = invite.getRecipientId();

        // FIXME this! will probably need a separate event or smth to load the invites again after removal
        final Player recipient = Bukkit.getPlayer(inviteRecipientId);
        if (recipient != null) {
            // load the invites for the recipient on this server again to reflect the removal of the invite
            planetInvitesManager.loadInvitesForRecipient(inviteRecipientId);
        }

        // if the planet is loaded on this server, handle the invite removal here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleDeInvite(planetData, invite);
    }
}