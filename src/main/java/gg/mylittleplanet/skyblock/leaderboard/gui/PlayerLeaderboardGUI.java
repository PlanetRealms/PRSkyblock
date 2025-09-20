package gg.mylittleplanet.skyblock.leaderboard.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.config.LeaderboardConfig;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlayerLeaderboardGUI extends ChestGui {

    private final Pattern pattern = new Pattern(
            "111111111",
            "100000001",
            "100000001",
            "111213111"
    );
    private final PatternPane patternPane = new PatternPane(0, 0, 9, 4, this.pattern);
    protected final OutlinePane outlinePane = new OutlinePane(2, 1, 5, 2, Pane.Priority.LOW);

    private final LeaderboardManager leaderboardManager = MLPSkyblock.INSTANCE.getLeaderboardManager();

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
        this.patternPane.bindItem('2', new GuiItem(LeaderboardConfig.Player.CHANGE_CURRENCY_ITEM.get().clone().setTagResolvers(
                Placeholder.parsed("currency", WordUtils.capitalizeFully(this.economyType.name()))
        ).build(), event ->
                MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                        new PlayerLeaderboardGUI(this.player, this.economyType.next()).show(event.getWhoClicked())))));

        final @NotNull LeaderboardType leaderboard = PlayerCurrencyLeaderboard.getLeaderboardFromCurrency(this.economyType);
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboardManager.getLeaderboard(leaderboard);

        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == 10) break;

            this.outlinePane.addItem(new GuiItem(this.getEntry(entry, place)));
            place++;
        }

        final LeaderboardEntry entry = LeaderboardEntry.forPlayerEconomy(this.player, this.economyType);
        place = this.leaderboardManager.getIndex(leaderboard, entry) + 1;

        this.patternPane.bindItem('3', new GuiItem(this.getEntry(entry, place)));

        this.addPane(this.patternPane);
        this.addPane(this.outlinePane);
    }

    private @NotNull ItemStack getEntry(@NotNull LeaderboardEntry entry, int place) {
        return LeaderboardConfig.Player.GUI_ENTRY.get().clone()
                .setTagResolvers(
                        Placeholder.parsed("player", entry.name()),
                        Placeholder.parsed("points", entry.value() + ""),
                        Placeholder.parsed("place", place + "")
                )
                .builder()
                .buildToSkull(entry.uniqueId());
    }
}
