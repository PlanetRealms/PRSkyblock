package com.planetrealms.skyblock.planet.remote.listener.player;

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

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPlayerChangePlanetSettingEvent.class)
public class ForwardPlanetPlayerChangePlanetSettingHandler
        implements RequestHandler<ForwardPlanetPlayerChangePlanetSettingEvent, Boolean> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPlayerChangePlanetSettingEvent request) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                final PlanetInstance planet = this.planetManager.get(request.getPlanetId());
                if (planet == null) {
                    result.complete(false);
                    return;
                }

                final PlanetSettings settings = planet.getPlanetData().getSettings();
                final AbstractSetting<?> setting = settings.getSetting(request.getSetting());
                settings.setValueAndCallEvent(
                        planet,
                        request.getSetting(),
                        setting,
                        parseSettingValue(setting, request.getValueString())
                );
                result.complete(true);
            } catch (Exception error) {
                result.completeExceptionally(error);
            }
        }));
        return result;
    }

    private static Object parseSettingValue(AbstractSetting<?> setting, String value) {
        if (setting instanceof BooleanSettings) {
            return Boolean.parseBoolean(value);
        }

        if (setting instanceof EnumSettings<?> enumSetting) {
            for (Enum<?> option : enumSetting.getEnumClass().getEnumConstants()) {
                if (option.toString().equals(value)) {
                    return option;
                }
            }
        }
        throw new IllegalArgumentException("Unsupported planet setting value: " + value);
    }
}
