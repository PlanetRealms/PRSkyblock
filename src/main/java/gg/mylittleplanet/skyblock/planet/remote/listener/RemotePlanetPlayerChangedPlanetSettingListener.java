package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@MLPRemoteListener(eventType = RemotePlanetPlayerChangedPlanetSettingEvent.class)
public class RemotePlanetPlayerChangedPlanetSettingListener implements EventSubscriber<RemotePlanetPlayerChangedPlanetSettingEvent> {
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = MLPSkyblock.INSTANCE.getPlayerManager();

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
            return;
        }

        final PlanetData planetData = planetDataManager.get(planetId);

        // we want to update the value here so it's up to date with the data from the remote server
        // where the change was initiated from
        final AbstractSetting setting = planetData.getSetting(settingImpl);
        setting.setValue(event.getValue());

        notifyMembers(
                event.getMembers(),
                playerId,
                event.getSound(),
                settingImpl,
                event.getValueString()
        );
    }

    public static void notifyMembers(@NotNull Set<@NotNull UUID> members,
                                     @NotNull UUID playerId,
                                     @NotNull ConfigSound sound,
                                     @NotNull PlanetSettingImpl setting,
                                     @NotNull String value) {
        final String playerName = PLAYER_MANAGER.getPlayerNameById(playerId);

        members.stream()
                .filter(member -> !member.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_SETTING_CHANGED_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", playerName),
                            Placeholder.parsed("setting", setting.name()),
                            Placeholder.parsed("value", value)
                    ));
                    sound.play(member);
                });
    }
}