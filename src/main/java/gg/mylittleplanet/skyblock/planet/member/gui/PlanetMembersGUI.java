package gg.mylittleplanet.skyblock.planet.member.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlanetMembersGUI extends ChestGui {
    private final StaticPane ownerPane = new StaticPane(4, 0, 9, 1);
    private final OutlinePane membersPane;

    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final PlanetData planetData;
    private final Map<UUID, PlanetMember> members;
    private final PlanetMembersGUIConfig config;

    public PlanetMembersGUI(@NotNull PlanetData planetData) {
        super(
                getRows(planetData.getMembers().size()),
                ComponentHolder.of(ColorUtils.color(planetData.getPlanetConfig().membersGUI().title()))
        );

        this.planetData = planetData;
        this.members = planetData.getMembers();
        this.config = planetData.getPlanetConfig().membersGUI();

        final int rows = getRows(members.size());

        this.membersPane = new OutlinePane(0, 2, 9, Math.max(1, rows - 2));

        this.initialize();
    }

    private static int getRows(int membersCount) {
        int calculatedRows = (int) Math.ceil(membersCount / 9f) + 2; // +2 for header
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.membersPane.clear();
        this.ownerPane.clear();

        this.members.entrySet().stream()
                .map(entry -> this.getMemberButton(entry.getKey(), entry.getValue()))
                .forEach(this.membersPane::addItem);
        this.ownerPane.addItem(this.getOwnerButton(), 0, 0);

        this.addPane(membersPane);
        this.addPane(ownerPane);
    }

    private GuiItem getMemberButton(UUID memberId, PlanetMember member) {
        final String memberName = PLAYER_MANAGER.getPlayerNameById(memberId);

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.get(memberId);

        final TagResolver.Single joinedPlaceholder = Placeholder.parsed(
                "join_date",
                config.dateFormatter().format(Instant.ofEpochMilli(member.getJoinedPlanetTimestamp())
                        .atZone(ZoneId.systemDefault())
                ));

        final boolean isOnline = playerManager.isOnline(memberId);

        final TagResolver.Single lastSeenPlaceholder = Placeholder.component(
                "last_seen_date",
                isOnline
                        ? ColorUtils.color("<green>Online")
                        : Component.text(
                        config.dateFormatter().format(
                                Instant.ofEpochMilli(mlpPlayer.getLastSeenTimestamp())
                                        .atZone(ZoneId.systemDefault())
                        )
                )
        );

        return new GuiItem(config.memberButton().clone()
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

                    new PlanetMemberSettingsGUI(planetData, memberId, member).show(player);
                    SOUNDS.get("planet-member-settings-open").play(player);
                }
        );
    }

    private GuiItem getOwnerButton() {
        final UUID ownerId = planetData.getPlanetId();
        final String ownerName = PLAYER_MANAGER.getPlayerNameById(ownerId);

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.get(ownerId);

        final boolean isOnline = playerManager.isOnline(ownerId);

        final TagResolver.Single lastSeenPlaceholder = Placeholder.component(
                "last_seen_date",
                isOnline
                        ? ColorUtils.color("<green>Online")
                        : Component.text(
                        config.dateFormatter().format(
                                Instant.ofEpochMilli(mlpPlayer.getLastSeenTimestamp())
                                        .atZone(ZoneId.systemDefault())
                        )
                )
        );

        return new GuiItem(config.ownerButton().clone()
                .setTagResolvers(
                        Placeholder.parsed("owner_name", ownerName),
                        lastSeenPlaceholder
                )
                .builder()
                .buildToSkull(ownerId),
                event -> event.setCancelled(true)
        );
    }
}
