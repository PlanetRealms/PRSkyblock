package gg.mylittleplanet.skyblock.planet.remote.listener.generator;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetGeneratorSlotModifyEvent.class)
public class RemotePlanetGeneratorSlotModifyListener implements PlanetEventSubscriber<RemotePlanetGeneratorSlotModifyEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetGeneratorSlotModifyEvent event) {
        final PlanetData planetData = planetDataManager.getFromCache(event.getPlanetId());
        planetData.modifySlots(event.getOperation(), event.getSlots());
    }
}
