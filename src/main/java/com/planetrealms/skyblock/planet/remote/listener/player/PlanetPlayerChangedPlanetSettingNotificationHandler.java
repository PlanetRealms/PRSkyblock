package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetUtils;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangedPlanetSettingNotification;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Player feedback only. The remote setting value itself is synchronized by
 * PlanetDataUpdateNotification, never by editing a remote snapshot here.
 */
@PRNotificationListener(PlanetPlayerChangedPlanetSettingNotification.class)
@NotNullByDefault
public final class PlanetPlayerChangedPlanetSettingNotificationHandler
        implements NotificationHandler<PlanetPlayerChangedPlanetSettingNotification> {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void handle(PlanetPlayerChangedPlanetSettingNotification event) {
        taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
            notifyMembers(
                    event.getMembers(),
                    event.getPlayerId(),
                    event.getSound(),
                    event.getSetting(),
                    event.getValueString()
            );
            PlanetSettingsGUI.updateGUIsFor(event.getPlanetId());
        }));
    }

    public static void notifyMembers(
            Set<UUID> members,
            UUID playerId,
            PRSound sound,
            PlanetSettingImpl setting,
            String value
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);
        PlanetUtils.notifyLocalMembers(
                members,
                playerId,
                ColorUtils.color(
                        PRMessages.PLANET_SETTING_CHANGED_NOTIFY_MEMBERS.get(),
                        Placeholder.parsed("player", playerName),
                        Placeholder.parsed("setting", setting.name()),
                        Placeholder.parsed("value", value)
                ),
                sound
        );
    }
}
