package gg.mylittleplanet.skyblock.planet.remote.listener.player;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingsGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerChangedPlanetSettingEvent.class)
public class RemotePlanetPlayerChangedPlanetSettingListener implements EventSubscriber<RemotePlanetPlayerChangedPlanetSettingEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerChangedPlanetSettingEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetSettingImpl settingImpl = event.getSetting();

        if (!planetDataManager.has(planetId)) {
            notifyMembers(
                    event.getMembers(),
                    playerId,
                    event.getSound(),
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
        if (planetManager.has(planetId)) {
            final var planetInstance = planetManager.get(planetId);
            planetInstance.getPlanetData().getSettings().setValueAndCallEvent(planetInstance, settingImpl, setting, event.getValue());
        } else setting.setValue(event.getValue());

        notifyMembers(
                event.getMembers(),
                playerId,
                event.getSound(),
                settingImpl,
                event.getValueString()
        );
    }

    private void updateGuis(UUID planetId) {
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                PlanetSettingsGUI.updateGUIsFor(planetId)
        ));
    }

    // FIXME isn't this the same as in PlanetCmdUtils?
    public static void notifyMembers(@NotNull Set<@NotNull UUID> members,
                                     @NotNull UUID playerId,
                                     @NotNull ConfigSound sound,
                                     @NotNull PlanetSettingImpl setting,
                                     @NotNull String value) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        members.stream()
                .filter(member -> !member.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_SETTING_CHANGED_NOTIFY_MEMBERS.get(),
                            Placeholder.parsed("player", playerName),
                            Placeholder.parsed("setting", setting.name()),
                            Placeholder.parsed("value", value)
                    ));
                    sound.play(member);
                });
    }
}