package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerChangedPlanetSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.player.RemotePlanetPlayerChangedPlanetSettingListener.notifyMembers;

public class PlanetSettingsGUI extends ConfigChestGUI {
    private final PlanetSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetSettingsConfigManager();
    private final OutlinePane settingsPane;
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Getter
    private final UUID planetId;

    public PlanetSettingsGUI(@NotNull UUID planetId) {
        super("planet_settings");
        this.planetId = planetId;
        this.settingsPane = new OutlinePane(0, 0, 9, this.getRows());
        this.settingsPane.applyMask(this.mask);

        this.addPane(settingsPane);

        final String ownerName = this.playerManager.getPlayerNameByIdSafe(planetId);
        this.addResolver(Placeholder.parsed("planet_owner", ownerName));

        this.initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, true);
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
        this.fill();
        this.update();
    }

    @Override
    protected void fill() {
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
                if (memberPermission != null && !PlanetMemberPermissionCheck.passPermissionCheck(clicker, planetData, memberPermission))
                    return;

                final var click = event.getClick();
                // allow to change to PVP enabled only if there are no visitors on the planet
                if (settingImpl == PlanetSettingImpl.PVP) {
                    System.out.println("PVP setting change requested by " + clicker.getName());
                    final PlanetPVPMode upcomingMode = (PlanetPVPMode) (click.isRightClick()
                            ? setting.getNextValue()
                            : setting.getPreviousValue()
                    );
                    System.out.println("UPCOMING MODE = " + upcomingMode);
                    System.out.println("HAS VISITORS = " + planetData.hasVisitors());
                    if (upcomingMode == PlanetPVPMode.EVERYONE && planetData.hasVisitors()) {
                        clicker.sendMessage(ColorUtils.color(MLPMessages.PLANET_SETTING_CANNOT_ENABLE_PVP_WITH_VISITORS.get()));
                        sounds.get("planet-setting-cannot-enable-pvp-with-visitors").play(clicker);
                        return;
                    }
                }

                // call event on local planet instance
                if (planetManager.has(planetId)) {
                    final PlanetInstance planetInstance = planetManager.get(planetId);
                    final var settings = planetInstance.getPlanetData().getSettings();
                    if (click.isRightClick())
                        settings.setNextValueAndCallEvent(planetInstance, settingImpl, setting);
                    else if (click.isLeftClick())
                        settings.setPreviousValueAndCallEvent(planetInstance, settingImpl, setting);
                } else {
                    if (click.isRightClick())
                        setting.setNextValue();
                    else if (click.isLeftClick())
                        setting.setPreviousValue();
                }

                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SETTING_CHANGED.get(),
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

                // kind of a workaround, since if the planet is on a remote server but we are modifying it here
                // we want to send the event as if it was sent from the server where the planet is located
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
                        updateGUIsFor(planetData.getPlanetId())
                ));
            }));
        });
    }
}
