package com.planetrealms.skyblock.planet.member.settings;

import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetMember;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangedMemberSettingNotification;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import com.planetrealms.skyblock.planet.remote.listener.player.member.PlanetPlayerChangeMemberSettingRequestHandler;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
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

/**
 * Remote permission snapshots cannot be modified; changes must be confirmed by the host.
 */
public class PlanetMemberSettingsGUI extends ConfigChestGUI {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final OutlinePane settingsPane;

    @Getter private final UUID planetId;
    @Getter private final UUID planetMemberId;

    public PlanetMemberSettingsGUI(@NotNull UUID planetId, @NotNull UUID planetMemberId) {
        super("planet_member_settings");
        this.settingsPane = new OutlinePane(9, getRows());
        this.settingsPane.applyMask(this.mask);
        this.planetId = planetId;
        this.planetMemberId = planetMemberId;
        addPane(Slot.fromIndex(0), settingsPane);
        addResolver(Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(planetMemberId)));
        initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, true);
    }

    private @Nullable RemotePlanetMember getMember() {
        final Map<UUID, RemotePlanetMember> members = getPlanetData(planetId).getMembers();
        return members.get(planetMemberId);
    }

    public static void updateGUIsFor(@NotNull UUID memberId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PlanetMemberSettingsGUI)
                .map(inv -> (PlanetMemberSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetMemberId().equals(memberId))
                .forEach(PlanetMemberSettingsGUI::reload);
    }

    public static void updateGUIsForPlanet(@NotNull UUID planetId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PlanetMemberSettingsGUI)
                .map(inv -> (PlanetMemberSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetId().equals(planetId))
                .forEach(PlanetMemberSettingsGUI::reload);
    }

    public void reload() {
        settingsPane.clear();
        fill();
        update();
    }

    @Override
    protected void fill() {
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            final RemotePlanetMember member = getMember();
            if (member == null) {
                getViewers().forEach(viewer -> viewer.closeInventory(InventoryCloseEvent.Reason.PLUGIN));
                return;
            }

            final String current = member.settings().getValueString(settingImpl);
            final PlanetSettingState state = config.states().get(current);
            settingsPane.addItem(GuiButton.of(
                    state.builder().clone().builder().hideFlags(),
                    event -> {
                        event.setCancelled(true);
                        final Player clicker = (Player) event.getWhoClicked();
                        final RemotePlanetData planetData = getPlanetData(planetId);
                        final RemotePlanetMember updatedMember = planetData.getMembers().get(planetMemberId);
                        if (updatedMember == null)
                            return;

                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                clicker,
                                planetData,
                                PlanetMemberSettingImpl.MANAGE_PERMISSIONS
                        )) return;

                        final boolean nextValue = !updatedMember.settings().getValue(settingImpl);
                        final String valueString = Boolean.toString(nextValue);
                        final UUID clickerId = clicker.getUniqueId();
                        final PRSound sound = state.clickSound();
                        final var request = new PlanetPlayerChangeMemberSettingRequest(
                                planetId,
                                clickerId,
                                planetMemberId,
                                settingImpl,
                                nextValue
                        );
                        final Runnable onApplied = () -> {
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

                            final BackendCommunicator communicator = INSTANCE.getCommunicator();
                            communicator.broadcast(new PlanetPlayerChangedMemberSettingNotification(
                                    planetId,
                                    clickerId,
                                    planetMemberId,
                                    settingImpl,
                                    valueString,
                                    planetData.getMembersUUIDs(true),
                                    sound
                            ));
                            updateGUIsFor(planetMemberId);
                        };

                        if (INSTANCE.getPlanetManager().has(planetId)) {
                            new PlanetPlayerChangeMemberSettingRequestHandler().handle(request)
                                    .whenComplete((applied, error) -> {
                                        if (error == null && Boolean.TRUE.equals(applied))
                                            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> onApplied.run()));
                                    });
                            return;
                        }

                        final String host = remotePlanetManager.getServerByPlanetId(planetId);
                        if (host == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "No host found for planet member setting change on " + planetId
                            );
                            return;
                        }

                        requestExecutor.forwardBoolean(
                                host,
                                request,
                                DebugSourceImpl.PLANET_INSTANCE,
                                "member setting " + settingImpl + " on planet " + planetId
                        ).whenComplete((applied, error) -> {
                            if (error == null && Boolean.TRUE.equals(applied))
                                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> onApplied.run()));
                        });
                    }
            ));
        });
    }
}
