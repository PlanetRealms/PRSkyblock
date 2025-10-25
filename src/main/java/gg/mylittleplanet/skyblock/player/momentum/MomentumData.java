package gg.mylittleplanet.skyblock.player.momentum;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.morphia.annotations.Transient;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBag;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBagManager;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBooster;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBoosterManager;
import gg.mylittleplanet.skyblock.player.momentum.booster.TemporaryMomentumBooster;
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
    private transient @NotNull Set<@NotNull TemporaryMomentumBooster> temporaryMomentumBoosters = new HashSet<>();
    private transient @Nullable MomentumBooster momentumBooster = null;
    private transient final BossBar momentumBossBar;

    public MomentumData() {
        this.momentumBossBar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
        this.momentumBossBar.setVisible(false); // invisible by default
        this.checkBooster();
    }

    public @NotNull TemporaryMomentumBooster createTemporaryBooster(double multiplier) {
        final TemporaryMomentumBooster booster = new TemporaryMomentumBooster(UUID.randomUUID(), multiplier);
        this.temporaryMomentumBoosters.add(booster);

        return booster;
    }

    public void removeTemporaryBooster(@NotNull UUID boosterId) {
        this.temporaryMomentumBoosters.removeIf(booster -> booster.boosterId().equals(boosterId));
    }

    public double getTemporaryBooster() {
        return 1.0 + this.temporaryMomentumBoosters.stream()
                .mapToDouble(TemporaryMomentumBooster::multiplier)
                .sum();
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
    public void renewMomentum(@NotNull MomentumActionType actionType, @NotNull String info) {
        if (this.getCurrentActionType() != actionType) {
            this.setCurrentActionType(actionType);
            this.resetMomentumData();
            return;
        }

        this.streakInfo.put(info, this.streakInfo.getOrDefault(info, 0) + 1);

        final long currentTimestamp = System.currentTimeMillis();
        final long timeToAdd = (long) ((currentTimestamp - this.lastTick) * this.getTemporaryBooster());

        this.setStreakTime(this.getStreakTime() + timeToAdd);
        System.out.println(this.getStreakTime() + " STREAK TIME WITH MULTIPLIER " + this.getTemporaryBooster());
        this.setLastTimestamp(currentTimestamp);
        this.checkBooster();

        this.lastTick = currentTimestamp;
    }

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
    public int getCurrentStreak() {
        return this.streakInfo.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Transient
    public boolean isExpired() {
        final long timeout = this.momentumBooster == null ?
                PlayerConfig.NO_MOMENTUM_TIMEOUT_MILLIS.get() :
                this.momentumBooster.timeout();

        return System.currentTimeMillis() - this.getLastTimestamp() > timeout;
    }
}
