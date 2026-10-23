package com.planetrealms.skyblock.player.rank;

import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LuckPermsUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class RankGUI extends ConfigChestGUI {
    private final RankGUIConfig rankConfig;
    private final PRPlayer player;
    private final @NotNull String currentRank;
    private final long currentRankPrice;

    private final StaticPane staticPane;

    public RankGUI(@NotNull PRPlayer player) {
        super("ranks");
        this.rankConfig = (RankGUIConfig) super.config;
        this.player = player;
        this.currentRank = LuckPermsUtils.getPrimaryGroup(player.getOnlinePlayer());
        this.currentRankPrice = this.rankConfig.getRankEntries()
                .stream()
                .filter(rankEntry -> this.isPartOf(rankEntry.rankName()))
                .sorted(Collections.reverseOrder(Comparator.comparingInt(RankGUIConfig.RankEntry::priority)))
                .map(RankGUIConfig.RankEntry::starsCost)
                .findFirst()
                .orElse(0L);

        this.staticPane = new StaticPane(9, this.getRows());
        this.initialize();
    }

    @Override
    protected void fill() {
        for (RankGUIConfig.@NotNull RankEntry rank : this.rankConfig.getRankEntries()) {
            final String rankName = rank.rankName();
            if (this.isPartOf(rankName)) {
                this.staticPane.addItem(
                        GuiButton.of(
                                rank.bought().builder()
                        ),
                        Slot.fromIndex(rank.slot())
                );
                continue;
            }

            final long price = rank.starsCost() - this.currentRankPrice;
            this.staticPane.addItem(
                    GuiButton.of(
                            this.currentRankPrice == 0
                                    ? rank.available()
                                    .setTagResolvers(
                                            Placeholder.parsed("price", String.valueOf(rank.starsCost()))
                                    )
                                    .builder()
                                    : rank.discounted()
                                    .setTagResolvers(
                                            Placeholder.parsed("previous_price", String.valueOf(rank.starsCost())),
                                            Placeholder.parsed("new_price", String.valueOf(price))
                                    )
                                    .builder(),
                            event -> {
                                final PREconomyType economyType = PREconomyType.STARS;
                                if (economyType.getBalance(this.player.getPlayerId()) < price) {
                                    this.player.getOnlinePlayer()
                                            .sendMessage(ColorUtils.color(
                                                    PRMessages.NOT_ENOUGH_STARS.get()
                                            ));
                                    return;
                                }

                                economyType.withdraw(this.player.getPlayerId(), new EconomyContext(EconomyAction.RANK_PURCHASE), price)
                                        .thenAccept(success -> {
                                            if (!success) {
                                                DEBUG_LOGGER.error(
                                                        DebugSourceImpl.PLAYER_ECONOMY,
                                                        this.player.getPlayerId(),
                                                        "Unable to withdraw stars from player " + this.player.getPlayerId()
                                                );
                                                return;
                                            }

                                            INSTANCE.getCustomActionManager()
                                                    .runActionAsync(
                                                            new PlayerActionContext(this.player),
                                                            rank.purchaseActions(),
                                                            new HashMap<>(),
                                                            false
                                                    )
                                                    .thenRun(() ->
                                                            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                                                                LuckPermsUtils.addGroup(player.getOnlinePlayer(), rankName);
                                                                new RankGUI(this.player).show(player.getOnlinePlayer());
                                                            }))
                                                    );
                                        });
                            }
                    ),
                    Slot.fromIndex(rank.slot())
            );

            this.addPane(Slot.fromIndex(0), this.staticPane);
        }
    }

    private boolean isPartOf(@NotNull String group) {
        return group.equals(this.currentRank) || LuckPermsUtils.inheritsGroup(this.player.getOnlinePlayer(), group);
    }
}
