package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetUtils;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangedPlanetSettingNotification;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetPlayerChangedPlanetSettingNotification.class)
public class PlanetPlayerChangedPlanetSettingNotificationHandler implements NotificationHandler<PlanetPlayerChangedPlanetSettingNotification> {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void handle(@NotNull PlanetPlayerChangedPlanetSettingNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> this.handleOnMainThread(event)));
    }

    private void handleOnMainThread(@NotNull PlanetPlayerChangedPlanetSettingNotification event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetSettingImpl settingImpl = event.getSetting();
        final PRSound sound = event.getSound();

        // The authoritative state is distributed through PlanetDataUpdateNotification.
        // This notification only handles member messages and GUI refreshes.
        notifyMembers(
                event.getMembers(),
                playerId,
                sound,
                settingImpl,
                event.getValueString()
        );
        updateGuis(planetId);
    }

    private void updateGuis(UUID planetId) {
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                PlanetSettingsGUI.updateGUIsFor(planetId)
        ));
    }

    public static void notifyMembers(@NotNull Set<@NotNull UUID> members,
                                     @NotNull UUID playerId,
                                     @NotNull PRSound sound,
                                     @NotNull PlanetSettingImpl setting,
                                     @NotNull String value) {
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