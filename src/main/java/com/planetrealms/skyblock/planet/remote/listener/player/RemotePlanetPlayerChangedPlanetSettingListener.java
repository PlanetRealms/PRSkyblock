package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.PlanetUtils;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPlayerChangedPlanetSettingEvent.class)
public class RemotePlanetPlayerChangedPlanetSettingListener implements PlanetEventSubscriber<RemotePlanetPlayerChangedPlanetSettingEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerChangedPlanetSettingEvent event) {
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
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not update planet setting for planet " + planetId + " because planet data is null in cache"
            );
            this.updateGuis(planetId);
            return;
        }

        final AbstractSetting<?> setting = planetData.getSettings().getSetting(settingImpl);

        if (planetManager.has(planetId)) {
            final PlanetInstance planetInstance = planetManager.get(planetId);
            if (planetInstance != null) {
                planetData.getSettings().setValueAndCallEvent(planetInstance, settingImpl, setting, event.getValue());
            } else {
                setting.setValue(event.getValue());
            }
        } else {
            setting.setValue(event.getValue());
        }

        notifyMembers(
                event.getMembers(),
                playerId,
                sound,
                settingImpl,
                event.getValueString()
        );
        this.updateGuis(planetId);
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
