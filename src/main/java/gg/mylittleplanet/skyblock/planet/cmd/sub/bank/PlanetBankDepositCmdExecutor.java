package gg.mylittleplanet.skyblock.planet.cmd.sub.bank;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;

public class PlanetBankDepositCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final NumberFormat NUMBER_FORMAT = INSTANCE.getCompactNumberFormat();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();
        final long amount = args.getUnchecked(0);

        if (amount <= 0) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_DEPOSIT_INVALID_AMOUNT.get()));
            SOUNDS.get("planet-bank-deposit-invalid-amount").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bank-deposit", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final long playerBalance = MLPEconomyType.MONEY.getBalance(playerId);

            if (playerBalance < amount) {
                notEnoughFundsToDepositToBank(sender, playerBalance);
                return;
            }

            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);

                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                        sender,
                        remotePlanetData,
                        PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                )) return;

                final long newBankBalance = remotePlanetData.getBankBalance() + amount;
                final long bankLimit = remotePlanetData.getUpgrades().getBankLimit();
                if (handleBankLimitExceeded(sender, bankLimit, newBankBalance))
                    return;

                REMOTE_PLANET_MANAGER.depositRemotePlanetBank(
                        sender,
                        targetServer,
                        planetId,
                        amount
                );

                final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
                MLPEconomyType.MONEY.withdraw(playerId, context, amount);

                notifyMembersAboutPlanetBankDeposit(
                        planetId,
                        remotePlanetData.getMembersUUIDs(true),
                        playerId,
                        amount,
                        newBankBalance
                );

                notifySenderAboutPlanetBankDeposit(
                        sender,
                        remotePlanetData.getBankBalance() + amount,
                        amount
                );
                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);
            if (planetData == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank", 3000);
                return;
            }

            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    sender,
                    planetData,
                    PlanetMemberSettingImpl.ACCESS_PLANET_BANK
            )) return;

            final long newBankBalance = planetData.getBankBalance() + amount;
            if (handleBankLimitExceeded(sender, planetData.getUpgrades().getBankLimit(), newBankBalance))
                return;

            handlePlayerPlanetBankDeposit(
                    sender,
                    planetData,
                    amount,
                    playerBalance
            );
        }));
    }

    public static void notEnoughFundsToDepositToBank(@NotNull Player sender, long playerBalance) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_NOT_ENOUGH.get(),
                Placeholder.parsed("player_balance", NUMBER_FORMAT.format(playerBalance))
        ));

        SOUNDS.get("planet-bank-deposit-not-enough").play(sender);
    }

    public static void notifyMembersAboutPlanetBankDeposit(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance",  NUMBER_FORMAT.format(planetBankBalance))
        );
        final String sound = "planet-bank-deposit-notify-members";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    SOUNDS.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bank_deposit",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifySenderAboutPlanetBankDeposit(
            @NotNull Player sender,
            long planetBankBalance,
            long amount
    ) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_SUCCESS.get(),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        ));

        SOUNDS.get("planet-bank-deposit-success").play(sender);
    }

    public static void handlePlayerPlanetBankDeposit(@NotNull Player sender, @NotNull PlanetData planetData, long amount, long playerBalance) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
        if (!MLPEconomyType.MONEY.withdraw(playerId, context, amount))
            return;
        if (!planetData.depositToBank(amount)) {
            notEnoughFundsToDepositToBank(sender, playerBalance);
            return;
        }

        final UUID planetId = planetData.getPlanetId();
        REMOTE_PLANET_MANAGER.depositRemotePlanetBank(
                sender,
                SERVER_ID,
                planetId,
                amount
        );

        notifyMembersAboutPlanetBankDeposit(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getBankBalance()
        );

        notifySenderAboutPlanetBankDeposit(sender, planetData.getBankBalance(), amount);
    }

    public static boolean handleBankLimitExceeded(@NotNull Player player, long bankLimit, long newBankBalance) {
        if (bankLimit < newBankBalance) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_BANK_LIMIT_EXCEEDED.get(),
                    Placeholder.parsed("bank_limit", String.valueOf(bankLimit))
            ));
            SOUNDS.get("planet-bank-limit-exceeded").play(player);

            return true;
        }
        return false;
    }
}
