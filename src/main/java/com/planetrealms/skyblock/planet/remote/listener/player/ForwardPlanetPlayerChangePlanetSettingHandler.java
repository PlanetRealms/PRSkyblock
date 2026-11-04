package com.planetrealms.skyblock.planet.remote.listener.player;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerChangePlanetSettingEvent;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPlayerChangePlanetSettingEvent.class)
public class ForwardPlanetPlayerChangePlanetSettingHandler
        implements RequestHandler<ForwardPlanetPlayerChangePlanetSettingEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPlayerChangePlanetSettingEvent request) {
        try {
            this.execute(request);
            return CompletableFuture.completedFuture(true);
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    private void execute(@NotNull ForwardPlanetPlayerChangePlanetSettingEvent event) {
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
