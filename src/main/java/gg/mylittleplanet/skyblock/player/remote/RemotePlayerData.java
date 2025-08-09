package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Represents a limited view of {@link PlanetData}, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlayerData {
    private final @NotNull UUID playerId;
    private final String playerName;

    private long money;
    private long exp;
    private long stars;

    public void setMoney(long money) {
        this.money = money;
        this.postChanges();
    }

    public void setExp(long exp) {
        this.exp = exp;
        this.postChanges();
    }

    public void setStars(long stars) {
        this.stars = stars;
        this.postChanges();
    }

    public void modify(@NotNull MLPPlayer player) {
        player.setMoney(this.money);
        player.setExp(this.exp);
        player.setStars(this.stars);
    }

    private void postChanges() {
        MLPSkyblock.INSTANCE.getRemoteEventBus().post(new RemotePlayerDataModifyEvent(this));
    }

    public static @NotNull RemotePlayerData of(@NotNull MLPPlayer player) {
        return new RemotePlayerData(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getMoney(),
                player.getExp(),
                player.getStars()
        );
    }
}
