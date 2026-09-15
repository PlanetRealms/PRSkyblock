package com.planetrealms.skyblock.planet.member.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetMember;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetMembersGUI extends ConfigChestGUI {
    private final StaticPane staticPane;
    private final OutlinePane membersPane;

    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    private final UUID planetId;
    private final DateTimeFormatter formatter;

    public PlanetMembersGUI(@NotNull UUID planetId) {
        super("planet_members");

        this.planetId = planetId;
        this.formatter = ((PlanetMembersGUIConfig) this.config).getDateFormat();

        this.staticPane = new StaticPane(9, this.getRows());
        this.membersPane = new OutlinePane(9, this.getRows());
        this.membersPane.applyMask(this.mask);

        this.initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, true);
    }

    @Override
    protected void fill() {
        this.membersPane.clear();
        this.staticPane.clear();

        getPlanetData(planetId).getMembers().entrySet().stream()
                .map(entry -> this.getMemberButton(entry.getKey(), entry.getValue()))
                .forEach(this.membersPane::addItem);
        this.setOwnerPane();

        this.addPane(Slot.fromXY(0, 2), membersPane);
        this.addPane(Slot.fromIndex(0), staticPane);
    }

    private void setOwnerPane() {
        final String ownerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final RemotePlayerData remotePlayerData = playerManager.getRemotePlayerData(planetId, true);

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

        final GUIConfig.GUIButton button = this.items.get("owner");
        final GuiItem guiItem = GuiButton.of(button.itemBuilder().clone()
                .setMaterial("PLAYER_HEAD")
                .setTagResolvers(
                        Placeholder.parsed("owner_name", ownerName),
                        lastSeenPlaceholder
                )
                .builder()
                .hideFlags()
                .setToSkull(this.planetId)
        );

        for (int slot : button.slots())
            this.staticPane.addItem(guiItem, Slot.fromIndex(slot));
    }

    private GuiItem getMemberButton(UUID memberId, RemotePlanetMember member) {
        final String memberName = PLAYER_MANAGER.getPlayerNameByIdSafe(memberId);

        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final RemotePlayerData remotePlayerData = playerManager.getRemotePlayerData(memberId, true);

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

        final GUIConfig.GUIButton button = this.items.get("member");
        return GuiButton.of(button.itemBuilder().clone()
                .setMaterial("PLAYER_HEAD")
                .setTagResolvers(
                        Placeholder.parsed("member_name", memberName),
                        joinedPlaceholder,
                        lastSeenPlaceholder
                )
                .builder()
                .setToSkull(memberId),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity player = event.getWhoClicked();

                    final RemotePlanetData planetData = getPlanetData(planetId);

                    // check if player is still member of the planet
                    if (!planetData.getMembers().containsKey(memberId)) {
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_PLAYER_NO_LONGER_MEMBER.get(),
                                Placeholder.parsed("player", memberName)
                        ));
                        SOUNDS.get("planet-player-no-longer-member").play(player);
                        return;
                    }

                    // check if player is not trying to manage their own permissions
                    if (memberId.equals(player.getUniqueId())) {
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_MEMBER_SELF_MANAGE.get(),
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
