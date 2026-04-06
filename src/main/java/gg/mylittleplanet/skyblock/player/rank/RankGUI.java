package gg.mylittleplanet.skyblock.player.rank;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LuckPermsUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RankGUI extends ConfigChestGUI {
    private final RankGUIConfig rankConfig;
    private final MLPPlayer player;
    private final @NotNull String currentRank;
    private final long currentRankPrice;

    private final StaticPane staticPane;

    public RankGUI(@NotNull MLPPlayer player) {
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
                        new GuiButton(
                                rank.bought().build()
                        ),
                        Slot.fromIndex(rank.slot())
                );
                continue;
            }

            final long price = rank.starsCost() - this.currentRankPrice;
            this.staticPane.addItem(
                    new GuiButton(
                            this.currentRankPrice == 0
                                    ? rank.available()
                                    .setTagResolvers(
                                            Placeholder.parsed("price", String.valueOf(rank.starsCost()))
                                    )
                                    .build()
                                    : rank.discounted()
                                    .setTagResolvers(
                                            Placeholder.parsed("previous_price", String.valueOf(rank.starsCost())),
                                            Placeholder.parsed("new_price", String.valueOf(price))
                                    )
                                    .build(),
                            event -> {
                                final MLPEconomyType economyType = MLPEconomyType.STARS;
                                if (economyType.getBalance(this.player.getPlayerId()) < price) {
                                    this.player.getOnlinePlayer()
                                            .sendMessage(ColorUtils.color(
                                                    MLPMessages.NOT_ENOUGH_STARS.get()
                                            ));
                                    return;
                                }

                                if (economyType.withdraw(this.player.getPlayerId(), new EconomyContext(EconomyAction.RANK_PURCHASE), price)) {
                                    INSTANCE.getCustomActionManager().runAction(
                                            new PlayerActionContext(this.player),
                                            rank.purchaseActions(),
                                            new HashMap<>()
                                    );

                                    LuckPermsUtils.addGroup(player.getOnlinePlayer(), rankName);

                                    INSTANCE.getTaskScheduler().schedule(
                                            Tasks.sync(INSTANCE, ctx ->
                                                    new RankGUI(this.player).show(player.getOnlinePlayer())
                                            )
                                    );

                                    return;
                                }

                                ErrorLog.unexpectedError(
                                        DebugSourceImpl.PLAYER_ECONOMY,
                                        this.player,
                                        "Unable to withdraw stars from player " + this.player.getPlayerId()
                                );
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
