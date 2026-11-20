package com.planetrealms.skyblock.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;

public class PRMessages extends ConfigPropertyClass {

    public PRMessages() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "messages.yml")));
    }

    public static final ConfigProperty<String> ACTION_RATE_LIMIT = new ConfigProperty<>("action-rate-limit");
    public static final ConfigProperty<String> UNEXPECTED_ERROR = new ConfigProperty<>("unexpected-error");
    public static final ConfigProperty<String> POSITIVE_NUMBER = new ConfigProperty<>("positive-number");
    public static final ConfigProperty<String> NOT_VALID_NUMBER = new ConfigProperty<>("not-valid-number");
    public static final ConfigProperty<String> COMMAND_INCORRECT_USAGE = new ConfigProperty<>("command-incorrect-usage");
    public static final ConfigProperty<String> PLAYER_WALKSPEED_SET = new ConfigProperty<>("player-walkspeed-set");
    public static final ConfigProperty<String> PLAYER_WALKSPEED_SET_SENDER = new ConfigProperty<>("player-walkspeed-set-sender");
    public static final ConfigProperty<String> PLAYER_WALKSPEED_SET_RECIPIENT = new ConfigProperty<>("player-walkspeed-set-recipient");
    public static final ConfigProperty<String> PLAYER_FLYSPEED_SET = new ConfigProperty<>("player-flyspeed-set");
    public static final ConfigProperty<String> PLAYER_FLYSPEED_SET_SENDER = new ConfigProperty<>("player-flyspeed-set-sender");
    public static final ConfigProperty<String> PLAYER_FLYSPEED_SET_RECIPIENT = new ConfigProperty<>("player-flyspeed-set-recipient");
    public static final ConfigProperty<String> PLAYER_FLY_ON = new ConfigProperty<>("player-fly-on");
    public static final ConfigProperty<String> PLAYER_FLY_OFF = new ConfigProperty<>("player-fly-off");
    public static final ConfigProperty<String> PLAYER_FLY_ON_SENDER = new ConfigProperty<>("player-fly-on-sender");
    public static final ConfigProperty<String> PLAYER_FLY_OFF_SENDER = new ConfigProperty<>("player-fly-off-sender");
    public static final ConfigProperty<String> PLAYER_FLY_ON_RECIPIENT = new ConfigProperty<>("player-fly-on-recipient");
    public static final ConfigProperty<String> PLAYER_FLY_OFF_RECIPIENT = new ConfigProperty<>("player-fly-off-recipient");
    public static final ConfigProperty<String> PLAYER_CLEARINVENTORY = new ConfigProperty<>("player-clearinventory");
    public static final ConfigProperty<String> PLAYER_CLEARINVENTORY_SENDER = new ConfigProperty<>("player-clearinventory-sender");
    public static final ConfigProperty<String> PLAYER_CLEARINVENTORY_RECIPIENT = new ConfigProperty<>("player-clearinventory-recipient");
    public static final ConfigProperty<String> PLAYER_HEAL = new ConfigProperty<>("player-heal");
    public static final ConfigProperty<String> PLAYER_HEAL_SENDER = new ConfigProperty<>("player-heal-sender");
    public static final ConfigProperty<String> PLAYER_HEAL_RECIPIENT = new ConfigProperty<>("player-heal-recipient");
    public static final ConfigProperty<String> PLAYER_FEED = new ConfigProperty<>("player-feed");
    public static final ConfigProperty<String> PLAYER_FEED_SENDER = new ConfigProperty<>("player-feed-sender");
    public static final ConfigProperty<String> PLAYER_FEED_RECIPIENT = new ConfigProperty<>("player-feed-recipient");
    public static final ConfigProperty<String> PLAYER_GAMEMODE_SET = new ConfigProperty<>("player-gamemode-set");
    public static final ConfigProperty<String> PLAYER_GAMEMODE_SET_SENDER = new ConfigProperty<>("player-gamemode-set-sender");
    public static final ConfigProperty<String> PLAYER_GAMEMODE_SET_RECIPIENT = new ConfigProperty<>("player-gamemode-set-recipient");
    public static final ConfigProperty<String> PLAYER_REPAIR_HAND_NO_ITEM = new ConfigProperty<>("player-repair-hand-no-item");
    public static final ConfigProperty<String> PLAYER_REPAIR_HAND_TARGET_NO_ITEM = new ConfigProperty<>("player-repair-hand-target-no-item");
    public static final ConfigProperty<String> PLAYER_REPAIR_HAND_NO_DURABILITY = new ConfigProperty<>("player-repair-hand-no-durability");
    public static final ConfigProperty<String> PLAYER_REPAIR_HAND_TARGET_NO_DURABILITY = new ConfigProperty<>("player-repair-hand-target-no-durability");
    public static final ConfigProperty<String> PLAYER_REPAIR_RECIPIENT = new ConfigProperty<>("player-repair-recipient");
    public static final ConfigProperty<String> PLAYER_REPAIR_SENDER = new ConfigProperty<>("player-repair-sender");
    public static final ConfigProperty<String> PLAYER_REPAIR = new ConfigProperty<>("player-repair");
    public static final ConfigProperty<String> PLAYER_TPOFFLINE_NO_LOCATION = new ConfigProperty<>("player-tpoffline-no-location");
    public static final ConfigProperty<String> PLAYER_TPOFFLINE_SENDER = new ConfigProperty<>("player-tpoffline-sender");
    public static final ConfigProperty<String> PLAYER_TPOFFLINE_ONLINE = new ConfigProperty<>("player-tpoffline-online");

    public static final ConfigProperty<String> PLAYER_SPAWN_TP_COUNTDOWN = new ConfigProperty<>("player-spawn-tp-countdown");
    public static final ConfigProperty<String> PLAYER_SPAWN_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("player-spawn-tp-countdown-cancelled");
    public static final ConfigProperty<String> PLAYER_SPAWN_TP = new ConfigProperty<>("player-spawn-tp");
    public static final ConfigProperty<String> SPAWN_SET = new ConfigProperty<>("spawn-set");

    public static final ConfigProperty<String> UNKNOWN_PLANET = new ConfigProperty<>("unknown-planet");
    public static final ConfigProperty<String> PLANET_LOADED_BY_OTHER_SERVER = new ConfigProperty<>("planet-loaded-by-other-server");
    public static final ConfigProperty<String> PLANET_NOT_CREATED = new ConfigProperty<>("planet-not-created");
    public static final ConfigProperty<String> PLANET_CREATION_SUCCESS = new ConfigProperty<>("planet-creation-success");
    public static final ConfigProperty<String> PLANET_TEMPLATE_NOT_FOUND = new ConfigProperty<>("planet-template-not-found");
    public static final ConfigProperty<String> PLANET_ALREADY_EXISTS = new ConfigProperty<>("planet-already-exists");
    public static final ConfigProperty<String> PLANET_NOT_YOUR_PLANET = new ConfigProperty<>("planet-not-your-planet");
    public static final ConfigProperty<String> NOT_ON_PLANET = new ConfigProperty<>("not-on-planet");

    public static final ConfigProperty<String> PLANET_HOME_SET_INVALID_LOC = new ConfigProperty<>("planet-home-set-invalid-loc");
    public static final ConfigProperty<String> PLANET_HOME_SET = new ConfigProperty<>("planet-home-set");
    public static final ConfigProperty<String> PLANET_HOME_SET_NOTIFY_MEMBERS = new ConfigProperty<>("planet-home-set-notify-members");
    public static final ConfigProperty<String> PLANET_HOME_TP_COUNTDOWN = new ConfigProperty<>("planet-home-tp-countdown");
    public static final ConfigProperty<String> PLANET_HOME_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("planet-home-tp-countdown-cancelled");

    public static final ConfigProperty<String> PLANET_WARP_USE = new ConfigProperty<>("planet-warp-use");
    public static final ConfigProperty<String> PLANET_WARP_USE_NOTIFY_MEMBERS = new ConfigProperty<>("planet-warp-use-notify-members");
    public static final ConfigProperty<String> PLAYER_PLANET_NOT_FOUND = new ConfigProperty<>("player-planet-not-found");
    public static final ConfigProperty<String> PLANET_WARP_NOT_PUBLIC = new ConfigProperty<>("planet-warp-not-public");
    public static final ConfigProperty<String> PLANET_WARP_TP_COUNTDOWN = new ConfigProperty<>("planet-warp-tp-countdown");
    public static final ConfigProperty<String> PLANET_WARP_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("planet-warp-tp-countdown-cancelled");

    public static final ConfigProperty<String> PLANET_INVITE_ALREADY_MEMBER = new ConfigProperty<>("planet-invite-already-member");
    public static final ConfigProperty<String> PLANET_INVITE_ALREADY_INVITED = new ConfigProperty<>("planet-invite-already-invited");
    public static final ConfigProperty<String> PLANET_INVITE_SUCCESS = new ConfigProperty<>("planet-invite-success");
    public static final ConfigProperty<String> PLANET_INVITE_RECEIVED = new ConfigProperty<>("planet-invite-received");
    public static final ConfigProperty<String> PLANET_RECEIVED_INVITE_NOT_FOUND = new ConfigProperty<>("planet-received-invite-not-found");
    public static final ConfigProperty<String> PLANET_SENT_INVITE_NOT_FOUND = new ConfigProperty<>("planet-sent-invite-not-found");
    public static final ConfigProperty<String> PLANET_INVITE_OWNER = new ConfigProperty<>("planet-invite-owner");
    public static final ConfigProperty<String> PLANET_INVITE_NOTIFY_MEMBERS = new ConfigProperty<>("planet-invite-notify-members");
    public static final ConfigProperty<String> PLANET_INVITE_MEMBER_LIMIT = new ConfigProperty<>("planet-invite-member-limit");
    public static final ConfigProperty<String> PLANET_INVITE_TOO_MANY_PENDING = new ConfigProperty<>("planet-invite-too-many-pending");
    public static final ConfigProperty<String> PLANET_INVITE_LIST = new ConfigProperty<>("planet-invite-list");
    public static final ConfigProperty<String> PLANET_INVITE_LIST_ENTRY = new ConfigProperty<>("planet-invite-list-entry");
    public static final ConfigProperty<String> PLANET_INVITE_LIST_EMPTY = new ConfigProperty<>("planet-invite-list-empty");
    public static final ConfigProperty<String> PLANET_DEINVITE_SUCCESS = new ConfigProperty<>("planet-deinvite-success");
    public static final ConfigProperty<String> PLANET_DEINVITE_NOTIFY_MEMBERS = new ConfigProperty<>("planet-deinvite-notify-members");

    public static final ConfigProperty<String> PLANET_JOIN_KICK_OWN_MEMBERS = new ConfigProperty<>("planet-join-kick-own-members");
    public static final ConfigProperty<String> PLANET_JOIN_SUCCESS = new ConfigProperty<>("planet-join-success");
    public static final ConfigProperty<String> PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS = new ConfigProperty<>("planet-join-success-notify-members");
    public static final ConfigProperty<String> PLANET_JOIN_ALREADY_MEMBER = new ConfigProperty<>("planet-join-already-member");
    public static final ConfigProperty<String> PLANET_JOIN_ALREADY_MEMBER_OTHER = new ConfigProperty<>("planet-join-already-member-other");

    public static final ConfigProperty<String> PLANET_LEAVE_SUCCESS = new ConfigProperty<>("planet-leave-success");
    public static final ConfigProperty<String> PLANET_LEAVE_NOTIFY_MEMBERS = new ConfigProperty<>("planet-leave-notify-members");
    public static final ConfigProperty<String> PLANET_LEAVE_OWNER = new ConfigProperty<>("planet-leave-owner");
    public static final ConfigProperty<String> PLANET_PLAYER_NOT_MEMBER = new ConfigProperty<>("planet-player-not-member");
    public static final ConfigProperty<String> PLANET_PLAYER_NOT_VISITOR = new ConfigProperty<>("planet-player-not-visitor");

    public static final ConfigProperty<String> PLANET_PLAYER_NOT_BANNED_VISITOR = new ConfigProperty<>("planet-player-not-banned-visitor");
    public static final ConfigProperty<String> PLANET_PLAYER_ALREADY_BANNED_VISITOR = new ConfigProperty<>("planet-player-already-banned-visitor");
    public static final ConfigProperty<String> PLANET_VISITOR_BANNED = new ConfigProperty<>("planet-visitor-banned");
    public static final ConfigProperty<String> PLANET_VISITOR_BANNED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-visitor-banned-notify-members");
    public static final ConfigProperty<String> PLANET_VISITOR_BANNED_NOTIFY = new ConfigProperty<>("planet-visitor-banned-notify");
    public static final ConfigProperty<String> PLANET_WARP_VISITOR_BANNED = new ConfigProperty<>("planet-warp-visitor-banned");

    public static final ConfigProperty<String> PLANET_VISITOR_UNBANNED = new ConfigProperty<>("planet-visitor-unbanned");
    public static final ConfigProperty<String> PLANET_VISITOR_UNBANNED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-visitor-unbanned-notify-members");
    public static final ConfigProperty<String> PLANET_VISITOR_UNBANNED_NOTIFY = new ConfigProperty<>("planet-visitor-unbanned-notify");

    public static final ConfigProperty<String> PLANET_VISITOR_KICK = new ConfigProperty<>("planet-visitor-kick");
    public static final ConfigProperty<String> PLANET_VISITOR_KICKED = new ConfigProperty<>("planet-visitor-kicked");
    public static final ConfigProperty<String> PLANET_VISITOR_KICKED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-visitor-kicked-notify-members");

    public static final ConfigProperty<String> PLANET_VISITOR_ALL_KICKED = new ConfigProperty<>("planet-visitor-all-kicked");
    public static final ConfigProperty<String> PLANET_VISITOR_ALL_KICKED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-visitor-all-kicked-notify-members");
    public static final ConfigProperty<String> PLANET_VISITOR_KICK_ALL_NO_VISITORS = new ConfigProperty<>("planet-visitor-kick-all-no-visitors");
    public static final ConfigProperty<String> PLANET_WARP_VISITOR_LIMIT_REACHED = new ConfigProperty<>("planet-warp-visitor-limit-reached");

    public static final ConfigProperty<String> PLANET_VISITOR_INVITE = new ConfigProperty<>("planet-visitor-invite");
    public static final ConfigProperty<String> PLANET_VISITOR_INVITED = new ConfigProperty<>("planet-visitor-invited");
    public static final ConfigProperty<String> PLANET_VISITOR_INVITE_WARP_NOT_PUBLIC = new ConfigProperty<>("planet-visitor-invite-warp-not-public");
    public static final ConfigProperty<String> PLANET_VISITOR_INVITE_COOLDOWN = new ConfigProperty<>("planet-visitor-invite-cooldown");

    public static final ConfigProperty<String> PLANET_PLAYERLIST = new ConfigProperty<>("planet-playerlist");
    public static final ConfigProperty<String> PLANET_PLAYERLIST_OWNER_ONLINE_ENTRY = new ConfigProperty<>("planet-playerlist-owner-online-entry");
    public static final ConfigProperty<String> PLANET_PLAYERLIST_OWNER_OFFLINE_ENTRY = new ConfigProperty<>("planet-playerlist-owner-offline-entry");
    public static final ConfigProperty<String> PLANET_PLAYERLIST_MEMBER_ONLINE_ENTRY = new ConfigProperty<>("planet-playerlist-member-online-entry");
    public static final ConfigProperty<String> PLANET_PLAYERLIST_MEMBER_OFFLINE_ENTRY = new ConfigProperty<>("planet-playerlist-member-offline-entry");
    public static final ConfigProperty<String> PLANET_PLAYERLIST_VISITOR_ENTRY = new ConfigProperty<>("planet-playerlist-visitor-entry");

    public static final ConfigProperty<String> PLANET_KICK_OWNER = new ConfigProperty<>("planet-kick-owner");
    public static final ConfigProperty<String> PLANET_KICK_SUCCESS = new ConfigProperty<>("planet-kick-success");
    public static final ConfigProperty<String> PLANET_KICK_YOURSELF = new ConfigProperty<>("planet-kick-yourself");
    public static final ConfigProperty<String> PLANET_KICK_NOTIFY_MEMBERS = new ConfigProperty<>("planet-kick-notify-members");
    public static final ConfigProperty<String> PLANET_KICK_SUCCESS_MEMBER = new ConfigProperty<>("planet-kick-success-member");

    public static final ConfigProperty<String> PLANET_PLAYER_NETWORK_JOIN = new ConfigProperty<>("planet-player-network-join");
    public static final ConfigProperty<String> PLANET_PLAYER_NETWORK_QUIT = new ConfigProperty<>("planet-player-network-quit");
    public static final ConfigProperty<String> PLANET_PLAYER_NO_LONGER_MEMBER = new ConfigProperty<>("planet-player-no-longer-member");

    public static final ConfigProperty<String> PLANET_BIN_ITEM_EXPIRED = new ConfigProperty<>("planet-bin-item-expired");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_DELETED = new ConfigProperty<>("planet-bin-item-deleted");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_INV_FULL = new ConfigProperty<>("planet-bin-item-take-inv-full");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_SUCCESS = new ConfigProperty<>("planet-bin-item-take-success");
    public static final ConfigProperty<String> PLANET_BIN_SHIFT_CLICK_TO_CLEAR = new ConfigProperty<>("planet-bin-shift-click-to-clear");
    public static final ConfigProperty<String> PLANET_BIN_ALREADY_EMPTY = new ConfigProperty<>("planet-bin-already-empty");
    public static final ConfigProperty<String> PLANET_BIN_CLEARED = new ConfigProperty<>("planet-bin-cleared");
    public static final ConfigProperty<String> PLANET_BIN_NOTIFY = new ConfigProperty<>("planet-bin-notify");
    public static final ConfigProperty<String> PLANET_BIN_HAS_ITEMS = new ConfigProperty<>("planet-bin-has-items");

    public static final ConfigProperty<String> PLANET_SETTING_CANNOT_ENABLE_PVP_WITH_VISITORS = new ConfigProperty<>("planet-setting-cannot-enable-pvp-with-visitors");
    public static final ConfigProperty<String> PLANET_SETTING_CHANGED = new ConfigProperty<>("planet-setting-changed");
    public static final ConfigProperty<String> PLANET_SETTING_CHANGED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-setting-changed-notify-members");

    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED = new ConfigProperty<>("planet-member-setting-changed");
    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED_NOTIFY_MEMBERS = new ConfigProperty<>("planet-member-setting-changed-notify-members");
    public static final ConfigProperty<String> PLANET_MEMBER_NO_PERMISSION = new ConfigProperty<>("planet-member-no-permission");
    public static final ConfigProperty<String> PLANET_MEMBER_SELF_MANAGE = new ConfigProperty<>("planet-member-self-manage");
    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED_NOTIFY_TARGET = new ConfigProperty<>("planet-member-setting-changed-notify-target");
    public static final ConfigProperty<String> PLANET_MEMBER_LIMIT_REACHED = new ConfigProperty<>("planet-member-limit-reached");

    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_NOT_ENOUGH = new ConfigProperty<>("planet-bank-withdraw-not-enough");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_INVALID_AMOUNT = new ConfigProperty<>("planet-bank-withdraw-invalid-amount");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_PROMPT = new ConfigProperty<>("planet-bank-withdraw-prompt");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_SUCCESS = new ConfigProperty<>("planet-bank-withdraw-success");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_CANCELLED = new ConfigProperty<>("planet-bank-withdraw-cancelled");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_NOTIFY_MEMBERS = new ConfigProperty<>("planet-bank-withdraw-notify-members");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_NOT_ENOUGH = new ConfigProperty<>("planet-bank-deposit-not-enough");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_INVALID_AMOUNT = new ConfigProperty<>("planet-bank-deposit-invalid-amount");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_PROMPT = new ConfigProperty<>("planet-bank-deposit-prompt");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_SUCCESS = new ConfigProperty<>("planet-bank-deposit-success");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_CANCELLED = new ConfigProperty<>("planet-bank-deposit-cancelled");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_NOTIFY_MEMBERS = new ConfigProperty<>("planet-bank-deposit-notify-members");
    public static final ConfigProperty<String> PLANET_BANK_LIMIT_EXCEEDED = new ConfigProperty<>("planet-bank-limit-exceeded");

    public static final ConfigProperty<String> PLANET_SKILL_LEVEL_UP = new ConfigProperty<>("planet-skill-level-up");

    public static final ConfigProperty<String> PLANET_PVP_MODE_DISABLED_ACTIONBAR = new ConfigProperty<>("planet-pvp-mode-disabled-actionbar");
    public static final ConfigProperty<String> PLANET_PVP_MODE_MEMBERS_ONLY_ACTIONBAR = new ConfigProperty<>("planet-pvp-mode-members-only-actionbar");
    public static final ConfigProperty<String> PLANET_PVP_MODE_EVERYONE_ACTIONBAR = new ConfigProperty<>("planet-pvp-mode-everyone-actionbar");
    public static final ConfigProperty<String> PLANET_WARP_PVP_WARNING = new ConfigProperty<>("planet-warp-pvp-warning");

    public static final ConfigProperty<String> PLANET_TAG_ALREADY_EXISTS = new ConfigProperty<>("planet-tag-already-exists");
    public static final ConfigProperty<String> PLANET_TAG_CANCEL = new ConfigProperty<>("planet-tag-cancel");
    public static final ConfigProperty<String> PLANET_TAG_SUCCESS = new ConfigProperty<>("planet-tag-success");
    public static final ConfigProperty<String> PLANET_TAG_PROMPT = new ConfigProperty<>("planet-tag-prompt");
    public static final ConfigProperty<String> PLANET_TAG_INVALID_LENGTH = new ConfigProperty<>("planet-tag-invalid-length");
    public static final ConfigProperty<String> PLANET_TAG_INVALID_CHARACTERS = new ConfigProperty<>("planet-tag-invalid-characters");
    public static final ConfigProperty<String> PLANET_TAG_BANNED = new ConfigProperty<>("planet-tag-banned");
    public static final ConfigProperty<String> PLANET_TAG_SUCCESS_NOTIFY_MEMBERS = new ConfigProperty<>("planet-tag-success-notify-members");
    public static final ConfigProperty<String> PLANET_TAG_REMOVE = new ConfigProperty<>("planet-tag-remove");
    public static final ConfigProperty<String> PLANET_TAG_REMOVE_NOTIFY_MEMBERS = new ConfigProperty<>("planet-tag-remove-notify-members");
    public static final ConfigProperty<String> PLANET_TAG_STOLEN_NOTIFY_MEMBERS = new ConfigProperty<>("planet-tag-stolen-notify-members");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_SEARCH = new ConfigProperty<>("admin-planet-tag-search");
    public static final ConfigProperty<String> PLANET_TAG_REMOVED_BY_ADMIN = new ConfigProperty<>("planet-tag-removed-by-admin");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_REMOVE = new ConfigProperty<>("admin-planet-tag-remove");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_REMOVE_NO_TAG = new ConfigProperty<>("admin-planet-tag-remove-no-tag");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_REMOVE_LINK = new ConfigProperty<>("admin-planet-tag-remove-link");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_REMOVE_LINK_EMPTY = new ConfigProperty<>("admin-planet-tag-remove-link-empty");
    public static final ConfigProperty<String> ADMIN_PLANET_TAG_SET = new ConfigProperty<>("admin-planet-tag-set");
    public static final ConfigProperty<String> PLANET_TAG_SET_BY_ADMIN = new ConfigProperty<>("planet-tag-set-by-admin");

    public static final ConfigProperty<String> PLANET_HOME_BREAK_BLOCK = new ConfigProperty<>("planet-home-break-block");
    public static final ConfigProperty<String> PLANET_HOME_PLACE_BLOCK = new ConfigProperty<>("planet-home-place-block");

    public static final ConfigProperty<String> PLAYER_PET_EGG_VISIT_NPC = new ConfigProperty<>("player-pet-egg-visit-npc");
    public static final ConfigProperty<String> PLAYER_PET_EGG_NO_EMPTY_SLOT = new ConfigProperty<>("player-pet-egg-no-empty-slot");
    public static final ConfigProperty<String> PLAYER_PET_EGG_ADDED_SLOT = new ConfigProperty<>("player-pet-egg-added-slot");
    public static final ConfigProperty<String> PLAYER_PET_EGG_RETURNED = new ConfigProperty<>("player-pet-egg-returned");
    public static final ConfigProperty<String> PLAYER_PET_EGG_INVENTORY_FULL = new ConfigProperty<>("player-pet-egg-inventory-full");
    public static final ConfigProperty<String> PLAYER_PET_EGG_HATCHED = new ConfigProperty<>("player-pet-egg-hatched");
    public static final ConfigProperty<String> PLAYER_PET_EGG_FAILED = new ConfigProperty<>("player-pet-egg-failed");
    public static final ConfigProperty<String> PLAYER_PET_NO_EMPTY_SLOT = new ConfigProperty<>("player-pet-no-empty-slot");
    public static final ConfigProperty<String> PLAYER_PET_PUT_SLOT_SUCCESS = new ConfigProperty<>("player-pet-put-slot-success");
    public static final ConfigProperty<String> PLAYER_PET_SLOT_REMOVE_FULL_INV = new ConfigProperty<>("player-pet-slot-remove-full-inv");
    public static final ConfigProperty<String> PLAYER_PET_SLOT_REMOVE_SUCCESS = new ConfigProperty<>("player-pet-slot-remove-success");
    public static final ConfigProperty<String> PLAYER_PET_SUMMON_SUCCESS = new ConfigProperty<>("player-pet-summon-success");
    public static final ConfigProperty<String> PLAYER_PET_DESPAWN_SUCCESS = new ConfigProperty<>("player-pet-despawn-success");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_IMPL = new ConfigProperty<>("player-pet-invalid-impl");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_TYPE = new ConfigProperty<>("player-pet-invalid-type");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_SKIN = new ConfigProperty<>("player-pet-invalid-skin");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_SLOT_OCCUPIED = new ConfigProperty<>("player-pet-skin-slot-occupied");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_INVALID_REMOVE_ITEM = new ConfigProperty<>("player-pet-skin-invalid-remove-item");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_EQUIPPED = new ConfigProperty<>("player-pet-skin-equipped");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_UNEQUIPPED = new ConfigProperty<>("player-pet-skin-unequipped");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_SKIN_ITEM = new ConfigProperty<>("player-pet-invalid-skin-item");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_INVENTORY_FULL = new ConfigProperty<>("player-pet-skin-inventory-full");
    public static final ConfigProperty<String> PET_SHARD_APPLY_FAIL = new ConfigProperty<>("pet-shard-apply-fail");
    public static final ConfigProperty<String> PET_SHARD_APPLY_SUCCESS = new ConfigProperty<>("pet-shard-apply-success");
    public static final ConfigProperty<String> PET_SOCKET_LOOT = new ConfigProperty<>("pet-socket-loot");

    public static final ConfigProperty<String> PLAYER_HOME_SET = new ConfigProperty<>("player-home-set");
    public static final ConfigProperty<String> PLAYER_NO_HOMES = new ConfigProperty<>("player-no-homes");
    public static final ConfigProperty<String> PLAYER_HOME_NOT_FOUND = new ConfigProperty<>("player-home-not-found");
    public static final ConfigProperty<String> PLAYER_HOME_DELETED = new ConfigProperty<>("player-home-deleted");
    public static final ConfigProperty<String> PLAYER_HOME_LIST = new ConfigProperty<>("player-home-list");
    public static final ConfigProperty<String> PLAYER_HOME_LIST_ENTRY = new ConfigProperty<>("player-home-list-entry");
    public static final ConfigProperty<String> PLAYER_HOME_ALREADY_EXISTS = new ConfigProperty<>("player-home-already-exists");
    public static final ConfigProperty<String> PLAYER_HOMES_LIMIT_REACHED = new ConfigProperty<>("player-homes-limit-reached");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_CANCEL = new ConfigProperty<>("player-home-rename-cancel");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_SUCCESS = new ConfigProperty<>("player-home-rename-success");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_PROMPT = new ConfigProperty<>("player-home-rename-prompt");
    public static final ConfigProperty<String> PLAYER_HOME_TELEPORT = new ConfigProperty<>("player-home-teleport");
    public static final ConfigProperty<String> PLAYER_AFK_COMEBACK = new ConfigProperty<>("player-afk-comeback");
    public static final ConfigProperty<String> PLAYER_HOME_TP_COUNTDOWN = new ConfigProperty<>("player-home-tp-countdown");
    public static final ConfigProperty<String> PLAYER_HOME_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("player-home-tp-countdown-cancelled");
    public static final ConfigProperty<String> PLAYER_HOME_SET_INVALID_LOC = new ConfigProperty<>("player-home-set-invalid-loc");

    public static final ConfigProperty<String> UNKNOWN_PLAYER = new ConfigProperty<>("unknown-player");
    public static final ConfigProperty<String> PLAYER_COMMAND_ONLY = new ConfigProperty<>("player-command-only");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_EXPIRED = new ConfigProperty<>("player-lost-items-expired");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_DELETED = new ConfigProperty<>("player-lost-items-deleted");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_TAKE_INV_FULL = new ConfigProperty<>("player-lost-items-take-inv-full");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_TAKE_SUCCESS = new ConfigProperty<>("player-lost-items-take-success");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR = new ConfigProperty<>("player-lost-items-shift-click-to-clear");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_ALREADY_EMPTY = new ConfigProperty<>("player-lost-items-already-empty");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_CLEARED = new ConfigProperty<>("player-lost-items-cleared");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_NOTIFY = new ConfigProperty<>("player-lost-items-notify");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_NOT_EMPTY_NOTIFY = new ConfigProperty<>("player-lost-items-not-empty-notify");
    public static final ConfigProperty<String> MENU_NAME_INVALID = new ConfigProperty<>("menu-name-invalid");
    public static final ConfigProperty<String> KIT_NAME_INVALID = new ConfigProperty<>("kit-name-invalid");
    public static final ConfigProperty<String> KIT_TAKE_NOT_ENOUGH_SPACE = new ConfigProperty<>("kit-take-not-enough-space");
    public static final ConfigProperty<String> KIT_ON_COOLDOWN = new ConfigProperty<>("kit-on-cooldown");
    public static final ConfigProperty<String> PLAYER_VAULT_LOCKED = new ConfigProperty<>("player-vault-locked");
    public static final ConfigProperty<String> AUCTION_TYPE_FILTER = new ConfigProperty<>("auction-type-filter");
    public static final ConfigProperty<String> AUCTION_NO_ITEMS_TO_CLAIM = new ConfigProperty<>("auction-no-items-to-claim");
    public static final ConfigProperty<String> AUCTION_INVENTORY_FULL = new ConfigProperty<>("auction-inventory-full");
    public static final ConfigProperty<String> AUCTION_NO_ITEM = new ConfigProperty<>("auction-no-item");
    public static final ConfigProperty<String> AUCTION_ITEM_PURCHASED = new ConfigProperty<>("auction-item-purchased");
    public static final ConfigProperty<String> AUCTION_PURCHASE_FAILED = new ConfigProperty<>("auction-purchase-failed");
    public static final ConfigProperty<String> AUCTION_LISTING_UNAVAILABLE = new ConfigProperty<>("auction-listing-unavailable");
    public static final ConfigProperty<String> AUCTION_NOT_ENOUGH_MONEY = new ConfigProperty<>("auction-not-enough-money");
    public static final ConfigProperty<String> AUCTION_ITEM_SOLD = new ConfigProperty<>("auction-item-sold");
    public static final ConfigProperty<String> AUCTION_ITEM_CLAIMED = new ConfigProperty<>("auction-item-claimed");
    public static final ConfigProperty<String> AUCTION_CLAIM_FAILED = new ConfigProperty<>("auction-claim-failed");
    public static final ConfigProperty<String> AUCTION_CREATED = new ConfigProperty<>("auction-created");
    public static final ConfigProperty<String> AUCTION_MAX_REACHED = new ConfigProperty<>("auction-max-reached");
    public static final ConfigProperty<String> AUCTION_INVALID_PRICE = new ConfigProperty<>("auction-invalid-price");
    public static final ConfigProperty<String> TRADE_REQUEST_SENT = new ConfigProperty<>("trade-request-sent");
    public static final ConfigProperty<String> TRADE_REQUEST_RECEIVED = new ConfigProperty<>("trade-request-received");
    public static final ConfigProperty<String> TRADE_CANCELLED = new ConfigProperty<>("trade-cancelled");
    public static final ConfigProperty<String> TRADE_SUCCESSFUL = new ConfigProperty<>("trade-successful");
    public static final ConfigProperty<String> ALREADY_TRADING = new ConfigProperty<>("already-trading");
    public static final ConfigProperty<String> PLAYER_OFFLINE = new ConfigProperty<>("player-offline");
    public static final ConfigProperty<String> TYPE_ANOTHER_PLAYER = new ConfigProperty<>("type-another-player");
    public static final ConfigProperty<String> SEASON_END_KICK = new ConfigProperty<>("season-end-kick");
    public static final ConfigProperty<String> CANNOT_PLACE_ORE_GENERATOR_HERE = new ConfigProperty<>("cannot-place-ore-generator-here");
    public static final ConfigProperty<String> PLACED_ORE_GENERATOR = new ConfigProperty<>("placed-ore-generator");
    public static final ConfigProperty<String> ORE_GENERATOR_BROKEN = new ConfigProperty<>("ore-generator-broken");
    public static final ConfigProperty<String> MAXIMUM_ORE_GENERATORS_REACHED = new ConfigProperty<>("maximum-ore-generators-reached");
    public static final ConfigProperty<String> POINTS_NOT_ENOUGH_MONEY = new ConfigProperty<>("points-not-enough-money");
    public static final ConfigProperty<String> MAX_POINTS_PURCHASE_REACHED = new ConfigProperty<>("max-points-purchase-reached");
    public static final ConfigProperty<String> BONUS_POINTS_PURCHASED = new ConfigProperty<>("bonus-points-purchased");
    public static final ConfigProperty<String> TYPE_AMOUNT_POINTS_PURCHASE = new ConfigProperty<>("type-amount-points-purchase");
    public static final ConfigProperty<String> BONUS_POINTS_PURCHASE_NOTIFY = new ConfigProperty<>("bonus-points-purchase-notify");
    public static final ConfigProperty<String> PLANET_SPAWNER_BROKEN = new ConfigProperty<>("planet-spawner-broken");
    public static final ConfigProperty<String> CANNOT_STACK_ANOTHER_ENTITY = new ConfigProperty<>("cannot-stack-another-entity");
    public static final ConfigProperty<String> MAX_SPAWNER_STACK_REACHED = new ConfigProperty<>("max-spawner-stack-reached");
    public static final ConfigProperty<String> PLANET_SPAWNER_STACKED = new ConfigProperty<>("planet-spawner-stacked");
    public static final ConfigProperty<String> CANNOT_PLACE_SPAWNER_HERE = new ConfigProperty<>("cannot-place-spawner-here");
    public static final ConfigProperty<String> PLANET_SPAWNER_PLACED = new ConfigProperty<>("planet-spawner-placed");
    public static final ConfigProperty<String> BALANCE_COMMAND_OUTPUT = new ConfigProperty<>("balance-command-output");
    public static final ConfigProperty<String> PAYMENTS_DISABLED_BY_PLAYER = new ConfigProperty<>("payments-disabled-by-player");
    public static final ConfigProperty<String> PAYMENT_RECEIVED = new ConfigProperty<>("payment-received");
    public static final ConfigProperty<String> PAYMENT_SENT = new ConfigProperty<>("payment-sent");
    public static final ConfigProperty<String> NOT_ENOUGH_MONEY_TO_PAY = new ConfigProperty<>("not-enough-money-to-pay");
    public static final ConfigProperty<String> PAYMENTS_ENABLED = new ConfigProperty<>("payments-enabled");
    public static final ConfigProperty<String> PAYMENTS_DISABLED = new ConfigProperty<>("payments-disabled");

    public static final ConfigProperty<String> PLAYER_TPA_ALREADY_SENT = new ConfigProperty<>("player-tpa-already-sent");
    public static final ConfigProperty<String> PLAYER_TPA_SENT = new ConfigProperty<>("player-tpa-sent");
    public static final ConfigProperty<String> PLAYER_TPA_RECEIVED = new ConfigProperty<>("player-tpa-received");
    public static final ConfigProperty<String> PLAYER_TPA_TARGET_DISABLED = new ConfigProperty<>("player-tpa-target-disabled");
    public static final ConfigProperty<String> PLAYER_TPA_DISABLED = new ConfigProperty<>("player-tpa-disabled");
    public static final ConfigProperty<String> PLAYER_TPA_ENABLED = new ConfigProperty<>("player-tpa-enabled");
    public static final ConfigProperty<String> PLAYER_TPA_ACCEPTED = new ConfigProperty<>("player-tpa-accepted");
    public static final ConfigProperty<String> PLAYER_TPA_ACCEPTED_SENDER = new ConfigProperty<>("player-tpa-accepted-sender");
    public static final ConfigProperty<String> PLAYER_TPAHERE_ACCEPTED = new ConfigProperty<>("player-tpahere-accepted");
    public static final ConfigProperty<String> PLAYER_TPAHERE_ACCEPTED_SENDER = new ConfigProperty<>("player-tpahere-accepted-sender");
    public static final ConfigProperty<String> PLAYER_TPAHERE_SENT = new ConfigProperty<>("player-tpahere-sent");
    public static final ConfigProperty<String> PLAYER_TPAHERE_RECEIVED = new ConfigProperty<>("player-tpahere-received");
    public static final ConfigProperty<String> PLAYER_TPA_EXPIRED = new ConfigProperty<>("player-tpa-expired");
    public static final ConfigProperty<String> PLAYER_TPA_EXPIRED_TARGET = new ConfigProperty<>("player-tpa-expired-target");
    public static final ConfigProperty<String> PLAYER_TPA_SENDER_OFFLINE = new ConfigProperty<>("player-tpa-sender-offline");
    public static final ConfigProperty<String> PLAYER_TPA_SELF = new ConfigProperty<>("player-tpa-self");
    public static final ConfigProperty<String> PLAYER_TPA_NONE_PENDING_TARGET = new ConfigProperty<>("player-tpa-none-pending-target");
    public static final ConfigProperty<String> PLAYER_TPA_NONE_PENDING = new ConfigProperty<>("player-tpa-none-pending");
    public static final ConfigProperty<String> PLAYER_TPA_DENY_TARGET = new ConfigProperty<>("player-tpa-deny-target");
    public static final ConfigProperty<String> PLAYER_TPA_DENY_ALL_TARGET = new ConfigProperty<>("player-tpa-deny-all-target");
    public static final ConfigProperty<String> PLAYER_TPA_DENY_SENDER = new ConfigProperty<>("player-tpa-deny-sender");
    public static final ConfigProperty<String> PLAYER_TPA_DENY_SENDER_OFFLINE = new ConfigProperty<>("player-tpa-deny-sender-offline");
    public static final ConfigProperty<String> PLAYER_BACK_NO_LOCATION = new ConfigProperty<>("player-back-no-location");
    public static final ConfigProperty<String> PLAYER_BACK_SUCCESS = new ConfigProperty<>("player-back-success");
    public static final ConfigProperty<String> PLAYER_BACK_TP_COUNTDOWN = new ConfigProperty<>("player-back-tp-countdown");
    public static final ConfigProperty<String> PLAYER_BACK_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("player-back-tp-countdown-cancelled");
    public static final ConfigProperty<String> PLAYER_CTP = new ConfigProperty<>("player-ctp");
    public static final ConfigProperty<String> PLAYER_CTP_OTHER = new ConfigProperty<>("player-ctp-other");

    public static final ConfigProperty<String> PLAYER_PLAYTIME_CMD = new ConfigProperty<>("player-playtime-cmd");

    public static final ConfigProperty<String> MOMENTUM_STREAK_ENDED_MANUALLY = new ConfigProperty<>("momentum-streak-ended-manually");
    public static final ConfigProperty<String> NO_MOMENTUM_STREAK = new ConfigProperty<>("no-momentum-streak");
    public static final ConfigProperty<String> TRADE_SUMMARY_RECEIVED_ENTRY = new ConfigProperty<>("trade-summary-received-entry");
    public static final ConfigProperty<String> TRADE_SUMMARY_GIVEN_ENTRY = new ConfigProperty<>("trade-summary-given-entry");
    public static final ConfigProperty<String> XP_BOTTLE_REDEEMED = new ConfigProperty<>("xp-bottle-redeemed");
    public static final ConfigProperty<String> XP_BOTTLE_INVENTORY_FULL = new ConfigProperty<>("xp-bottle-inventory-full");
    public static final ConfigProperty<String> XP_BOTTLE_RECEIVED = new ConfigProperty<>("xp-bottle-received");
    public static final ConfigProperty<String> XP_BOTTLE_NOT_ENOUGH_XP = new ConfigProperty<>("xp-bottle-not-enough-xp");
    public static final ConfigProperty<String> COLLECTION_BIN_REMINDER = new ConfigProperty<>("collection-bin-reminder");
    public static final ConfigProperty<String> TRADE_MONEY_OFFER_PROMPT = new ConfigProperty<>("trade-money-offer-prompt");
    public static final ConfigProperty<String> TRADE_MONEY_OFFER_CANCELLED = new ConfigProperty<>("trade-money-offer-cancelled");
    public static final ConfigProperty<String> TRADE_NOT_ENOUGH_MONEY = new ConfigProperty<>("trade-not-enough-money");
    public static final ConfigProperty<String> MOMENTUM_STREAK_END_SUMMARY_HEADER = new ConfigProperty<>("momentum-streak-end-summary-header");
    public static final ConfigProperty<String> MOMENTUM_STREAK_END_SUMMARY_ENTRY = new ConfigProperty<>("momentum-streak-end-summary-entry");
    public static final ConfigProperty<String> SPAWNER_PICKED_UP = new ConfigProperty<>("spawner-picked-up");
    public static final ConfigProperty<String> SPAWNER_CLICK_INFO = new ConfigProperty<>("spawner-click-info");
    public static final ConfigProperty<String> TRADE_SUMMARY_RECEIVED_MONEY = new ConfigProperty<>("trade-summary-received-money");
    public static final ConfigProperty<String> TRADE_SUMMARY_GIVEN_MONEY = new ConfigProperty<>("trade-summary-given-money");
    public static final ConfigProperty<String> FOUND_LUCKY_BLOCK = new ConfigProperty<>("found-lucky-block");
    public static final ConfigProperty<String> METEOR_EVENT_ENDED = new ConfigProperty<>("meteor-event-ended");

    public static final ConfigProperty<String> SELL_GUI_SOLD = new ConfigProperty<>("sell-gui-sold");
    public static final ConfigProperty<String> SELL_GUI_NOTHING_TO_SELL = new ConfigProperty<>("sell-gui-nothing-to-sell");
    public static final ConfigProperty<String> SELL_HAND_NO_VALUE = new ConfigProperty<>("sell-hand-no-value");
    public static final ConfigProperty<String> SELL_HAND_SOLD = new ConfigProperty<>("sell-hand-sold");
    public static final ConfigProperty<String> SELL_ALL_NO_VALUE = new ConfigProperty<>("sell-all-no-value");
    public static final ConfigProperty<String> SELL_ALL_SOLD = new ConfigProperty<>("sell-all-sold");

    public static final ConfigProperty<String> PLAYER_NETHER_TP_COUNTDOWN = new ConfigProperty<>("player-nether-tp-countdown");
    public static final ConfigProperty<String> PLAYER_NETHER_TP_COUNTDOWN_CANCELLED = new ConfigProperty<>("player-nether-tp-countdown-cancelled");
    public static final ConfigProperty<String> PLAYER_NETHER_TP = new ConfigProperty<>("player-nether-tp");
    public static final ConfigProperty<String> TELEPORTED_NETHER_SPAWN_SAFETY = new ConfigProperty<>("teleported-nether-spawn-safety");

    public static final ConfigProperty<String> BIDS_NOT_ACTIVE = new ConfigProperty<>("bids-not-active");
    public static final ConfigProperty<String> ENTER_A_BID_INCREMENT = new ConfigProperty<>("enter-a-bid-increment");
    public static final ConfigProperty<String> NOT_ENOUGH_MONEY_TO_BID = new ConfigProperty<>("not-enough-money-to-bid");
    public static final ConfigProperty<String> BID_CANCELLED = new ConfigProperty<>("bid-cancelled");
    public static final ConfigProperty<String> POINT_PURCHASE_CANCELLED = new ConfigProperty<>("point-purchase-cancelled");
    public static final ConfigProperty<String> TOO_MANY_POINTS_TO_PURCHASE = new ConfigProperty<>("too-many-points-to-purchase");

    public static final ConfigProperty<String> TEAM_CHAT_ENABLED = new ConfigProperty<>("team-chat-enabled");
    public static final ConfigProperty<String> TEAM_CHAT_DISABLED = new ConfigProperty<>("team-chat-disabled");

    public static final ConfigProperty<String> MAX_SPAWNERS_REACHED = new ConfigProperty<>("max-spawners-reached");

    public static final ConfigProperty<String> MESSAGE_FILTERED = new ConfigProperty<>("message-filtered");
    public static final ConfigProperty<String> NO_ITEM_IN_HAND_CHAT = new ConfigProperty<>("no-item-in-hand-chat");
    public static final ConfigProperty<String> PLAYER_HAS_BLOCKED_YOU = new ConfigProperty<>("player-has-blocked-you");
    public static final ConfigProperty<String> PLAYER_ALREADY_BLOCKED = new ConfigProperty<>("player-already-blocked");
    public static final ConfigProperty<String> PLAYER_BLOCKED = new ConfigProperty<>("player-blocked");
    public static final ConfigProperty<String> PLAYER_BLOCK_LIST = new ConfigProperty<>("player-block-list");
    public static final ConfigProperty<String> PLAYER_BLOCK_LIST_CLEARED = new ConfigProperty<>("player-block-list-cleared");
    public static final ConfigProperty<String> NO_BLOCKED_PLAYERS = new ConfigProperty<>("no-blocked-players");
    public static final ConfigProperty<String> PLAYER_NOT_BLOCKED = new ConfigProperty<>("player-not-blocked");
    public static final ConfigProperty<String> PLAYER_UNBLOCKED = new ConfigProperty<>("player-unblocked");
    public static final ConfigProperty<String> CANNOT_MESSAGE_BLOCKED_PLAYER = new ConfigProperty<>("cannot-message-blocked-player");
    public static final ConfigProperty<String> NO_PLAYER_TO_REPLY = new ConfigProperty<>("no-player-to-reply");
    public static final ConfigProperty<String> NOT_SPYING_PLAYER = new ConfigProperty<>("not-spying-player");
    public static final ConfigProperty<String> ALREADY_SPYING_PLAYER = new ConfigProperty<>("already-spying-player");
    public static final ConfigProperty<String> CLEARED_SPYING_PLAYERS = new ConfigProperty<>("cleared-spying-players");
    public static final ConfigProperty<String> SOCIAL_SPY_ENABLED = new ConfigProperty<>("social-spy-enabled");
    public static final ConfigProperty<String> SOCIAL_SPY_DISABLED = new ConfigProperty<>("social-spy-disabled");
    public static final ConfigProperty<String> EMPTY_SPYING_LIST = new ConfigProperty<>("empty-spying-list");
    public static final ConfigProperty<String> PLAYER_SPY_LIST = new ConfigProperty<>("player-spy-list");
    public static final ConfigProperty<String> DO_NOT_SPAM = new ConfigProperty<>("do-not-spam");
    public static final ConfigProperty<String> TYPE_SEARCH_TERM_VAULT = new ConfigProperty<>("type-search-term-vault");
    public static final ConfigProperty<String> REDEEMED_PHYSICAL_BOOSTER = new ConfigProperty<>("redeemed-physical-booster");

    public static final ConfigProperty<String> ITEM_REMOVED_BY_SCANNER = new ConfigProperty<>("item-removed-by-scanner");
    public static final ConfigProperty<String> ITEM_LOCKED_OUT = new ConfigProperty<>("item-locked-out");

    public static final ConfigProperty<String> NOT_ENOUGH_STARS = new ConfigProperty<>("not-enough-stars");
    public static final ConfigProperty<String> PLANET_NOT_CREATED_OTHER = new ConfigProperty<>("planet-not-created-other");
    public static final ConfigProperty<String> PLANET_NETHER_NOT_UNLOCKED = new ConfigProperty<>("planet-nether-not-unlocked");
}
