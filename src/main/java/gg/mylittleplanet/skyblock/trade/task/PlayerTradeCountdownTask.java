package gg.mylittleplanet.skyblock.trade.task;

import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerTradeCountdownTask extends AbstractTask {

    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    private final @NotNull PlayerTrade trade;
    public PlayerTradeCountdownTask(@NotNull PlayerTrade trade) {
        super(INSTANCE);
        this.trade = trade;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(1L)
                .continueCondition(ctx -> this.tradeManager.has(this.trade.getPlayer().getUniqueId()) && this.trade.hasMutualAccept())
                .duration(5L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final PlayerTradeGUI inventory = this.trade.getInventory();
        if (inventory == null) return;

        inventory.setCountdown(Math.toIntExact(5 - taskContext.getExecutionCount()));
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        final PlayerTradeGUI inventory = this.trade.getInventory();
        if (inventory == null) return;

        inventory.resetCountdown(); // just in case it doesn't complete

        if (reason == CompletionReason.CONDITION_FALSE)
            return;


        this.tradeManager.tradeSuccess(this.trade);
    }
}
