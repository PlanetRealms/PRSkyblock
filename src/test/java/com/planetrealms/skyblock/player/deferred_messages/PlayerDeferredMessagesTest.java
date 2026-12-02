package com.planetrealms.skyblock.player.deferred_messages;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.INVITED_PLAYER_ID;
import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.MEMBER_PLANET_ID;
import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.PLANET_ID;
import static com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys.VISITOR_ID;
import static com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager.computeRemainingRecipients;
import static com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager.matchesCriteria;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void inviteMemberNotificationMatchesByPlanetAndInvitedPlayer() {
        final UUID planetId = UUID.randomUUID();
        final UUID otherPlanetId = UUID.randomUUID();
        final UUID invitedPlayerId = UUID.randomUUID();
        final UUID otherInvitedPlayerId = UUID.randomUUID();

        final DeferredMessage memberInvite = message(
                "planet_invite_notify_members",
                Map.of(
                        MEMBER_PLANET_ID, planetId.toString(),
                        INVITED_PLAYER_ID, invitedPlayerId.toString()
                )
        );
        final DeferredMessage recipientInvite = message(
                "planet_invite",
                Map.of(PLANET_ID, planetId.toString())
        );

        final Map<String, String> exactFilter = Map.of(
                MEMBER_PLANET_ID, planetId.toString(),
                INVITED_PLAYER_ID, invitedPlayerId.toString()
        );

        assertTrue(matchesCriteria(memberInvite, "planet_invite_notify_members", exactFilter));
        assertTrue(matchesCriteria(memberInvite, null, Map.of(MEMBER_PLANET_ID, planetId.toString())));
        assertFalse(matchesCriteria(memberInvite, "planet_deinvite", exactFilter));
        assertFalse(matchesCriteria(memberInvite, "planet_invite_notify_members", Map.of(
                MEMBER_PLANET_ID, planetId.toString(),
                INVITED_PLAYER_ID, otherInvitedPlayerId.toString()
        )));
        assertFalse(matchesCriteria(memberInvite, "planet_invite_notify_members", Map.of(
                MEMBER_PLANET_ID, otherPlanetId.toString(),
                INVITED_PLAYER_ID, invitedPlayerId.toString()
        )));
        assertFalse(matchesCriteria(recipientInvite, null, exactFilter));
    }

    @Test
    void visitorBanMemberNotificationMatchesByPlanetAndVisitor() {
        final UUID planetId = UUID.randomUUID();
        final UUID visitorId = UUID.randomUUID();
        final UUID otherVisitorId = UUID.randomUUID();

        final DeferredMessage memberBan = message(
                "planet_visitor_ban_notify_members",
                Map.of(
                        MEMBER_PLANET_ID, planetId.toString(),
                        VISITOR_ID, visitorId.toString()
                )
        );
        final DeferredMessage visitorBan = message(
                "planet_visitor_ban_notification",
                Map.of(
                        PLANET_ID, planetId.toString(),
                        VISITOR_ID, visitorId.toString()
                )
        );

        final Map<String, String> memberFilter = Map.of(
                MEMBER_PLANET_ID, planetId.toString(),
                VISITOR_ID, visitorId.toString()
        );

        assertTrue(matchesCriteria(memberBan, "planet_visitor_ban_notify_members", memberFilter));
        assertTrue(matchesCriteria(memberBan, null, Map.of(MEMBER_PLANET_ID, planetId.toString())));
        assertFalse(matchesCriteria(memberBan, "planet_visitor_unban_notify_members", memberFilter));
        assertFalse(matchesCriteria(memberBan, "planet_visitor_ban_notify_members", Map.of(
                MEMBER_PLANET_ID, planetId.toString(),
                VISITOR_ID, otherVisitorId.toString()
        )));
        assertFalse(matchesCriteria(visitorBan, null, memberFilter));
    }

    @Test
    void computeRemainingRecipientsExcludesOnlyCancelledMembers() {
        final UUID memberWhoNeverSawOriginal = UUID.randomUUID();
        final UUID memberWhoAlreadyKnew = UUID.randomUUID();
        final UUID formerOrOnlineMember = UUID.randomUUID();

        final Set<UUID> remaining = computeRemainingRecipients(
                Set.of(memberWhoNeverSawOriginal, memberWhoAlreadyKnew),
                Set.of(memberWhoNeverSawOriginal, formerOrOnlineMember)
        );

        assertEquals(Set.of(memberWhoAlreadyKnew), remaining);
    }
}
