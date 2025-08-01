package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.IF.adventuresupport.StringHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetMemberSettingsGUI extends ChestGui {
    private final PlanetMemberSettingsConfigManager settingsConfigManager = MLPSkyblock.INSTANCE.getPlanetMemberSettingsConfigManager();
    private final OutlinePane settingsPane = new OutlinePane(1, 1, 7, getSettingsHeight());

    private final PlanetInstance planetInstance;
    private final PlanetData planetData;
    private final PlanetMember planetMember;

    public PlanetMemberSettingsGUI(@NotNull PlanetInstance planetInstance, @NotNull PlanetMember planetMember) {
        super(getSettingsHeight() + 2, StringHolder.of("Planet Settings"));
        this.planetInstance = planetInstance;
        this.planetData = planetInstance.getPlanetData();
        this.planetMember = planetMember;
        this.initialize();
    }

    private static int getSettingsHeight() {
        final int settings = PlanetSettingImpl.values().length;
        final int result = (int) Math.ceil((double) settings / 9);
        if (result >= 4)
            throw new IllegalStateException("Too many settings to displayItem! Contact the developer.");
        return result;
    }

    private void repopulate() {
        settingsPane.clear();
        this.initialize();
        this.update();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.setSettingButtons();
        this.addPane(settingsPane);
    }

    private void setSettingButtons() {
        System.out.println("SETTINGS " + planetMember.getSettings().entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue().getStringRepresentation())
                .toList()
        );
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final AbstractSetting<?> setting = planetMember.getSetting(settingImpl);

            final Map<String, PlanetSettingState> stateMap = config.states();
            final String itemState = setting.getStringRepresentation();

            final PlanetSettingState state = stateMap.get(itemState);

            settingsPane.addItem(new GuiItem(state.builder().build(), event -> {
                event.setCancelled(true);

                final Player clicker = (Player) event.getWhoClicked();
                setting.setNextValue();

                final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

                state.clickSound().play(clicker);
                this.repopulate();
            }));
        });
    }
}
