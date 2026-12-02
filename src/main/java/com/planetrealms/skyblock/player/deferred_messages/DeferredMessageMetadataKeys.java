package com.planetrealms.skyblock.player.deferred_messages;

import lombok.experimental.UtilityClass;

/**
 * Shared metadata keys used to tag and filter {@link DeferredMessage} entries.
 */
@UtilityClass
public class DeferredMessageMetadataKeys {
    /**
     * Present only on deferred messages scoped to members of a specific planet.
     * Cleared automatically when a player leaves, is kicked from, or switches planets,
     * or when the planet is purged.
     */
    public static final String MEMBER_PLANET_ID = "memberPlanetId";

    /**
     * Planet reference for non-member deferred messages (e.g. invites, kick notices,
     * visitor bans/unbans) that should survive planet membership changes.
     */
    public static final String PLANET_ID = "planetId";

    public static final String VISITOR_ID = "visitorId";

    public static final String INVITED_PLAYER_ID = "invitedPlayerId";
}
