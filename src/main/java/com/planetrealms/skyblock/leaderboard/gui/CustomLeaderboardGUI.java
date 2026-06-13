package com.planetrealms.skyblock.leaderboard.gui;

import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.builder.ItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CustomLeaderboardGUI extends ConfigChestGUI {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane outlinePane;
    private final StaticPane staticPane;

    private final LeaderboardGUIConfig leaderboardConfig;
    private final @NotNull PRPlayer player;
    private final @NotNull AbstractLeaderboard leaderboardType;

    public CustomLeaderboardGUI(@NotNull PRPlayer player, @NotNull AbstractLeaderboard leaderboardType) {
        super("custom_leaderboard");
        this.leaderboardConfig = (LeaderboardGUIConfig) super.config;

        this.outlinePane = new OutlinePane(9, this.getRows());
        this.staticPane = new StaticPane(9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.leaderboardType = leaderboardType;
        this.player = player;

        this.addResolver(Placeholder.parsed("leaderboard", leaderboardType.getLeaderboardName()));

        this.initialize();
    }

    @Override
    protected void fill() {
        int place = 1;
        final List<LeaderboardEntry> entries = this.leaderboardType.getEntries();

        for (LeaderboardEntry entry : entries) {
            if (this.outlinePane.getItems().size() == this.leaderboardConfig.getMaxLeaderboardEntries()) break;

            this.outlinePane.addItem(this.getEntry(entry, place));
            place++;
        }

        final LeaderboardEntry entry = LeaderboardEntry.forCustomLeaderboard(this.player, this.leaderboardType.getLeaderboardName());
        place = this.leaderboardType.getIndex(entry) + 1;

        final Slot slot = Slot.fromIndex(this.leaderboardConfig.getOwnEntrySlot());

        this.staticPane.addItem(this.getEntry(entry, place), slot);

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
