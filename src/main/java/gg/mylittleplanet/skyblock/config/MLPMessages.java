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

    public static final ConfigProperty<String> UNEXPECTED_ERROR = new ConfigProperty<>(CONFIG_FILE, "unexpected-error");
    public static final ConfigProperty<String> UNKNOWN_PLANET = new ConfigProperty<>(CONFIG_FILE, "unknown-planet");
    public static final ConfigProperty<String> PLANET_NOT_CREATED = new ConfigProperty<>(CONFIG_FILE, "planet-not-created");
    public static final ConfigProperty<String> PLANET_CREATION_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-creation-success");
    public static final ConfigProperty<String> PLANET_TEMPLATE_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "planet-template-not-found");
    public static final ConfigProperty<String> PLANET_NO_COOP = new ConfigProperty<>(CONFIG_FILE, "planet-no-coop");
    public static final ConfigProperty<String> PLANET_ALREADY_EXISTS = new ConfigProperty<>(CONFIG_FILE, "planet-already-exists");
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
    public static final ConfigProperty<String> PLANET_DEINVITE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-deinvite-success");
    public static final ConfigProperty<String> PLANET_DEINVITE_NOTIFY_MEMBERS = new ConfigProperty<>(CONFIG_FILE, "planet-deinvite-notify-members");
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

    public static final ConfigProperty<String> PLANET_BIN_ITEM_EXPIRED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-expired");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_DELETED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-deleted");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_INV_FULL = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-take-inv-full");
    public static final ConfigProperty<String> PLANET_BIN_ITEM_TAKE_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-bin-item-take-success");
    public static final ConfigProperty<String> PLANET_BIN_SHIFT_CLICK_TO_CLEAR = new ConfigProperty<>(CONFIG_FILE, "planet-bin-shift-click-to-clear");
    public static final ConfigProperty<String> PLANET_BIN_ALREADY_EMPTY = new ConfigProperty<>(CONFIG_FILE, "planet-bin-already-empty");
    public static final ConfigProperty<String> PLANET_BIN_CLEARED = new ConfigProperty<>(CONFIG_FILE, "planet-bin-cleared");

    public static final ConfigProperty<String> UNKNOWN_PLAYER = new ConfigProperty<>(CONFIG_FILE, "unknown-player");
    public static final ConfigProperty<String> PLAYER_COMMAND_ONLY = new ConfigProperty<>(CONFIG_FILE, "player-command-only");

    public static final ConfigProperty<String> PLAYER_2FA_INVALID_CODE_FORMAT = new ConfigProperty<>(CONFIG_FILE, "player-2fa-invalid-code-format");
    public static final ConfigProperty<String> PLAYER_2FA_FULL_INV = new ConfigProperty<>(CONFIG_FILE, "player-2fa-full-inventory");
    public static final ConfigProperty<String> PLAYER_2FA_SETUP_START = new ConfigProperty<>(CONFIG_FILE, "player-2fa-setup-start");
    public static final ConfigProperty<String> PLAYER_2FA_SETUP_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-2fa-setup-success");
    public static final ConfigProperty<String> PLAYER_2FA_RECOVERY_CODES_LIST = new ConfigProperty<>(CONFIG_FILE, "player-2fa-recovery-codes-list");
    public static final ConfigProperty<String> PLAYER_2FA_RECOVERY_CODES_LIST_ENTRY = new ConfigProperty<>(CONFIG_FILE, "player-2fa-recovery-codes-list-entry");
    public static final ConfigProperty<String> PLAYER_2FA_ALREADY_SETUP = new ConfigProperty<>(CONFIG_FILE, "player-2fa-already-setup");
    public static final ConfigProperty<String> PLAYER_2FA_FAILED_TO_GENERATE_QR_CODE = new ConfigProperty<>(CONFIG_FILE, "player-2fa-failed-to-generate-qr-code");
    public static final ConfigProperty<String> PLAYER_2FA_NOT_ENABLED = new ConfigProperty<>(CONFIG_FILE, "player-2fa-not-enabled");
    public static final ConfigProperty<String> PLAYER_2FA_RECOVERY_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-2fa-recovery-success");
    public static final ConfigProperty<String> PLAYER_2FA_RECOVERY_FAILED = new ConfigProperty<>(CONFIG_FILE, "player-2fa-recovery-failed");
    public static final ConfigProperty<String> PLAYER_2FA_CANNOT_DISABLE = new ConfigProperty<>(CONFIG_FILE, "player-2fa-cannot-disable");
    public static final ConfigProperty<String> PLAYER_2FA_DISABLED = new ConfigProperty<>(CONFIG_FILE, "player-2fa-disabled");
    public static final ConfigProperty<String> PLAYER_2FA_INVALID_CODE = new ConfigProperty<>(CONFIG_FILE, "player-2fa-invalid-code");
    public static final ConfigProperty<String> PLAYER_2FA_VERIFY_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "player-2fa-verify-success");
    public static final ConfigProperty<String> PLAYER_2FA_ACTION_CANCELLED = new ConfigProperty<>(CONFIG_FILE, "player-2fa-action-cancelled");
    public static final ConfigProperty<String> PLAYER_2FA_VERIFY_TIMEOUT = new ConfigProperty<>(CONFIG_FILE, "player-2fa-verify-timeout");
}
