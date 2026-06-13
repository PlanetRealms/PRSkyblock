package com.planetrealms.skyblock.planet.remote.event.player.invite;

import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;


/**
 * Event triggered when an {@link PlanetInvitesManager} on a remote planet has a modification made.
 * Meaning either a new invite was adder or an invite was removed from the manager. This is used to sync
 * the invites on remote servers which need it (servers which have the recipient or sender of the invite online).
 */
@Getter
public class RemotePlanetInviteModificationEvent extends RemotePlayerEvent {
    private final @NotNull PlanetInvite invite;
    private final @NotNull ModificationType modificationType;

    public RemotePlanetInviteModificationEvent(@NotNull UUID playerId,
                                               @NotNull PlanetInvite invite,
                                               @NotNull ModificationType modificationType) {
        super(playerId);
        this.invite = invite;
        this.modificationType = modificationType;
    }

    public enum ModificationType {
        ADDITION,
        REMOVAL
    }
}
