package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerChangePlanetSettingEvent;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetPlayerChangePlanetSettingEvent.class)
public class ForwardPlanetPlayerChangePlanetSettingListener
        implements PlanetEventSubscriber<ForwardPlanetPlayerChangePlanetSettingEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetPlayerChangePlanetSettingEvent event) {
        final PlanetInstance planet = planetManager.get(event.getPlanetId());
        if (planet == null)
            return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final PlanetSettings settings = planet.getPlanetData().getSettings();
            final AbstractSetting<?> setting = settings.getSetting(event.getSetting());
            settings.setValueAndCallEvent(
                    planet,
                    event.getSetting(),
                    setting,
                    parseSettingValue(setting, event.getValueString())
            );
        }));
    }
    private static Object parseSettingValue(AbstractSetting<?> setting, String value) {
        if (setting instanceof BooleanSettings)
            return Boolean.parseBoolean(value);

        if (setting instanceof EnumSettings<?> enumSetting) {
            for (Enum<?> option : enumSetting.getEnumClass().getEnumConstants()) {
                if (option.toString().equals(value))
                    return option;
            }
        }

        throw new IllegalArgumentException("Unsupported planet setting value: " + value);
    }
}
