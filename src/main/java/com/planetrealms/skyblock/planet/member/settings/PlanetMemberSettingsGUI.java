package com.planetrealms.skyblock.planet.member.settings;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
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
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.protocol.communication.BackendCommunicator;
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

public class PlanetMemberSettingsGUI extends ConfigChestGUI {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    private final OutlinePane settingsPane;

    @Getter
    private final UUID planetId;
    @Getter
    private final UUID planetMemberId;

    public PlanetMemberSettingsGUI(@NotNull UUID planetId,
                                   @NotNull UUID planetMemberId) {
        super("planet_member_settings");

        this.settingsPane = new OutlinePane(9, this.getRows());
        this.settingsPane.applyMask(this.mask);

        this.planetId = planetId;
        this.planetMemberId = planetMemberId;

        this.addPane(Slot.fromIndex(0), settingsPane);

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
                .filter(inv -> inv.getHolder() instanceof PlanetMemberSettingsGUI)
                .map(inv -> (PlanetMemberSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetMemberId().equals(memberId))
                .forEach(PlanetMemberSettingsGUI::reload);
    }

    public void reload() {
        this.settingsPane.clear();
        this.fill();
        this.update();
    }

    @Override
    protected void fill() {
        this.setSettingButtons();
    }

    private void setSettingButtons() {
        settingsConfigManager.getSorted().forEach((settingImpl, config) -> {
            if (this.getMember() == null) {
                this.getViewers().forEach(humanEntity -> humanEntity.closeInventory(InventoryCloseEvent.Reason.PLUGIN));
                return;
            }
            final AbstractSetting<?> setting = this.getMember().settings().getSetting(settingImpl);

            final Map<String, PlanetSettingState> stateMap = config.states();
            final String itemState = setting.getStringRepresentation();

            final PlanetSettingState state = stateMap.get(itemState);

            settingsPane.addItem(GuiButton.of(
                    state.builder().clone()
                            .builder()
                            .hideFlags(),
                    event -> {
                        event.setCancelled(true);

                        final Player clicker = (Player) event.getWhoClicked();
                        setting.setNextValue();

                        final String memberName = playerManager.getPlayerNameByIdSafe(planetMemberId);
                        clicker.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_MEMBER_SETTING_CHANGED.get(),
                                Placeholder.parsed("setting", settingImpl.name()),
                                Placeholder.parsed("value", setting.getStringRepresentation()),
                                Placeholder.parsed("player", memberName)
                        ));
                        final PRSound sound = state.clickSound();
                        sound.play(clicker);

                        final UUID clickerId = clicker.getUniqueId();
                        final RemotePlanetData planetData = getPlanetData(planetId);

                        notifyMembers(
                                planetData.getMembersUUIDs(true),
                                clickerId,
                                planetMemberId,
                                sound,
                                settingImpl,
                                setting.getStringRepresentation()
                        );

                        final BackendCommunicator communicator = INSTANCE.getCommunicator();
                        final String valueString = setting.getStringRepresentation();
                        final var request = new PlanetPlayerChangeMemberSettingRequest(
                                planetData.getPlanetId(),
                                clickerId,
                                planetMemberId,
                                settingImpl,
                                setting.getValue()
                        );
                        final Runnable publish = () -> {
                            communicator.broadcast(new PlanetPlayerChangedMemberSettingNotification(
                                    planetData.getPlanetId(),
                                    clickerId,
                                    planetMemberId,
                                    settingImpl,
                                    valueString,
                                    planetData.getMembersUUIDs(true),
                                    sound
                            ));
                            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                    updateGUIsFor(planetMemberId)
                            ));
                        };

                        if (INSTANCE.getPlanetManager().has(planetId)) {
                            new com.planetrealms.skyblock.planet.remote.listener.player.member.PlanetPlayerChangeMemberSettingRequestHandler()
                                    .handle(request)
                                    .whenComplete((applied, error) -> {
                                        if (error == null && Boolean.TRUE.equals(applied)) {
                                            publish.run();
                                        }
                                    });
                        } else {
                            final String hostServer = remotePlanetManager.getServerByPlanetId(planetId);
                            if (hostServer == null) {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        "No host found for planet member setting change on " + planetId
                                );
                                return;
                            }

                            this.requestExecutor.forwardBoolean(
                                    hostServer,
                                    request,
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "member setting " + settingImpl + " on planet " + planetId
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
