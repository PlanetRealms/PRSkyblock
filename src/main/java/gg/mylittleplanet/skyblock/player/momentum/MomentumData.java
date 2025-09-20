package gg.mylittleplanet.skyblock.player.momentum;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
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

    private @Nullable MomentumActionType currentActionType;
    private long startTimestamp;
    private long lastTimestamp;
    private int currentStreak;

    private transient @Nullable MomentumBooster momentumBooster = null;
    private transient final BossBar momentumBossBar;

    public MomentumData() {
        this.momentumBossBar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
        this.momentumBossBar.setVisible(false); // invisible by default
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

        final MomentumBooster possibleBooster = BOOSTER_MANAGER.getMultiplier(this);
        if (possibleBooster != null)
            this.setMomentumBooster(possibleBooster);
    }

    public void resetMomentumData() {
        final long timestamp = System.currentTimeMillis();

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

    public boolean isExpired() {
        return System.currentTimeMillis() - this.getLastTimestamp() > PlayerConfig.MOMENTUM_TIMEOUT_MILLIS.get();
    }
}
