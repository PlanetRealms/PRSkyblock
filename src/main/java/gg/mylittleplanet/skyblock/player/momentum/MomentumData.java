package gg.mylittleplanet.skyblock.player.momentum;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.morphia.annotations.Transient;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBag;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBagManager;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBooster;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBoosterManager;
import lombok.Data;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Data
public class MomentumData {

    private static final MomentumBoosterManager BOOSTER_MANAGER = INSTANCE.getMomentumBoosterManager();
    private static final MomentumBagManager BAG_MANAGER = INSTANCE.getMomentumBagManager();

    private @Nullable MomentumActionType currentActionType;
    private long streakTime;
    private long lastTimestamp;
    private Map<String, Integer> streakInfo = new HashMap<>();

    private transient long lastTick = System.currentTimeMillis();
    private transient @Nullable MomentumBooster momentumBooster = null;
    private transient final BossBar momentumBossBar;

    public MomentumData() {
        this.momentumBossBar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
        this.momentumBossBar.setVisible(false); // invisible by default
        this.checkBooster();
    }

    /**
     * Checks if the player currently has a momentum booster.
     * @return True if the player has a booster, false otherwise
     */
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
     * @param player MLPPlayer instance
     * @param actionType Momentum action type
     * @param info Information about this renewal (eg, block type)
     */
    public void renewMomentum(@NotNull MLPPlayer player, @NotNull MomentumActionType actionType, @NotNull String info) {
        if (this.getCurrentActionType() != actionType) {
            this.setCurrentActionType(actionType);
            this.resetMomentumData();
            return;
        }

        this.streakInfo.put(info, this.streakInfo.getOrDefault(info, 0) + 1);

        final long currentTimestamp = System.currentTimeMillis();
        final double multiplier = player.getAttributes().getMomentumTimeMultiplier().getValue().getFinalAmount();
        final long timeToAdd = (long) ((currentTimestamp - this.lastTick) * multiplier);

        this.setStreakTime(this.getStreakTime() + timeToAdd);
        this.setLastTimestamp(currentTimestamp);
        this.checkBooster();

        this.lastTick = currentTimestamp;
    }

    /**
     * Reset the momentum data, ending the streak if one is in progress.
     * Also gives the player a momentum bag if appropriate.
     */
    public void resetMomentumData() {
        final long timestamp = System.currentTimeMillis();
        final long streakTime = this.streakTime / 1000L;

        final MomentumBag possibleBag = BAG_MANAGER.getBagFromStreak(this);
        if (this.momentumBossBar.getPlayers().isEmpty()) return;
        final Player player = this.momentumBossBar.getPlayers().getFirst(); // should never return null

        if (this.momentumBooster != null) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.MOMENTUM_STREAK_END_SUMMARY_HEADER.get(),
                    Placeholder.parsed("time", TimeUtils.formatTime(streakTime))
            ));

            for (Map.Entry<String, Integer> entry : this.streakInfo.entrySet())
                player.sendMessage(ColorUtils.color(
                        MLPMessages.MOMENTUM_STREAK_END_SUMMARY_ENTRY.get(),
                        Placeholder.parsed("key", WordUtils.capitalizeFully(entry.getKey().replace("_", " "))),
                        Placeholder.parsed("value", entry.getValue() + "")
                ));
        }

        if (possibleBag != null)
            player.getInventory().addItem(possibleBag.itemStack(player, streakTime));

        this.lastTick = timestamp;
        this.streakInfo.clear();
        this.setStreakTime(0);
        this.setLastTimestamp(timestamp);
        this.setMomentumBooster(null);
    }

    private void setMomentumBooster(@Nullable MomentumBooster momentumBooster) {
        this.momentumBooster = momentumBooster;
        if (this.momentumBooster == null) {
            this.momentumBossBar.setVisible(false);
            return;
        }

        this.momentumBossBar.setTitle(ColorUtils.toColoredLegacy(momentumBooster.bossBarMessage()));
        this.momentumBossBar.setVisible(true);
    }

    /**
     * Get the current streak, in total.
     * @return Total of the current streak.
     */
    @Transient
    public int getCurrentStreak() {
        return this.streakInfo.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Check if this momentum data is expired.
     * @return True if expired, false otherwise
     */
    @Transient
    public boolean isExpired() {
        final long timeout = this.momentumBooster == null ?
                PlayerConfig.NO_MOMENTUM_TIMEOUT_MILLIS.get() :
                this.momentumBooster.timeout();

        return System.currentTimeMillis() - this.getLastTimestamp() > timeout;
    }
}
