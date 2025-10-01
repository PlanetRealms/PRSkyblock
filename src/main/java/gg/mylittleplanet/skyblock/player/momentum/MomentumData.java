package gg.mylittleplanet.skyblock.player.momentum;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.morphia.annotations.Transient;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBag;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBagManager;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBooster;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBoosterManager;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Data
public class MomentumData {

    private static final MomentumBoosterManager BOOSTER_MANAGER = INSTANCE.getMomentumBoosterManager();
    private static final MomentumBagManager BAG_MANAGER = INSTANCE.getMomentumBagManager();

    private @Nullable MomentumActionType currentActionType;
    private long startTimestamp;
    private long lastTimestamp;
    private int currentStreak;

    private transient @Nullable MomentumBooster momentumBooster = null;
    private transient final BossBar momentumBossBar;

    public MomentumData() {
        this.momentumBossBar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
        this.momentumBossBar.setVisible(false); // invisible by default
        this.checkBooster();
    }

    public boolean hasBooster() {
        return this.momentumBooster != null;
    }
    
    private void checkBooster() {
        final MomentumBooster possibleBooster = BOOSTER_MANAGER.getMultiplier(this);
        if (possibleBooster != null)
            this.setMomentumBooster(possibleBooster);
    }

    /**
     * Renew momentum for an action type.
     * @param actionType Momentum action type
     */
    public void renewMomentum(@NotNull MomentumActionType actionType) {
        if (this.getCurrentActionType() != actionType) {
            this.setCurrentActionType(actionType);
            this.resetMomentumData();
            return;
        }

        this.setCurrentStreak(this.getCurrentStreak() + 1);
        this.setLastTimestamp(System.currentTimeMillis());
        this.checkBooster();
    }

    public void resetMomentumData() {
        final long timestamp = System.currentTimeMillis();
        final long streakTime = (timestamp - this.startTimestamp) / 1000L;

        final MomentumBag possibleBag = BAG_MANAGER.getBagFromStreak(this);
        if (possibleBag != null)
            this.momentumBossBar.getPlayers().forEach(player ->
                    player.getInventory().addItem(possibleBag.itemStack(player, streakTime))
            ); // FIXME find a different solution to get the player

        this.setCurrentStreak(0);
        this.setStartTimestamp(timestamp);
        this.setLastTimestamp(timestamp);
        this.setMomentumBooster(null);
    }

    public void setMomentumBooster(@Nullable MomentumBooster momentumBooster) {
        this.momentumBooster = momentumBooster;
        if (this.momentumBooster == null) {
            this.momentumBossBar.setVisible(false);
            return;
        }

        this.momentumBossBar.setTitle(ColorUtils.toColoredLegacy(momentumBooster.bossBarMessage()));
        this.momentumBossBar.setVisible(true);
    }

    @Transient
    public boolean isExpired() {
        final long timeout = this.momentumBooster == null ?
                PlayerConfig.NO_MOMENTUM_TIMEOUT_MILLIS.get() :
                this.momentumBooster.timeout();

        return System.currentTimeMillis() - this.getLastTimestamp() > timeout;
    }
}
