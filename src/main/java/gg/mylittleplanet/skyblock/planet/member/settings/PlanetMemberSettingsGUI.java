package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.CustomChestInventory;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.player.member.RemotePlanetPlayerChangedMemberSettingListener.notifyMembers;

public class PlanetMemberSettingsGUI extends CustomChestInventory {
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane settingsPane;

    private final PlanetData planetData;
    private final UUID planetMemberId;
    private final PlanetMember planetMember;

    public PlanetMemberSettingsGUI(@NotNull PlanetData planetData,
                                   @NotNull UUID planetMemberId,
                                   @NotNull PlanetMember planetMember) {
        super("planet_member_settings", Placeholder.parsed("title", planetData.getPlanetConfig().memberSettingsGUI().title()
                .replace("<player>", INSTANCE.getPlayerManager().getPlayerNameById(planetMemberId))));

        this.settingsPane = new OutlinePane(0, 0, 9, this.getRows());
        this.settingsPane.applyMask(this.mask);

        this.planetData = planetData;
        this.planetMemberId = planetMemberId;
        this.planetMember = planetMember;
    }

    @Override
    protected void fill() {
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

                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlanetMemberSettingsGUI(this.planetData, this.planetMemberId, this.planetMember)
                                .show(event.getWhoClicked())));
            }));
        });
    }
}
