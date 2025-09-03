package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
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

// FIXME updates fine to remote but sending request from remote to local to change data doesn't work
@Getter
public class PlanetMemberSettingsGUI extends ConfigChestInventory {
    private final PlanetMemberSettingsConfigManager settingsConfigManager = INSTANCE.getPlanetMemberSettingsConfigManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    private final OutlinePane settingsPane;

    private final UUID planetId;
    private final UUID planetMemberId;

    public PlanetMemberSettingsGUI(@NotNull UUID planetId,
                                   @NotNull UUID planetMemberId) {
        super(
                "planet_member_settings",
                Placeholder.parsed("title", getPlanetData(planetId).getPlanetConfig().memberSettingsGUI().title()
                        .replace("<player>", INSTANCE.getPlayerManager().getPlayerNameById(planetMemberId))
                )
        );

        this.settingsPane = new OutlinePane(0, 0, 9, this.getRows());
        this.settingsPane.applyMask(this.mask);

        this.planetId = planetId;
        this.planetMemberId = planetMemberId;

        this.addPane(settingsPane);
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        System.out.println("REMOTE PLANET DATA = " + INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId));
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId);
    }

    private @Nullable RemotePlanetMember getMember() {
        final Map<UUID, RemotePlanetMember> members = getPlanetData(planetId).getMembers();
        return members.getOrDefault(planetMemberId, null);
    }

    public static void updateGUIsFor(@NotNull UUID memberId) {
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PlanetMemberSettingsGUI)
                .peek(inv -> System.out.println("Found open PlanetMemberSettingsGUI"))
                .map(inv -> (PlanetMemberSettingsGUI) inv.getHolder())
                .filter(gui -> gui.getPlanetMemberId().equals(memberId))
                .forEach(PlanetMemberSettingsGUI::reload);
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
            if (this.getMember() == null) {
                this.getViewers().forEach(humanEntity -> humanEntity.closeInventory(InventoryCloseEvent.Reason.PLUGIN));
                return;
            }
            final AbstractSetting<?> setting = this.getMember().settings().getSetting(settingImpl);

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
                        PlanetMemberSettingsGUI.updateGUIsFor(planetMemberId)
                ));
            }));
        });
    }
}
