package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.PlanetUtils;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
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
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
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

        if (!planetDataManager.has(planetId)) {
            notifyMembers(
                    event.getMembers(),
                    playerId,
                    sound,
                    settingImpl,
                    event.getValueString()
            );
            this.updateGuis(planetId);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);

        final var setting = planetData.getSettings().getSetting(settingImpl);

        // we want to update the value here so it's up to date with the data from the remote server
        // where the change was initiated from

        // we also want to call the event on the local server
//        if (planetManager.has(planetId)) {
//            final var planetInstance = planetManager.get(planetId);
//            planetInstance.getPlanetData().getSettings().setValueAndCallEvent(planetInstance, settingImpl, setting, event.getValue());
//            // FIXME WE NEED TO REMOVE THE PLANET SETTINGS SO THAT WE DON'T HAVE THE EXACT SAME CLASS IN THE REMOTE DATA AND WE CANNOT CHANGE IT THERE! SOMETHING LIKE THE PlanetUpgradeView class
//        } else setting.setValue(event.getValue());

        notifyMembers(
                event.getMembers(),
                playerId,
                sound,
                settingImpl,
                event.getValueString()
        );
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