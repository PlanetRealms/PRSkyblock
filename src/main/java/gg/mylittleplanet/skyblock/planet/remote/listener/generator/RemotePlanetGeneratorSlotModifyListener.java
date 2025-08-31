package gg.mylittleplanet.skyblock.planet.remote.listener.generator;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlanetGeneratorSlotModifyEvent.class)
public class RemotePlanetGeneratorSlotModifyListener implements EventSubscriber<RemotePlanetGeneratorSlotModifyEvent> {

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEvent(@NotNull RemotePlanetGeneratorSlotModifyEvent event) throws Throwable {
        final PlanetData planetData = planetDataManager.getFromCache(event.getPlanetId());
        planetData.modifySlots(event.getOperation(), event.getSlots());
    }
}
