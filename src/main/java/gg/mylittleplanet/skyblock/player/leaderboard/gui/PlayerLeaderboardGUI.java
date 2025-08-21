package gg.mylittleplanet.skyblock.player.leaderboard.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.leaderboard.PlayerLeaderboardEntry;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PlayerLeaderboardGUI extends ChestGui {

    private final Pattern pattern = new Pattern(
            "111111111",
            "100000001",
            "100000001",
            "111121111"
    );
    private final PatternPane patternPane = new PatternPane(0, 0, 9, 4, this.pattern);
    protected final OutlinePane outlinePane = new OutlinePane(2, 1, 5, 2, Pane.Priority.LOW);

    private final @NotNull MLPPlayer player;
    private final @NotNull MLPEconomyType economyType;
    public PlayerLeaderboardGUI(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        super(4, ComponentHolder.of(ColorUtils.color("Player Leaderboard | " + economyType.name())));
        this.economyType = economyType;
        this.player = player;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.patternPane.bindItem('1', new GuiItem(new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).displayName(Component.empty()).build()));
        this.patternPane.bindItem('2', new GuiItem(PlayerConfig.Leaderboard.CHANGE_CURRENCY_ITEM.setTagResolvers(
                Placeholder.parsed("currency", WordUtils.capitalizeFully(this.economyType.name()))
        ).build(), event ->
                MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                        new PlayerLeaderboardGUI(this.player, this.economyType.next()).show(event.getWhoClicked())))));

        int place = 1;
        final List<PlayerLeaderboardEntry> entries = new ArrayList<>(MLPSkyblock.INSTANCE.getPlayerLeaderboardManager().getLeaderboard(this.economyType));
        entries.sort(Collections.reverseOrder(Comparator.comparingLong(PlayerLeaderboardEntry::amount)));

        for (PlayerLeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == 10) break;

            this.outlinePane.addItem(new GuiItem(this.getEntry(entry, place)));
            place++;
        }

        final PlayerLeaderboardEntry entry = PlayerLeaderboardEntry.from(this.player, this.economyType);
        place = entries.indexOf(entry) + 1;

        this.patternPane.bindItem('2', new GuiItem(this.getEntry(entry, place)));

        this.addPane(this.patternPane);
        this.addPane(this.outlinePane);
    }

    private @NotNull ItemStack getEntry(@NotNull PlayerLeaderboardEntry entry, int place) {
        return PlayerConfig.Leaderboard.PLAYER_ENTRY.setTagResolvers(
                Placeholder.parsed("player", entry.playerName()),
                Placeholder.parsed("points", entry.amount() + ""),
                Placeholder.parsed("place", place + "")
        ).builder().buildToSkull(entry.playerId());
    }
}
