package gg.mylittleplanet.skyblock.planet.member.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.gui.InventoryConfig;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetMembersGUI extends ConfigChestInventory {
    private final StaticPane staticPane;
    private final OutlinePane membersPane;

    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final UUID planetId;
    private final DateTimeFormatter formatter;

    public PlanetMembersGUI(@NotNull UUID planetId) {
        super("planet_members");

        this.planetId = planetId;
        final RemotePlanetData planetData  = getPlanetData(planetId);
        this.formatter = planetData.getPlanetConfig().membersGUI().dateFormat();

        this.staticPane = new StaticPane(0, 0, 9, this.getRows());
        this.membersPane = new OutlinePane(0, 2, 9, this.getRows());
        this.membersPane.applyMask(this.mask);

        this.initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId);
    }

    @Override
    protected void fill() {
        this.membersPane.clear();
        this.staticPane.clear();

        getPlanetData(planetId).getMembers().entrySet().stream()
                .map(entry -> this.getMemberButton(entry.getKey(), entry.getValue()))
                .forEach(this.membersPane::addItem);
        this.setOwnerPane();

        this.addPane(membersPane);
        this.addPane(staticPane);
    }

    private void setOwnerPane() {
        final String ownerName = PLAYER_MANAGER.getPlayerNameById(planetId);

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final RemotePlayerData remotePlayerData = playerManager.getRemotePlayerData(planetId);

        final boolean isOnline = playerManager.isOnline(planetId);

        final TagResolver.Single lastSeenPlaceholder = Placeholder.component(
                "last_seen_date",
                isOnline
                        ? ColorUtils.color("<green>Online")
                        : Component.text(
                        this.formatter.format(
                                Instant.ofEpochMilli(remotePlayerData.getLastSeenTimestamp())
                                        .atZone(ZoneId.systemDefault())
                        )
                )
        );

        final InventoryConfig.InventoryItem button = this.config.items().get("owner");
        this.staticPane.addItem(new GuiItem(button.itemBuilder().clone()
                        .setMaterial("PLAYER_HEAD")
                        .setTagResolvers(
                                Placeholder.parsed("owner_name", ownerName),
                                lastSeenPlaceholder
                        )
                        .builder()
                        .hideFlags()
                        .buildToSkull(planetId)),
                Slot.fromIndex(button.slot()));
    }

    private GuiItem getMemberButton(UUID memberId, RemotePlanetMember member) {
        final String memberName = PLAYER_MANAGER.getPlayerNameById(memberId);

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        RemotePlayerData remotePlayerData = playerManager.getRemotePlayerData(memberId);
        if (remotePlayerData == null)
            remotePlayerData = RemotePlayerData.of(playerManager.get(memberId, false));

        final TagResolver.Single joinedPlaceholder = Placeholder.parsed(
                "join_date",
                this.formatter.format(Instant.ofEpochMilli(member.joinedPlanetTimestamp())
                        .atZone(ZoneId.systemDefault())
                ));

        final boolean isOnline = playerManager.isOnline(memberId);

        final TagResolver.Single lastSeenPlaceholder = Placeholder.component(
                "last_seen_date",
                isOnline
                        ? ColorUtils.color("<green>Online")
                        : Component.text(
                        this.formatter.format(
                                Instant.ofEpochMilli(remotePlayerData.getLastSeenTimestamp())
                                        .atZone(ZoneId.systemDefault())
                        )
                )
        );

        final InventoryConfig.InventoryItem button = this.config.items().get("member");
        return new GuiItem(button.itemBuilder().clone()
                .setMaterial("PLAYER_HEAD")
                .setTagResolvers(
                        Placeholder.parsed("member_name", memberName),
                        joinedPlaceholder,
                        lastSeenPlaceholder
                )
                .builder()
                .buildToSkull(memberId),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity player = event.getWhoClicked();

                    final RemotePlanetData planetData = getPlanetData(planetId);

                    // check if player is still member of the planet
                    if (!planetData.getMembers().containsKey(memberId)) {
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.PLANET_PLAYER_NO_LONGER_MEMBER.getValue(),
                                Placeholder.parsed("player", memberName)
                        ));
                        SOUNDS.get("planet-player-no-longer-member").play(player);
                        return;
                    }

                    // check if player is not trying to manage their own permissions
                    if (memberId.equals(player.getUniqueId())) {
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.PLANET_MEMBER_SELF_MANAGE.getValue(),
                                Placeholder.parsed("player", memberName)
                        ));
                        SOUNDS.get("planet-member-self-manage").play(player);
                        return;
                    }

                    if (!PlanetMemberPermissionCheck.passPermissionCheck(
                            player,
                            planetData,
                            PlanetMemberSettingImpl.MANAGE_PERMISSIONS
                    )) return;

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> new PlanetMemberSettingsGUI(planetId,  memberId).show(player)));
                    SOUNDS.get("planet-member-settings-open").play(player);
                }
        );
    }
}
