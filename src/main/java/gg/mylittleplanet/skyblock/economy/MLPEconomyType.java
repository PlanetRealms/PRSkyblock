package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.RequiredArgsConstructor;
import net.milkbowl.vault2.economy.EconomyResponse;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public enum MLPEconomyType {
    MONEY(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        final MLPPlayer player = playerManager.get(uuid);
        return player.getMoney();
    },
            MLPPlayer::getMoney,
            MLPPlayer::setMoney,
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long money = player.getMoney();

                if (money < amount.longValue())
                    return new EconomyResponse(amount, BigDecimal.valueOf(money), EconomyResponse.ResponseType.FAILURE, "Insufficient funds");

                player.setMoney(money - amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(money - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Withdrawal successful");
            },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long money = player.getMoney();

                player.setMoney(money + amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(money + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Deposit successful");
            }),

    EXP(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        final MLPPlayer player = playerManager.get(uuid);
        return player.getExp();
    },
            MLPPlayer::getExp,
            MLPPlayer::setExp,
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long exp = player.getExp();

                if (exp < amount.longValue())
                    return new EconomyResponse(amount, BigDecimal.valueOf(exp), EconomyResponse.ResponseType.FAILURE, "Insufficient funds");

                player.setExp(exp - amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(exp - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Withdrawal successful");
            },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long exp = player.getExp();

                player.setExp(exp + amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(exp + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Deposit successful");
            }),

    STARS(uuid -> {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        final MLPPlayer player = playerManager.get(uuid);
        return player.getStars();
    },
            MLPPlayer::getStars,
            MLPPlayer::setStars,
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long stars = player.getStars();

                if (stars < amount.longValue())
                    return new EconomyResponse(amount, BigDecimal.valueOf(stars), EconomyResponse.ResponseType.FAILURE, "Insufficient funds");

                player.setStars(stars - amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(stars - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Withdrawal successful");
            },
            (uuid, amount) -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                if (playerManager.getPlayerNameById(uuid) == null)
                    return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

                final MLPPlayer player = playerManager.get(uuid);
                final long stars = player.getStars();

                player.setStars(stars + amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(stars + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Deposit successful");
            });

    private final @NotNull Function<@NotNull UUID, @NotNull Long> getFunction;
    private final @NotNull Function<@NotNull MLPPlayer, @NotNull Long> getPlayerFunction;
    private final @NotNull BiConsumer<@NotNull MLPPlayer, @NotNull Long> setConsumer;
    private final @NotNull BiFunction<@NotNull UUID, @NotNull BigDecimal, @NotNull EconomyResponse> withdrawFunction;
    private final @NotNull BiFunction<@NotNull UUID, @NotNull BigDecimal, @NotNull EconomyResponse> depositFunction;


    public long getBalance(@NotNull UUID uuid) {
        return this.getFunction.apply(uuid);
    }

    public long getBalance(@NotNull MLPPlayer player) {
        return this.getPlayerFunction.apply(player);
    }

    public void setBalance(@NotNull MLPPlayer player, long amount) {
        this.setConsumer.accept(player, amount);
    }

    public @NotNull EconomyResponse withdraw(@NotNull UUID uuid, @NotNull BigDecimal amount) {
        return this.withdrawFunction.apply(uuid, amount);
    }

    public @NotNull EconomyResponse deposit(@NotNull UUID uuid, @NotNull BigDecimal amount) {
        return this.depositFunction.apply(uuid, amount);
    }
}
