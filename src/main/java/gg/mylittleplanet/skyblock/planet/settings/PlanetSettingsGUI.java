package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.planet.remote.listener.RemotePlanetPlayerChangedPlanetSettingListener.notifyMembers;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlanetSettingsGUI extends ChestGui {
    private final PlanetSettingsConfigManager settingsConfigManager = MLPSkyblock.INSTANCE.getPlanetSettingsConfigManager();
    private final OutlinePane settingsPane = new OutlinePane(1, 1, 7, getSettingsHeight());

    private final PlanetInstance planetInstance;
    private final PlanetData planetData;

    public PlanetSettingsGUI(@NotNull PlanetInstance planetInstance) {
        super(getSettingsHeight() + 2, ComponentHolder.of(ColorUtils.color(
                planetInstance.getPlanetData().getPlanetConfig().planetSettingsGUI().title()
        )));
        this.planetInstance = planetInstance;
        this.planetData = planetInstance.getPlanetData();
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
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final AbstractSetting<?> setting = planetData.getSetting(settingImpl);

            final Map<String, PlanetSettingState> stateMap = config.states();
            final String itemState = setting.getStringRepresentation();

            final PlanetSettingState state = stateMap.get(itemState);

            settingsPane.addItem(new GuiItem(state.builder().clone()
                    .builder()
                    .hideFlags()
                    .build(), event -> {
                event.setCancelled(true);

                final Player clicker = (Player) event.getWhoClicked();
                final UUID clickerId = clicker.getUniqueId();

                final PlanetMemberSettingImpl memberPermission = settingImpl.getMemberPermission();
                if (memberPermission != null) {
                    final PlanetMember member = planetData.getMembers().get(clickerId);
                    if (member == null
                            || !PlanetMemberPermissionCheck.passPermissionCheck(clicker, planetData, memberPermission)
                    ) return;
                }

                setting.setNextValue();

                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SETTING_CHANGED.getValue(),
                        Placeholder.parsed("setting", settingImpl.name()),
                        Placeholder.parsed("value", setting.getStringRepresentation())
                ));
                final ConfigSound sound = state.clickSound();
                sound.play(clicker);

                notifyMembers(
                        planetData.getMembersUUIDs(true),
                        clickerId,
                        sound,
                        settingImpl,
                        setting.getStringRepresentation()
                );

                final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetPlayerChangedPlanetSettingEvent(
                        planetData.getPlanetId(),
                        clicker.getUniqueId(),
                        settingImpl,
                        setting.getValue(),
                        setting.getStringRepresentation(),
                        planetData.getMembersUUIDs(true),
                        sound
                ));

                this.repopulate();
            }));
        });
    }
}
