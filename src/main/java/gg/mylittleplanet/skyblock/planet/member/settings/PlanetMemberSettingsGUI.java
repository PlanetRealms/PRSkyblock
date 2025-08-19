package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.player.member.RemotePlanetPlayerChangedMemberSettingListener.notifyMembers;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlanetMemberSettingsGUI extends ChestGui {
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane settingsPane = new OutlinePane(1, 1, 7, getSettingsHeight());

    private final PlanetData planetData;
    private final UUID planetMemberId;
    private final PlanetMember planetMember;

    public PlanetMemberSettingsGUI(@NotNull PlanetData planetData,
                                   @NotNull UUID planetMemberId,
                                   @NotNull PlanetMember planetMember) {
        super(getSettingsHeight() + 2, ComponentHolder.of(ColorUtils.color(
                planetData.getPlanetConfig().memberSettingsGUI().title()
        )));
        this.planetData = planetData;
        this.planetMemberId = planetMemberId;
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
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final AbstractSetting<?> setting = planetMember.getSetting(settingImpl);

            final Map<String, PlanetSettingState> stateMap = config.states();
            final String itemState = setting.getStringRepresentation();

            final PlanetSettingState state = stateMap.get(itemState);

            settingsPane.addItem(new GuiItem(state.builder().clone()
                    .builder()
                    .hideFlags()
                    .build(), event -> {
                event.setCancelled(true);

                final Player clicker = (Player) event.getWhoClicked();
                setting.setNextValue();

                final String memberName = playerManager.getPlayerNameById(planetMemberId);
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_MEMBER_SETTING_CHANGED.getValue(),
                        Placeholder.parsed("setting", settingImpl.name()),
                        Placeholder.parsed("value", setting.getStringRepresentation()),
                        Placeholder.parsed("player", memberName)
                ));
                final ConfigSound sound = state.clickSound();
                sound.play(clicker);

                final UUID clickerId = clicker.getUniqueId();

                notifyMembers(
                        planetData.getMembersUUIDs(true),
                        clickerId,
                        planetMemberId,
                        sound,
                        settingImpl,
                        setting.getStringRepresentation()
                );

                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetPlayerChangedMemberSettingEvent(
                        planetData.getPlanetId(),
                        clickerId,
                        planetMemberId,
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
