package gg.mylittleplanet.skyblock.leaderboard.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.apache.commons.lang.WordUtils;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerLeaderboardGUI extends ConfigChestGUI {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane outlinePane;
    private final StaticPane staticPane;

    private final LeaderboardGUIConfig leaderboardConfig;
    private final @NotNull MLPPlayer player;
    private final @NotNull MLPEconomyType economyType;
    private final @NotNull AbstractLeaderboard leaderboard;

    public PlayerLeaderboardGUI(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        super("player_leaderboard");
        this.leaderboardConfig = (LeaderboardGUIConfig) super.config;

        this.outlinePane = new OutlinePane(9, this.getRows());
        this.staticPane = new StaticPane(9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.economyType = economyType;

        final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
        this.leaderboard = leaderboardManager.getLeaderboard("PLAYER_" + this.economyType.name());

        this.player = player;

        this.addResolver(Placeholder.parsed("leaderboard", WordUtils.capitalizeFully(economyType.name())));

        this.initialize();
    }

    @Override
    protected void fill() {
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboard.getEntries();

        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == this.leaderboardConfig.getMaxLeaderboardEntries()) break;

            this.outlinePane.addItem(this.getEntry(entry, place));
            place++;
        }

        final LeaderboardEntry entry = LeaderboardEntry.forPlayerEconomy(this.player, this.economyType);
        place = this.leaderboard.getIndex(entry) + 1;

        final Slot slot = Slot.fromIndex(this.leaderboardConfig.getOwnEntrySlot());

        this.staticPane.addItem(this.getEntry(entry, place), slot);

        this.setButton(
                this.staticPane,
                "switch_currency",
                new TagResolver[0],
                event ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                new PlayerLeaderboardGUI(this.player, this.economyType.next()).show(event.getWhoClicked())
                        ))
        );

        this.addPane(Slot.fromIndex(0), this.staticPane);
        this.addPane(Slot.fromIndex(0), this.outlinePane);
    }

    private @NotNull GuiButton getEntry(@NotNull LeaderboardEntry entry, int place) {
        final UUID uuid = entry.getUniqueId();
        final GUIConfig.GUIButton button = this.items.get("entry");
        final ItemBuilder itemBuilder = button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("color", this.leaderboardConfig.getEntryColors().getOrDefault(place, "")),
                        Placeholder.parsed("player", this.playerManager.getPlayerNameByIdSafe(uuid)),
                        Placeholder.parsed("points", (int)entry.getValue() + ""),
                        Placeholder.parsed("place", place + "")
                )
                .builder();

        final URL url = this.playerManager.getPlayerTexture(uuid);
        final ItemStack itemStack;
        if (url == null)
            itemStack = itemBuilder.build();
        else
            itemStack = itemBuilder.buildToSkull(url);

        return new GuiButton(itemStack);
    }
}
