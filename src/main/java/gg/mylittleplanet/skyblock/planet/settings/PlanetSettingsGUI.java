package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.RemotePlanetPlayerChangedPlanetSettingListener.notifyMembers;

// FIXME the gui is not being updated. Not locally and not remotely
// FIXME GUI IS BROKEN
public class PlanetSettingsGUI extends ConfigChestInventory {
    private final PlanetSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetSettingsConfigManager();
    private final OutlinePane settingsPane;
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Getter
    private final UUID planetId;

    public PlanetSettingsGUI(@NotNull UUID planetId) {
        super(
                "planet_settings",
                Placeholder.parsed(
                        "title",
                        getPlanetData(planetId).getPlanetConfig().planetSettingsGUI().title()
                )
        );
        this.planetId = planetId;
        this.settingsPane = new OutlinePane(0, 0, 9, this.getRows());

        this.addPane(settingsPane);
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId);
    }

    public static void updateGUIsFor(@NotNull UUID planetId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PlanetSettingsGUI)
                .map(inv -> (PlanetSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetId().equals(planetId))
                .forEach(PlanetSettingsGUI::reload);
    }

    public void reload() {
        this.settingsPane.clear();
        this.update();
    }

    @Override
    protected void fill() {
        this.setSettingButtons();
    }

    private void setSettingButtons() {
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final AbstractSetting<?> setting = getPlanetData(planetId).getSettings().getSetting(settingImpl);

            final Map<String, PlanetSettingState> stateMap = config.states();
            final String itemState = setting.getStringRepresentation();

            final PlanetSettingState state = stateMap.get(itemState);

            settingsPane.addItem(new GuiItem(state.builder().clone()
                    .builder()
                    .hideFlags()
                    .build(), event -> {
                event.setCancelled(true);

                final RemotePlanetData planetData = getPlanetData(planetId);
                final Player clicker = (Player) event.getWhoClicked();
                final UUID clickerId = clicker.getUniqueId();

                final PlanetMemberSettingImpl memberPermission = settingImpl.getMemberPermission();
                if (memberPermission != null) {
                    final RemotePlanetMember member = planetData.getMembers().get(clickerId);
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

                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

                String targetServer = remotePlanetManager.getServerByPlanetId(planetData.getPlanetId());
                if (targetServer == null)
                    targetServer = INSTANCE.getServerId();
                remoteEventBus.post(new RemotePlanetDataUpdateEvent(targetServer, planetData));

                remoteEventBus.post(new RemotePlanetPlayerChangedPlanetSettingEvent(
                        planetData.getPlanetId(),
                        clicker.getUniqueId(),
                        settingImpl,
                        setting.getValue(),
                        setting.getStringRepresentation(),
                        planetData.getMembersUUIDs(true),
                        sound
                ));

                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlanetSettingsGUI(this.planetId).show(event.getWhoClicked())
                ));
            }));
        });
    }
}
