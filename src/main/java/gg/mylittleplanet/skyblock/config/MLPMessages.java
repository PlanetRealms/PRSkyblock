package gg.mylittleplanet.skyblock.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class MLPMessages {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "messages.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<String> ACTION_RATE_LIMIT = new ConfigProperty<>(CONFIG_FILE, "action-rate-limit");
    public static final ConfigProperty<String> UNEXPECTED_ERROR = new ConfigProperty<>(CONFIG_FILE, "unexpected-error");
    public static final ConfigProperty<String> POSITIVE_NUMBER = new ConfigProperty<>(CONFIG_FILE, "positive-number");
    public static final ConfigProperty<String> NOT_VALID_NUMBER = new ConfigProperty<>(CONFIG_FILE, "not-valid-number");

    public static final ConfigProperty<String> UNKNOWN_PLANET = new ConfigProperty<>(CONFIG_FILE, "unknown-planet");
    public static final ConfigProperty<String> PLANET_NOT_CREATED = new ConfigProperty<>(CONFIG_FILE, "planet-not-created");
    public static final ConfigProperty<String> PLANET_CREATION_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-creation-success");
    public static final ConfigProperty<String> PLANET_TEMPLATE_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "planet-template-not-found");
    public static final ConfigProperty<String> PLANET_NO_COOP = new ConfigProperty<>(CONFIG_FILE, "planet-no-coop");
    public static final ConfigProperty<String> PLANET_ALREADY_EXISTS = new ConfigProperty<>(CONFIG_FILE, "planet-already-exists");
    public static final ConfigProperty<String> PLANET_NOT_YOUR_PLANET = new ConfigProperty<>(CONFIG_FILE, "planet-not-your-planet");
    public static final ConfigProperty<String> NOT_ON_PLANET = new ConfigProperty<>(CONFIG_FILE, "not-on-planet");
    public static final ConfigProperty<String> PLANET_HOME_SET = new ConfigProperty<>(CONFIG_FILE, "planet-home-set");
    public static final ConfigProperty<String> PLANET_HOME_SET_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-home-set-notify-members");
    public static final ConfigProperty<String> PLANET_WARP_USE = new ConfigProperty<>(CONFIG_FILE, "planet-warp-use");
    public static final ConfigProperty<String> PLANET_WARP_USE_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-warp-use-notify-members");
    public static final ConfigProperty<String> PLAYER_PLANET_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "player-planet-not-found");
    public static final ConfigProperty<String> PLANET_WARP_NOT_PUBLIC = new ConfigProperty<>(CONFIG_FILE, "planet-warp-not-public");
    public static final ConfigProperty<String> PLANET_INVITE_ALREADY_MEMBER = new ConfigProperty<>(CONFIG_FILE, "planet-invite-already-member");
    public static final ConfigProperty<String> PLANET_INVITE_ALREADY_INVITED = new ConfigProperty<>(CONFIG_FILE, "planet-invite-already-invited");
    public static final ConfigProperty<String> PLANET_INVITE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-invite-success");
    public static final ConfigProperty<String> PLANET_INVITE_RECEIVED = new ConfigProperty<>(CONFIG_FILE, "planet-invite-received");
    public static final ConfigProperty<String> PLANET_RECEIVED_INVITE_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "planet-received-invite-not-found");
    public static final ConfigProperty<String> PLANET_SENT_INVITE_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "planet-sent-invite-not-found");
    public static final ConfigProperty<String> PLANET_INVITE_OWNER = new ConfigProperty<>(CONFIG_FILE, "planet-invite-owner");
    public static final ConfigProperty<String> PLANET_INVITE_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-invite-notify-members");
    public static final ConfigProperty<String> PLANET_INVITE_MEMBER_LIMIT = new ConfigProperty<>(CONFIG_FILE, "planet-invite-member-limit");
    public static final ConfigProperty<String> PLANET_DEINVITE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-deinvite-success");
    public static final ConfigProperty<String> PLANET_DEINVITE_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-deinvite-notify-members");
    public static final ConfigProperty<String> PLANET_JOIN_KICK_OWN_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-join-kick-own-members");
    public static final ConfigProperty<String> PLANET_JOIN_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-join-success");
    public static final ConfigProperty<String> PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-join-success-notify-members");
    public static final ConfigProperty<String> PLANET_LEAVE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-leave-success");
    public static final ConfigProperty<String> PLANET_LEAVE_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-leave-notify-members");
    public static final ConfigProperty<String> PLANET_PLAYER_NOT_MEMBER = new ConfigProperty<>(CONFIG_FILE, "planet-player-not-member");
    public static final ConfigProperty<String> PLANET_KICK_OWNER = new ConfigProperty<>(CONFIG_FILE, "planet-kick-owner");
    public static final ConfigProperty<String> PLANET_KICK_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-kick-success");
    public static final ConfigProperty<String> PLANET_KICK_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-kick-notify-members");
    public static final ConfigProperty<String> PLANET_KICK_SUCCESS_MEMBER = new ConfigProperty<>(CONFIG_FILE, "planet-kick-success-member");
    public static final ConfigProperty<String> PLANET_PLAYER_NETWORK_JOIN = new ConfigProperty<>(CONFIG_FILE, "planet-player-network-join");
    public static final ConfigProperty<String> PLANET_PLAYER_NETWORK_QUIT = new ConfigProperty<>(CONFIG_FILE, "planet-player-network-quit");
    public static final ConfigProperty<String> PLANET_PLAYER_NO_LONGER_MEMBER = new ConfigProperty<>(CONFIG_FILE, "planet-player-no-longer-member");

    public static final ConfigProperty<String> PLANET_BIN_ITEM_EXPIRED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-expired");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_DELETED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-deleted");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_INV_FULL = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-take-inv-full");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-take-success");
    public static final ConfigProperty<String> PLANET_BIN_SHIFT_CLICK_TO_CLEAR = new ConfigProperty<>(CONFIG_FILE, "planet-bin-shift-click-to-clear");
    public static final ConfigProperty<String> PLANET_BIN_ALREADY_EMPTY = new ConfigProperty<>(CONFIG_FILE, "planet-bin-already-empty");
    public static final ConfigProperty<String> PLANET_BIN_CLEARED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-cleared");
    public static final ConfigProperty<String> PLANET_BIN_NOTIFY = new ConfigProperty<>(CONFIG_FILE, "planet-bin-notify");

    public static final ConfigProperty<String> PLANET_SETTING_CHANGED = new ConfigProperty<>(CONFIG_FILE, "planet-setting-changed");
    public static final ConfigProperty<String> PLANET_SETTING_CHANGED_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-setting-changed-notify-members");
    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED = new ConfigProperty<>(CONFIG_FILE, "planet-member-setting-changed");
    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-member-setting-changed-notify-members");
    public static final ConfigProperty<String> PLANET_MEMBER_NO_PERMISSION = new ConfigProperty<>(CONFIG_FILE, "planet-member-no-permission");
    public static final ConfigProperty<String> PLANET_MEMBER_SELF_MANAGE = new ConfigProperty<>(CONFIG_FILE, "planet-member-self-manage");
    public static final ConfigProperty<String> PLANET_MEMBER_SETTING_CHANGED_NOTIFY_TARGET = new ConfigProperty<>(CONFIG_FILE, "planet-member-setting-changed-notify-target");
    public static final ConfigProperty<String> PLANET_MEMBER_LIMIT_REACHED = new ConfigProperty<>(CONFIG_FILE, "planet-member-limit-reached");

    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_NOT_ENOUGH = new ConfigProperty<>(CONFIG_FILE, "planet-bank-withdraw-not-enough");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_PROMPT = new ConfigProperty<>(CONFIG_FILE, "planet-bank-withdraw-prompt");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-bank-withdraw-success");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_CANCELLED = new ConfigProperty<>(CONFIG_FILE, "planet-bank-withdraw-cancelled");
    public static final ConfigProperty<String> PLANET_BANK_WITHDRAW_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-bank-withdraw-notify-members");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_NOT_ENOUGH = new ConfigProperty<>(CONFIG_FILE, "planet-bank-deposit-not-enough");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_PROMPT = new ConfigProperty<>(CONFIG_FILE, "planet-bank-deposit-prompt");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-bank-deposit-success");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_CANCELLED = new ConfigProperty<>(CONFIG_FILE, "planet-bank-deposit-cancelled");
    public static final ConfigProperty<String> PLANET_BANK_DEPOSIT_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-bank-deposit-notify-members");
    public static final ConfigProperty<String> PLANET_BANK_LIMIT_EXCEEDED = new ConfigProperty<>(CONFIG_FILE, "planet-bank-limit-exceeded");

    public static final ConfigProperty<String> PLANET_SKILL_LEVEL_UP = new ConfigProperty<>(CONFIG_FILE, "planet-skill-level-up");

    public static final ConfigProperty<String> PLANET_PET_EGG_PLACE_ON_PLANET = new ConfigProperty<>(CONFIG_FILE, "planet-pet-egg-place-on-planet");
    public static final ConfigProperty<String> PLANET_EGG_ALREADY_PLACED_THERE = new ConfigProperty<>(CONFIG_FILE, "planet-egg-already-placed-there");
    public static final ConfigProperty<String> PLANET_PET_EGG_INVALID_PLACEMENT = new ConfigProperty<>(CONFIG_FILE, "planet-pet-egg-invalid-placement");
    public static final ConfigProperty<String> PLANET_PET_EGG_CANNOT_BREAK_BLOCK_BELOW = new ConfigProperty<>(CONFIG_FILE, "planet-pet-egg-cannot-break-block-below");
    public static final ConfigProperty<String> PLANET_PET_EGG_PICKUP_INVENTORY_FULL = new ConfigProperty<>(CONFIG_FILE, "planet-pet-egg-pickup-inventory-full");
    public static final ConfigProperty<String> PLANET_PET_EGG_PICKUP_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-pet-egg-pickup-success");
    public static final ConfigProperty<String> PLAYER_PET_NO_EMPTY_SLOT = new ConfigProperty<>(CONFIG_FILE, "player-pet-no-empty-slot");
    public static final ConfigProperty<String> PLAYER_PET_PUT_SLOT_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-pet-put-slot-success");
    public static final ConfigProperty<String> PLAYER_PET_SLOT_REMOVE_FULL_INV = new ConfigProperty<>(CONFIG_FILE, "player-pet-slot-remove-full-inv");
    public static final ConfigProperty<String> PLAYER_PET_SLOT_REMOVE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-pet-slot-remove-success");
    public static final ConfigProperty<String> PLAYER_PET_SUMMON_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-pet-summon-success");
    public static final ConfigProperty<String> PLAYER_PET_DESPAWN_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-pet-despawn-success");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_IMPL = new ConfigProperty<>(CONFIG_FILE, "player-pet-invalid-impl");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_TYPE = new ConfigProperty<>(CONFIG_FILE, "player-pet-invalid-type");
    public static final ConfigProperty<String> PLAYER_PET_INVALID_SKIN = new ConfigProperty<>(CONFIG_FILE, "player-pet-invalid-skin");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_SLOT_OCCUPIED = new ConfigProperty<>(CONFIG_FILE, "player-pet-skin-slot-occupied");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_INVALID_REMOVE_ITEM = new ConfigProperty<>(CONFIG_FILE, "player-pet-skin-invalid-remove-item");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_EQUIPPED = new ConfigProperty<>(CONFIG_FILE, "player-pet-skin-equipped");
    public static final ConfigProperty<String> PLAYER_PET_SKIN_UNEQUIPPED = new ConfigProperty<>(CONFIG_FILE, "player-pet-skin-unequipped");

    public static final ConfigProperty<String> PLAYER_HOME_SET = new ConfigProperty<>(CONFIG_FILE, "player-home-set");
    public static final ConfigProperty<String> PLAYER_NO_HOMES = new ConfigProperty<>(CONFIG_FILE, "player-no-homes");
    public static final ConfigProperty<String> PLAYER_HOME_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "player-home-not-found");
    public static final ConfigProperty<String> PLAYER_HOME_DELETED = new ConfigProperty<>(CONFIG_FILE, "player-home-deleted");
    public static final ConfigProperty<String> PLAYER_HOME_LIST = new ConfigProperty<>(CONFIG_FILE, "player-home-list");
    public static final ConfigProperty<String> PLAYER_HOME_LIST_ENTRY = new ConfigProperty<>(CONFIG_FILE, "player-home-list-entry");
    public static final ConfigProperty<String> PLAYER_HOME_ALREADY_EXISTS = new ConfigProperty<>(CONFIG_FILE, "player-home-already-exists");
    public static final ConfigProperty<String> PLAYER_HOMES_LIMIT_REACHED = new ConfigProperty<>(CONFIG_FILE, "player-homes-limit-reached");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_CANCEL = new ConfigProperty<>(CONFIG_FILE, "player-home-rename-cancel");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-home-rename-success");
    public static final ConfigProperty<String> PLAYER_HOME_RENAME_PROMPT = new ConfigProperty<>(CONFIG_FILE, "player-home-rename-prompt");
    public static final ConfigProperty<String> PLAYER_HOME_TELEPORT = new ConfigProperty<>(CONFIG_FILE, "player-home-teleport");

    public static final ConfigProperty<String> PLAYER_AFK_COMEBACK = new ConfigProperty<>(CONFIG_FILE, "player-afk-comeback");

    public static final ConfigProperty<String> UNKNOWN_PLAYER = new ConfigProperty<>(CONFIG_FILE, "unknown-player");
    public static final ConfigProperty<String> PLAYER_COMMAND_ONLY = new ConfigProperty<>(CONFIG_FILE, "player-command-only");

    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_EXPIRED = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-expired");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_DELETED = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-deleted");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_TAKE_INV_FULL = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-take-inv-full");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_TAKE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-take-success");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-shift-click-to-clear");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_ALREADY_EMPTY = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-already-empty");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_CLEARED = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-cleared");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_NOTIFY = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-notify");
    public static final ConfigProperty<String> PLAYER_LOST_ITEMS_NOT_EMPTY_NOTIFY = new ConfigProperty<>(CONFIG_FILE, "player-lost-items-not-empty-notify");

    public static final ConfigProperty<String> SHOP_NAME_INVALID = new ConfigProperty<>(CONFIG_FILE, "shop-name-invalid");

    public static final ConfigProperty<String> PLAYER_VAULT_LOCKED = new ConfigProperty<>(CONFIG_FILE, "player-vault-locked");

    public static final ConfigProperty<String> AUCTION_TYPE_FILTER = new ConfigProperty<>(CONFIG_FILE, "auction-type-filter");
    public static final ConfigProperty<String> AUCTION_NO_ITEMS_TO_CLAIM = new ConfigProperty<>(CONFIG_FILE, "auction-no-items-to-claim");
    public static final ConfigProperty<String> AUCTION_INVENTORY_FULL = new ConfigProperty<>(CONFIG_FILE, "auction-inventory-full");
    public static final ConfigProperty<String> AUCTION_NO_ITEM = new ConfigProperty<>(CONFIG_FILE, "auction-no-item");
    public static final ConfigProperty<String> AUCTION_ITEM_PURCHASED = new ConfigProperty<>(CONFIG_FILE, "auction-item-purchased");
    public static final ConfigProperty<String> AUCTION_PURCHASE_FAILED = new ConfigProperty<>(CONFIG_FILE, "auction-purchase-failed");
    public static final ConfigProperty<String> AUCTION_NOT_ENOUGH_MONEY = new ConfigProperty<>(CONFIG_FILE, "auction-not-enough-money");
    public static final ConfigProperty<String> AUCTION_ITEM_SOLD = new ConfigProperty<>(CONFIG_FILE, "auction-item-sold");
    public static final ConfigProperty<String> AUCTION_ITEM_CLAIMED = new ConfigProperty<>(CONFIG_FILE, "auction-item-claimed");
    public static final ConfigProperty<String> AUCTION_CLAIM_FAILED = new ConfigProperty<>(CONFIG_FILE, "auction-claim-failed");
    public static final ConfigProperty<String> AUCTION_CREATED = new ConfigProperty<>(CONFIG_FILE, "auction-created");
    public static final ConfigProperty<String> AUCTION_CANNOT_BUY_OWN = new ConfigProperty<>(CONFIG_FILE, "auction-cannot-buy-own");
    public static final ConfigProperty<String> AUCTION_MAX_REACHED = new ConfigProperty<>(CONFIG_FILE, "auction-max-reached");
    public static final ConfigProperty<String> AUCTION_INVALID_PRICE = new ConfigProperty<>(CONFIG_FILE, "auction-invalid-price");

    public static final ConfigProperty<String> TRADE_REQUEST_SENT = new ConfigProperty<>(CONFIG_FILE, "trade-request-sent");
    public static final ConfigProperty<String> TRADE_REQUEST_RECEIVED = new ConfigProperty<>(CONFIG_FILE, "trade-request-received");
    public static final ConfigProperty<String> TRADE_CANCELLED = new ConfigProperty<>(CONFIG_FILE, "trade-cancelled");
    public static final ConfigProperty<String> TRADE_SUCCESSFUL = new ConfigProperty<>(CONFIG_FILE, "trade-successful");
    public static final ConfigProperty<String> ALREADY_TRADING = new ConfigProperty<>(CONFIG_FILE, "already-trading");

    public static final ConfigProperty<String> NO_PLAYER_TO_REPLY = new ConfigProperty<>(CONFIG_FILE, "no-player-to-reply");
    public static final ConfigProperty<String> PLAYER_OFFLINE = new ConfigProperty<>(CONFIG_FILE, "player-offline");
    public static final ConfigProperty<String> MESSAGE_FILTERED = new ConfigProperty<>(CONFIG_FILE, "message-filtered");
    public static final ConfigProperty<String> PLAYER_ALREADY_BLOCKED = new ConfigProperty<>(CONFIG_FILE, "player-already-blocked");
    public static final ConfigProperty<String> PLAYER_BLOCKED = new ConfigProperty<>(CONFIG_FILE, "player-blocked");
    public static final ConfigProperty<String> PLAYER_NOT_BLOCKED = new ConfigProperty<>(CONFIG_FILE, "player-not-blocked");
    public static final ConfigProperty<String> PLAYER_UNBLOCKED = new ConfigProperty<>(CONFIG_FILE, "player-unblocked");
    public static final ConfigProperty<String> PLAYER_BLOCK_LIST = new ConfigProperty<>(CONFIG_FILE, "player-block-list");
    public static final ConfigProperty<String> PLAYER_BLOCK_LIST_CLEARED = new ConfigProperty<>(CONFIG_FILE, "player-block-list-cleared");
    public static final ConfigProperty<String> NO_ITEM_IN_HAND_CHAT = new ConfigProperty<>(CONFIG_FILE, "no-item-in-hand-chat");
    public static final ConfigProperty<String> TYPE_ANOTHER_PLAYER = new ConfigProperty<>(CONFIG_FILE, "type-another-player");

    public static final ConfigProperty<String> SEASON_END_KICK = new ConfigProperty<>(CONFIG_FILE, "season-end-kick");

    public static final ConfigProperty<String> CANNOT_PLACE_ORE_GENERATOR_HERE = new ConfigProperty<>(CONFIG_FILE, "cannot-place-ore-generator-here");
    public static final ConfigProperty<String> PLACED_ORE_GENERATOR = new ConfigProperty<>(CONFIG_FILE, "placed-ore-generator");
    public static final ConfigProperty<String> ORE_GENERATOR_BROKEN = new ConfigProperty<>(CONFIG_FILE, "ore-generator-broken");
    public static final ConfigProperty<String> MAXIMUM_ORE_GENERATORS_REACHED = new ConfigProperty<>(CONFIG_FILE, "maximum-ore-generators-reached");

    public static final ConfigProperty<String> POINTS_NOT_ENOUGH_MONEY = new ConfigProperty<>(CONFIG_FILE, "points-not-enough-money");
    public static final ConfigProperty<String> MAX_POINTS_PURCHASE_REACHED = new ConfigProperty<>(CONFIG_FILE, "max-points-purchase-reached");
    public static final ConfigProperty<String> BONUS_POINTS_PURCHASED = new ConfigProperty<>(CONFIG_FILE, "bonus-points-purchased");
    public static final ConfigProperty<String> TYPE_AMOUNT_POINTS_PURCHASE = new ConfigProperty<>(CONFIG_FILE, "type-amount-points-purchase");
    public static final ConfigProperty<String> BONUS_POINTS_PURCHASE_NOTIFY = new ConfigProperty<>(CONFIG_FILE, "bonus-points-purchase-notify");
}

