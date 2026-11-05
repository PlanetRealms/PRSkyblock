package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangedPlanetSettingNotification;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.setttings.type.SettingView;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.task.TaskScheduler;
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
    private final PlanetSettingService settingService = INSTANCE.getPlanetSettingService();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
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
            final SettingView<?> setting = getPlanetData(planetId).getSettings().getSetting(settingImpl);
            final Map<String, PlanetSettingState> stateMap = config.states();
            final PlanetSettingState state = stateMap.get(setting.getStringRepresentation());

            settingsPane.addItem(GuiButton.of(
                    state.builder().clone().builder().hideFlags(),
                    event -> {
                        event.setCancelled(true);

                        final Player clicker = (Player) event.getWhoClicked();
                        final UUID clickerId = clicker.getUniqueId();
                        final RemotePlanetData planetData = getPlanetData(planetId);

                        final PlanetMemberSettingImpl permission = settingImpl.getMemberPermission();
                        if (permission != null && !PlanetMemberPermissionCheck.passPermissionCheck(
                                clicker,
                                planetData,
                                permission
                        ))
                            return;

                        final var click = event.getClick();
                        final Object requestedValue = click.isRightClick()
                                ? setting.getNextValue()
                                : click.isLeftClick() ? setting.getPreviousValue() : null;
                        if (requestedValue == null)
                            return;

                        if (settingImpl == PlanetSettingImpl.PVP
                                && requestedValue == PlanetPVPMode.EVERYONE
                                && planetData.hasVisitors()) {
                            clicker.sendMessage(ColorUtils.color(
                                    PRMessages.PLANET_SETTING_CANNOT_ENABLE_PVP_WITH_VISITORS.get()
                            ));
                            sounds.get("planet-setting-cannot-enable-pvp-with-visitors").play(clicker);
                            return;
                        }

                        final String hostServer = planetManager.has(planetId)
                                ? INSTANCE.getServerId()
                                : remotePlanetManager.getServerByPlanetId(planetId);
                        if (hostServer == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "No host found for planet setting change on " + planetId
                            );
                            return;
                        }

                        final String newValue = requestedValue.toString();
                        final PRSound sound = state.clickSound();
                        settingService.change(
                                hostServer,
                                planetId,
                                clickerId,
                                settingImpl,
                                newValue
                        ).whenComplete((applied, error) -> {
                            if (error != null || !Boolean.TRUE.equals(applied))
                                return;

                            taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                clicker.sendMessage(ColorUtils.color(
                                        PRMessages.PLANET_SETTING_CHANGED.get(),
                                        Placeholder.parsed("setting", settingImpl.name()),
                                        Placeholder.parsed("value", newValue)
                                ));
                                sound.play(clicker);
                                notifyMembers(
                                        planetData.getMembersUUIDs(true),
                                        clickerId,
                                        sound,
                                        settingImpl,
                                        newValue
                                );

                                INSTANCE.getCommunicator().broadcast(
                                        new PlanetPlayerChangedPlanetSettingNotification(
                                                planetId,
                                                clickerId,
                                                settingImpl,
                                                newValue,
                                                planetData.getMembersUUIDs(true),
                                                sound
                                        )
                                );
                                updateGUIsFor(planetId);
                            }));
                        });
                    }
            ));
        });
    }
}
