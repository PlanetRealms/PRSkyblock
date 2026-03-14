package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.player.member.RemotePlanetPlayerChangedMemberSettingListener.notifyMembers;

public class PlanetMemberSettingsGUI extends ConfigChestGUI {
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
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

            settingsPane.addItem(new GuiButton(state.builder().clone()
                    .builder()
                    .hideFlags()
                    .build(), event -> {
                event.setCancelled(true);

                final Player clicker = (Player) event.getWhoClicked();
                setting.setNextValue();

                final String memberName = playerManager.getPlayerNameByIdSafe(planetMemberId);
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_MEMBER_SETTING_CHANGED.get(),
                        Placeholder.parsed("setting", settingImpl.name()),
                        Placeholder.parsed("value", setting.getStringRepresentation()),
                        Placeholder.parsed("player", memberName)
                ));
                final MLPSound sound = state.clickSound();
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

                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

                // kind of a workaround, since if the planet is on a remote server but we are modifying it here
                // we want to send the event as if it was sent from the server where the planet is located
                String targetServer = remotePlanetManager.getServerByPlanetId(planetData.getPlanetId());
                if (targetServer == null)
                    targetServer = INSTANCE.getServerId();
                remoteEventBus.post(new RemotePlanetDataUpdateEvent(targetServer, planetData));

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
                        updateGUIsFor(planetMemberId)
                ));
            }));
        });
    }
}
