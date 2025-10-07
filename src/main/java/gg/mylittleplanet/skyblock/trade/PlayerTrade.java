package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.skyblock.trade.task.PlayerTradeCountdownTask;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class PlayerTrade {

    private final @NotNull Player player;
    private final @NotNull PlayerTradeInfo targetInfo;
    private final @NotNull List<@NotNull RemoteItemStack> items = new ArrayList<>();
    private final @NotNull List<@NotNull RemoteItemStack> remoteItems = new ArrayList<>();

    private long localMoney;
    private long remoteMoney;

    private PlayerTradeGUI inventory;

    private boolean localAccept;
    private boolean remoteAccept;

    public void setLocalAccept(boolean localAccept) {
        this.localAccept = localAccept;
        this.checkMutualAccept();
    }

    public void setRemoteAccept(boolean remoteAccept) {
        this.remoteAccept = remoteAccept;
        this.checkMutualAccept();
    }

    private void checkMutualAccept() {
        if (this.hasMutualAccept())
            MLPSkyblock.INSTANCE.getTaskScheduler().schedule(new PlayerTradeCountdownTask(this));
    }

    public boolean hasMutualAccept() {
        return this.localAccept && this.remoteAccept;
    }

    public void toggleLocalAccept() {
        this.setLocalAccept(!this.isLocalAccept());
    }
}
