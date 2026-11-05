package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.communication.BackendCommunicator;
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
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.remote.listener.player.PlanetPlayerChangedPlanetSettingNotificationHandler.notifyMembers;

/**
 * Reads remote snapshots only; changes are applied exclusively on the planet's host.
 */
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
        this.settingsPane = new OutlinePane(9, getRows());
        this.settingsPane.applyMask(this.mask);
        addPane(Slot.fromIndex(0), settingsPane);
        addResolver(Placeholder.parsed("planet_owner", playerManager.getPlayerNameByIdSafe(planetId)));
        initialize();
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
        settingsPane.clear();
        fill();
        update();
    }

    @Override
    protected void fill() {
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final RemotePlanetData snapshot = getPlanetData(planetId);
            final String currentValue = snapshot.getSettings().getValueString(settingImpl);
            final PlanetSettingState state = config.states().get(currentValue);

            settingsPane.addItem(GuiButton.of(
                    state.builder().clone().builder().hideFlags(),
                    event -> {
                        event.setCancelled(true);
                        final Player clicker = (Player) event.getWhoClicked();
                        final RemotePlanetData planetData = getPlanetData(planetId);

                        final PlanetMemberSettingImpl memberPermission = settingImpl.getMemberPermission();
                        if (memberPermission != null && !PlanetMemberPermissionCheck.passPermissionCheck(
                                clicker,
                                planetData,
                                memberPermission
                        )) return;

                        final var click = event.getClick();
                        if (!click.isRightClick() && !click.isLeftClick())
                            return;

                        // Compute the desired value from a read-only snapshot, without mutating it.
                        final String nextValue = click.isRightClick()
                                ? planetData.getSettings().getNextValueString(settingImpl)
                                : planetData.getSettings().getPreviousValueString(settingImpl);

                        if (settingImpl == PlanetSettingImpl.PVP
                                && PlanetPVPMode.EVERYONE.toString().equals(nextValue)
                                && planetData.hasVisitors()) {
                            clicker.sendMessage(ColorUtils.color(PRMessages.PLANET_SETTING_CANNOT_ENABLE_PVP_WITH_VISITORS.get()));
                            sounds.get("planet-setting-cannot-enable-pvp-with-visitors").play(clicker);
                            return;
                        }

                        final PRSound sound = state.clickSound();
                        final UUID clickerId = clicker.getUniqueId();
                        final Consumer<String> onApplied = actualValue -> {
                            clicker.sendMessage(ColorUtils.color(
                                    PRMessages.PLANET_SETTING_CHANGED.get(),
                                    Placeholder.parsed("setting", settingImpl.name()),
                                    Placeholder.parsed("value", actualValue)
                            ));
                            sound.play(clicker);
                            notifyMembers(
                                    planetData.getMembersUUIDs(true),
                                    clickerId,
                                    sound,
                                    settingImpl,
                                    actualValue
                            );

                            final BackendCommunicator communicator = INSTANCE.getCommunicator();
                            communicator.broadcast(new PlanetPlayerChangedPlanetSettingNotification(
                                    planetData.getPlanetId(),
                                    clickerId,
                                    settingImpl,
                                    actualValue,
                                    planetData.getMembersUUIDs(true),
                                    sound
                            ));
                            updateGUIsFor(planetId);
                        };

                        // The planet host is the only place where mutable PlanetSettings exist.
                        if (planetManager.has(planetId)) {
                            final PlanetInstance planet = planetManager.get(planetId);
                            final PlanetSettings settings = planet.getPlanetData().getSettings();
                            final AbstractSetting<?> liveSetting = settings.getSetting(settingImpl);
                            if (click.isRightClick())
                                settings.setNextValueAndCallEvent(planet, settingImpl, liveSetting);
                            else
                                settings.setPreviousValueAndCallEvent(planet, settingImpl, liveSetting);

                            onApplied.accept(liveSetting.getStringRepresentation());
                            return;
                        }

                        final String hostServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (hostServer == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "No host found for planet setting change on " + planetId
                            );
                            return;
                        }

                        requestExecutor.forwardBoolean(
                                hostServer,
                                new PlanetPlayerChangePlanetSettingRequest(planetId, clickerId, settingImpl, nextValue),
                                DebugSourceImpl.PLANET_INSTANCE,
                                "planet setting " + settingImpl + " on planet " + planetId
                        ).whenComplete((applied, error) -> {
                            if (error != null || !Boolean.TRUE.equals(applied))
                                return;
                            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                    onApplied.accept(nextValue)
                            ));
                        });
                    }
            ));
        });
    }
}
