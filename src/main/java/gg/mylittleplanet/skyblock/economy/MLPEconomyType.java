package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public enum MLPEconomyType {
    MONEY(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        if (Bukkit.getPlayer(uuid) == null) {
            final RemotePlayerData data = playerManager.getRemotePlayerData(uuid);
            if (data != null) return data.getMoney();
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return 0L;
        return player.getMoney();
    },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return false;

                boolean offline = Bukkit.getPlayer(uuid) == null;
                if (offline) {
                    final String targetServer = playerManager.getServerByPlayerId(uuid);
                    if (targetServer != null) {
                        final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

                        remotePlayerManager.setCurrency(targetServer, uuid, MLPEconomyType.valueOf("MONEY"), amount);
                        return true;
                    }
                }

                final MLPPlayer player = playerManager.get(uuid, false);
                if (player == null) return false;

                player.setMoney(amount);
                if (offline)
                    INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
                return true;
            }),

    EXP(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        if (Bukkit.getPlayer(uuid) == null) {
            final RemotePlayerData data = playerManager.getRemotePlayerData(uuid);
            if (data != null) return data.getExp();
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return 0L;
        return player.getExp();
    },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return false;

                boolean offline = Bukkit.getPlayer(uuid) == null;
                if (offline) {
                    final String targetServer = playerManager.getServerByPlayerId(uuid);
                    if (targetServer != null) {
                        final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

                        remotePlayerManager.setCurrency(targetServer, uuid, MLPEconomyType.valueOf("EXP"), amount);
                        return true;
                    }
                }

                final MLPPlayer player = playerManager.get(uuid, false);
                if (player == null) return false;

                player.setExp(amount);
                if (offline)
                    INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
                return true;
            }),

    STARS(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        if (Bukkit.getPlayer(uuid) == null) {
            final RemotePlayerData data = playerManager.getRemotePlayerData(uuid);
            if (data != null) return data.getStars();
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return 0L;
        return player.getStars();
    },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return false;


                boolean offline = Bukkit.getPlayer(uuid) == null;
                if (offline) {
                    final String targetServer = playerManager.getServerByPlayerId(uuid);
                    if (targetServer != null) {
                        final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

                        remotePlayerManager.setCurrency(targetServer, uuid, MLPEconomyType.valueOf("STARS"), amount);
                        return true;
                    }
                }

                final MLPPlayer player = playerManager.get(uuid, false);
                if (player == null) return false;

                player.setStars(amount);
                if (offline)
                    INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
                return true;
            });

    private final @NotNull Function<@NotNull UUID, @NotNull Long> getFunction;
    private final @NotNull BiFunction<@NotNull UUID, @NotNull Long, @NotNull Boolean> setFunction;

    public long getBalance(@NotNull UUID uuid) {
        return this.getFunction.apply(uuid);
    }

    public boolean setBalance(@NotNull UUID uuid, long value) {
        return this.setFunction.apply(uuid, value);
    }

    public boolean withdraw(@NotNull UUID uuid, long value) {
        final long balance = this.getBalance(uuid);
        if (value > balance) return false;

        return this.setFunction.apply(uuid, balance - value);
    }

    public boolean deposit(@NotNull UUID uuid, long value) {
        final long balance = this.getBalance(uuid);
        return this.setFunction.apply(uuid, balance + value);
    }

    private static final MLPEconomyType[] vals = values();

    public @NotNull MLPEconomyType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}