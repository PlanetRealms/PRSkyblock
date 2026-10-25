package com.planetrealms.skyblock.leaderboard.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerLeaderboardGUI extends ConfigChestGUI {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final OutlinePane outlinePane;
    private final StaticPane staticPane;

    private final LeaderboardGUIConfig leaderboardConfig;
    private final @NotNull PRPlayer player;
    private final @NotNull LeaderboardType type;
    private final @NotNull AbstractLeaderboard leaderboard;

    public PlayerLeaderboardGUI(@NotNull PRPlayer player, @NotNull PREconomyType economyType) {
        this(player, LeaderboardType.PLAYER_MONEY);
    }

    public PlayerLeaderboardGUI(@NotNull PRPlayer player, @NotNull LeaderboardType type) {
        super("player_leaderboard");
        if (type != LeaderboardType.PLAYER_MONEY && type != LeaderboardType.PLAYER_PLAYTIME)
            throw new IllegalArgumentException("Not a player leaderboard: " + type);

        this.player = player;
        this.type = type;
        this.leaderboardConfig = (LeaderboardGUIConfig) super.config;
        this.leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(type.name());

        this.outlinePane = new OutlinePane(9, this.getRows());
        this.staticPane = new StaticPane(9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.addResolver(Placeholder.parsed("leaderboard", this.type == LeaderboardType.PLAYER_MONEY ? "Money" : "Playtime"));
        this.initialize();
    }

    @Override
    protected void fill() {
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboard.getTopEntries(this.leaderboardConfig.getMaxLeaderboardEntries());

        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == this.leaderboardConfig.getMaxLeaderboardEntries()) break;
            this.outlinePane.addItem(this.getEntry(entry, place++));
        }

        final LeaderboardEntry ownEntry = this.type == LeaderboardType.PLAYER_MONEY
                ? LeaderboardEntry.forPlayerEconomy(this.player, PREconomyType.MONEY)
                : LeaderboardEntry.forPlayerPlaytime(this.player);
        place = this.leaderboard.getIndex(ownEntry) + 1;

        this.staticPane.addItem(this.getEntry(ownEntry, place), Slot.fromIndex(this.leaderboardConfig.getOwnEntrySlot()));
        this.setButton(
                this.staticPane,
                "switch_currency",
                new TagResolver[0],
                event -> INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new PlayerLeaderboardGUI(
                                this.player,
                                this.type == LeaderboardType.PLAYER_MONEY
                                        ? LeaderboardType.PLAYER_PLAYTIME
                                        : LeaderboardType.PLAYER_MONEY
                        ).show(event.getWhoClicked())
                ))
        );

        this.addPane(Slot.fromIndex(0), this.staticPane);
        this.addPane(Slot.fromIndex(0), this.outlinePane);
    }

    private @NotNull GuiItem getEntry(@NotNull LeaderboardEntry entry, int place) {
        final UUID uuid = entry.getUniqueId();
        final String value = this.type == LeaderboardType.PLAYER_MONEY
                ? String.valueOf((long) entry.getValue())
                : TimeUtils.formatTime((long) entry.getValue() / 1000L);

        final GUIConfig.GUIButton button = this.items.get("entry");
        final ItemBuilder itemBuilder = button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("color", this.leaderboardConfig.getEntryColors().getOrDefault(place, "")),
                        Placeholder.parsed("player", this.playerManager.getPlayerNameByIdSafe(uuid)),
                        Placeholder.parsed("points", value),
                        Placeholder.parsed("place", String.valueOf(place))
                )
                .builder()
                .setToSkull(uuid);

        return GuiButton.of(itemBuilder);
    }
}
