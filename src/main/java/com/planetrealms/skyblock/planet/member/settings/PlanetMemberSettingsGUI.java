package com.planetrealms.skyblock.planet.member.settings;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.gui.type.util.Gui;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetMember;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangedMemberSettingNotification;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.setttings.type.SettingView;
import com.planetrealms.skyblock.planet.member.PlanetMemberSettingService;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.task.TaskScheduler;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.remote.listener.player.member.PlanetPlayerChangedMemberSettingNotificationHandler.notifyMembers;

public class PlanetMemberSettingsGUI extends ConfigChestGUI {
    private final PlanetMemberSettingService settingService = INSTANCE.getPlanetMemberSettingService();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    private final StaticPane settingsPane;

    @Getter
    private final UUID planetId;
    @Getter
    private final UUID planetMemberId;

    public PlanetMemberSettingsGUI(@NotNull UUID planetId,
                                   @NotNull UUID planetMemberId) {
        super("planet_member_settings");

        this.settingsPane = new StaticPane(9, this.getRows());

        this.planetId = planetId;
        this.planetMemberId = planetMemberId;

        this.addPane(Slot.fromIndex(0), this.settingsPane);

        this.addResolver(Placeholder.parsed("player", INSTANCE.getPlayerManager().getPlayerNameByIdSafe(planetMemberId)));

        this.initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, true);
    }

    private @Nullable RemotePlanetMember getMember() {
        final Map<UUID, RemotePlanetMember> members = getPlanetData(planetId).getMembers();
        return members.getOrDefault(planetMemberId, null);
    }

    public static void updateGUIsFor(@NotNull UUID memberId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .map(Gui::getGui)
                .filter(PlanetMemberSettingsGUI.class::isInstance)
                .map(PlanetMemberSettingsGUI.class::cast)
                .filter(gui -> gui.getPlanetMemberId().equals(memberId))
                .forEach(PlanetMemberSettingsGUI::reload);
    }

    public static void updateGUIsForPlanet(@NotNull UUID planetId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .map(Gui::getGui)
                .filter(PlanetMemberSettingsGUI.class::isInstance)
                .map(PlanetMemberSettingsGUI.class::cast)
                .filter(gui -> gui.getPlanetId().equals(planetId))
                .forEach(PlanetMemberSettingsGUI::reload);
    }

    public void reload() {
        this.fill();
        this.update();
    }

    @Override
    protected void fill() {
        this.settingsPane.clear();

        this.settingsConfigManager.getMap().forEach((settingImpl, config) -> {
            final int[] slots = config.slot();
            if (slots == null || slots.length == 0) {
                DEBUG_LOGGER.error(DebugSourceImpl.CONFIG, "No slots configured for planet member setting " + settingImpl);
                return;
            }

            final RemotePlanetMember member = this.getMember();
            if (member == null) {
                this.getViewers().forEach(viewer ->
                        viewer.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                );
                return;
            }

            final SettingView<?> setting = member.settings().getSetting(settingImpl);
            final Map<String, PlanetSettingState> stateMap = config.states();
            final PlanetSettingState state = stateMap.get(setting.getStringRepresentation());

            final GuiItem button = GuiButton.of(
                    state.builder().clone().builder().hideFlags(),
                    event -> {
                        event.setCancelled(true);
                        final Player clicker = (Player) event.getWhoClicked();
                        final UUID clickerId = clicker.getUniqueId();
                        final RemotePlanetData planetData = getPlanetData(planetId);
                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                clicker,
                                planetData,
                                PlanetMemberSettingImpl.MANAGE_PERMISSIONS
                        ))
                            return;

                        // This is a read-only snapshot; getStringRepresentation() is
                        // the current value, so serialize the requested next value instead.
                        final String valueString = setting.getNextValue().toString();

                        final String hostServer = INSTANCE.getPlanetManager().has(planetId)
                                ? INSTANCE.getServerId()
                                : remotePlanetManager.getServerByPlanetId(planetId);
                        if (hostServer == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "No host found for planet member setting change on " + planetId
                            );
                            return;
                        }

                        final PRSound sound = state.clickSound();

                        settingService.change(
                                hostServer,
                                planetId,
                                clickerId,
                                planetMemberId,
                                settingImpl,
                                valueString
                        ).whenComplete((applied, error) -> {
                            if (error != null || !Boolean.TRUE.equals(applied))
                                return;

                            taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                clicker.sendMessage(ColorUtils.color(
                                        PRMessages.PLANET_MEMBER_SETTING_CHANGED.get(),
                                        Placeholder.parsed("setting", settingImpl.name()),
                                        Placeholder.parsed("value", valueString),
                                        Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(planetMemberId))
                                ));
                                sound.play(clicker);
                                notifyMembers(
                                        planetData.getMembersUUIDs(true),
                                        clickerId,
                                        planetMemberId,
                                        sound,
                                        settingImpl,
                                        valueString
                                );

                                INSTANCE.getCommunicator().broadcast(
                                        new PlanetPlayerChangedMemberSettingNotification(
                                                planetId,
                                                clickerId,
                                                planetMemberId,
                                                settingImpl,
                                                valueString,
                                                planetData.getMembersUUIDs(true),
                                                sound
                                        )
                                );
                                updateGUIsFor(planetMemberId);
                            }));
                        });
                    }
            );
            for (int slot : slots) {
                if (slot < 0 || slot >= this.getRows() * 9
                        || this.settingsPane.getItem(Slot.fromIndex(slot)) != null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.CONFIG,
                            "Invalid or duplicate slot " + slot + " for planet member setting " + settingImpl
                    );
                    continue;
                }
                this.settingsPane.addItem(button, Slot.fromIndex(slot));
            }
        });
    }
}
