package com.planetrealms.skyblock.player.deferred_messages;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.MEMBER_PLANET_ID;
import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.PLANET_ID;
import static com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager.matchesCriteria;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerDeferredMessagesTest {

    private static DeferredMessage message(String type, Map<String, String> metadata) {
        return new DeferredMessage(
                new ObjectId(),
                UUID.randomUUID(),
                "test message",
                null,
                null,
                type,
                metadata
        );
    }

    @Test
    void planetMemberMessageMatchesOnlyItsMemberPlanetId() {
        final UUID oldPlanetId = UUID.randomUUID();
        final UUID newPlanetId = UUID.randomUUID();
        final DeferredMessage msg = message(
                "planet_bank_deposit",
                Map.of(
                        MEMBER_PLANET_ID, oldPlanetId.toString(),
                        "amount", "100"
                )
        );

        assertTrue(matchesCriteria(msg, null, Map.of(MEMBER_PLANET_ID, oldPlanetId.toString())));
        assertTrue(matchesCriteria(msg, "planet_bank_deposit", Map.of(MEMBER_PLANET_ID, oldPlanetId.toString())));
        assertFalse(matchesCriteria(msg, "planet_bank_withdraw", Map.of(MEMBER_PLANET_ID, oldPlanetId.toString())));
        assertFalse(matchesCriteria(msg, null, Map.of(MEMBER_PLANET_ID, newPlanetId.toString())));
    }

    @Test
    void nonMemberPlanetMessagesWithPlanetIdDoNotMatchMemberPlanetIdFilter() {
        final UUID planetId = UUID.randomUUID();
        final Map<String, String> memberFilter = Map.of(MEMBER_PLANET_ID, planetId.toString());

        final DeferredMessage invite = message("planet_invite", Map.of(PLANET_ID, planetId.toString()));
        final DeferredMessage kickedNotice = message("planet_kicked_member", Map.of(PLANET_ID, planetId.toString()));
        final DeferredMessage visitorBan = message("planet_visitor_ban_notification", Map.of(PLANET_ID, planetId.toString()));
        final DeferredMessage visitorUnban = message("planet_visitor_unban_notification", Map.of(PLANET_ID, planetId.toString()));

        for (DeferredMessage msg : new DeferredMessage[]{invite, kickedNotice, visitorBan, visitorUnban}) {
            assertFalse(matchesCriteria(msg, null, memberFilter), "Non-member message should not match member filter: " + msg.getType());
        }
    }

    @Test
    void personalMessagesDoNotMatchMemberPlanetIdFilter() {
        final UUID planetId = UUID.randomUUID();
        final Map<String, String> memberFilter = Map.of(MEMBER_PLANET_ID, planetId.toString());

        final DeferredMessage lostItem = message("player-lost-item-notify", Map.of());
        final DeferredMessage meteor = message("player_meteor_reward", Map.of("playerId", UUID.randomUUID().toString()));

        for (DeferredMessage msg : new DeferredMessage[]{lostItem, meteor}) {
            assertFalse(matchesCriteria(msg, null, memberFilter));
            assertTrue(matchesCriteria(msg, null, null));
        }
    }
}
