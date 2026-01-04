package gg.mylittleplanet.skyblock.logger;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Enum representing various debug sources within the MLPSkyblock plugin which might need to be logged or debugged.
 *
 * @implNote There should preferably be as much separation of concerns as possible, so each source should represent a distinct module or feature.
 * Try to avoid combining multiple functionalities into a single sourc.
 */
@RequiredArgsConstructor
@Getter
public enum DebugSource implements gg.mylittleplanet.commons.logger.DebugSource {
    ABILITY("ability"),
    CUSTOM_ACTION("custom_action"),
    REMOTE_EVENT_BUS("remote_event_bus"),
    LEADERBOARDS("leaderboards"),
    LOOT_EVENT("loot_event"),
    METEOR("meteor"),
    PLANET_CROPS("planet_crops"),
    PLANET_DATA("planet_data"),
    PLANET_EVENTS("planet_events"),
    PLANET_INSTANCE("planet_instance"),
    PLANET_ACTION("planet_action"),
    PLANET_CONFIG("planet_config"),
    PLANET_SKILLS("planet_skills"),
    PLANET_UPGRADES("planet_upgrades"),
    PLANET_WORLD("planet_world"),
    PLANET_BANK("planet_bank"),
    PLANET_COMMANDS("planet_commands"),
    PLAYER_TP("player_tp"),
    OFFLINE_PLAYER_TP("offline_player_tp"),
    PLAYER_DATA("player_data"),
    PLAYER_ECONOMY("player_economy"),
    PLAYER_HOMES("player_homes"),
    PROXY_BACKEND_BOUND("proxy_backend_bound"),
    TICK_LOAD_DISTRIBUTOR("tick_load_distributor"),
    RABBITMQ("rabbitmq"),
    KIT("kit"),
    MENU("menu"),
    ITEM_WORTH("item_worth"),
    UNKNOWN("unknown"),
    REFLECTION("reflection"),
    PLANET_VISITORS("planet_visitors");

    private final @NotNull String id;
}
