package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangedPlanetSettingNotification;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangePlanetSettingRequest;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.remote.listener.player.PlanetPlayerChangedPlanetSettingNotificationHandler.notifyMembers;

public class PlanetSettingsGUI extends ConfigChestGUI {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PlanetSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetSettingsConfigManager();
    private final OutlinePane settingsPane;
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @Getter
    private final UUID planetId;

    public PlanetSettingsGUI(@NotNull UUID planetId) {
        super("planet_settings");
        this.planetId = planetId;
        this.settingsPane = new OutlinePane(9, this.getRows());
        this.settingsPane.applyMask(this.mask);

        this.addPane(Slot.fromIndex(0), settingsPane);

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

            settingsPane.addItem(GuiButton.of(state.builder().clone()
                            .builder()
                            .hideFlags(),
                    event -> {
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
                            final PlanetPVPMode upcomingMode = (PlanetPVPMode) (click.isRightClick()
                                    ? setting.getNextValue()
                                    : setting.getPreviousValue()
                            );
                            if (upcomingMode == PlanetPVPMode.EVERYONE && planetData.hasVisitors()) {
                                clicker.sendMessage(ColorUtils.color(PRMessages.PLANET_SETTING_CANNOT_ENABLE_PVP_WITH_VISITORS.get()));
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
                                PRMessages.PLANET_SETTING_CHANGED.get(),
                                Placeholder.parsed("setting", settingImpl.name()),
                                Placeholder.parsed("value", setting.getStringRepresentation())
                        ));
                        final PRSound sound = state.clickSound();
                        sound.play(clicker);

                        notifyMembers(
                                planetData.getMembersUUIDs(true),
                                clickerId,
                                sound,
                                settingImpl,
                                setting.getStringRepresentation()
                        );

                        final BackendCommunicator communicator = INSTANCE.getCommunicator();
                        final String valueString = setting.getStringRepresentation();
                        final Runnable publish = () -> {
                            communicator.broadcast(new PlanetPlayerChangedPlanetSettingNotification(
                                    planetData.getPlanetId(),
                                    clickerId,
                                    settingImpl,
                                    valueString,
                                    planetData.getMembersUUIDs(true),
                                    sound
                            ));
                            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                    updateGUIsFor(planetData.getPlanetId())
                            ));
                        };

                        if (planetManager.has(planetId)) {
                            publish.run();
                        } else {
                            final String hostServer = remotePlanetManager.getServerByPlanetId(planetId);
                            if (hostServer == null) {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        "No host found for planet setting change on " + planetId
                                );
                                return;
                            }

                            this.requestExecutor.forwardBoolean(
                                    hostServer,
                                    new PlanetPlayerChangePlanetSettingRequest(
                                            planetId,
                                            clickerId,
                                            settingImpl,
                                            valueString
                                    ),
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "planet setting " + settingImpl + " on planet " + planetId
                            ).whenComplete((applied, error) -> {
                                if (error == null && Boolean.TRUE.equals(applied)) {
                                    publish.run();
                                }
                            });
                        }
                    }));
        });
    }
}
