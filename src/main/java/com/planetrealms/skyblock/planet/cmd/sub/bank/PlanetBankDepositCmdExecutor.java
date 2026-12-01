package com.planetrealms.skyblock.planet.cmd.sub.bank;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.bank.PlanetPlayerBankDepositRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetBankDepositCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final NumberFormat NUMBER_FORMAT = INSTANCE.getCompactNumberFormat();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();
        final long amount = args.getUnchecked(0);

        if (amount <= 0) {
            sender.sendMessage(ColorUtils.color(PRMessages.PLANET_BANK_DEPOSIT_INVALID_AMOUNT.get()));
            SOUNDS.get("planet-bank-deposit-invalid-amount").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bank-deposit", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-bank"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final long playerBalance = PREconomyType.MONEY.getBalance(playerId);

            if (playerBalance < amount) {
                notEnoughFundsToDepositToBank(sender, playerBalance);
                return;
            }

            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_bank_deposit_cmd",
                    sender,
                    planetId,
                    planetInstance -> {
                        final var planetData = planetInstance.getPlanetData();
                        final var remotePlanetData = RemotePlanetData.of(planetData);
                        if (!this.passPreDepositChecks(sender, remotePlanetData, amount)) return;

                        handlePlayerPlanetBankDeposit(
                                sender,
                                planetData,
                                amount,
                                playerBalance
                        );
                    },
                    (server, remotePlanetData) -> {
                        if (!this.passPreDepositChecks(sender, remotePlanetData, amount)) return;

                        final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
                        PREconomyType.MONEY.withdraw(playerId, context, amount)
                                .thenAccept(withdrawSuccess -> {
                                    if (!withdrawSuccess) {
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.PLAYER_ECONOMY,
                                                sender,
                                                "An error has occurred while trying to withdraw money from the player for planet bank deposit."
                                        );
                                        return;
                                    }

                                    final BackendCommunicator communicator = INSTANCE.getCommunicator();
                                    REQUEST_EXECUTOR.forward(server, new PlanetPlayerBankDepositRequest(planetId, sender.getUniqueId(), amount)).thenAccept(depositSuccess -> {
                                        if (!Boolean.TRUE.equals(depositSuccess)) {
                                            DEBUG_LOGGER.error(
                                                    DebugSourceImpl.PLANET_INSTANCE,
                                                    sender,
                                                    "Failed to deposit " + amount + " to remote planet bank for planet " + planetId + ". Refunding player."
                                            );
                                            // Refund money to player
                                            PREconomyType.MONEY.deposit(playerId, context, amount);
                                            return;
                                        }

                                        final long newBankBalance = remotePlanetData.getBankBalance() + amount;
                                        notifyMembersAboutPlanetBankDeposit(
                                                planetId,
                                                remotePlanetData.getMembersUUIDs(true),
                                                playerId,
                                                amount,
                                                newBankBalance
                                        );

                                        notifySenderAboutPlanetBankDeposit(
                                                sender,
                                                newBankBalance,
                                                amount
                                        );
                                    }).exceptionally(ex -> {
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.PLANET_INSTANCE,
                                                "Exception encountered during remote planet bank deposit for player " + playerId + ". Refunding player.",
                                                ex
                                        );
                                        // Refund money to player
                                        PREconomyType.MONEY.deposit(playerId, context, amount);
                                        return null;
                                    });
                                });
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank", 3000),
                    true
            );
        }));
    }


    private boolean passPreDepositChecks(Player sender, RemotePlanetData remotePlanetData, long amount) {
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                remotePlanetData,
                PlanetMemberSettingImpl.ACCESS_PLANET_BANK
        )) return false;

        final long newBankBalance = remotePlanetData.getBankBalance() + amount;
        final long bankLimit = remotePlanetData.getBankLimit();

        return !handleBankLimitExceeded(sender, bankLimit, newBankBalance);
    }

    public static void notEnoughFundsToDepositToBank(@NotNull Player sender, long playerBalance) {
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_BANK_DEPOSIT_NOT_ENOUGH.get(),
                Placeholder.parsed("player_balance", NUMBER_FORMAT.format(playerBalance))
        ));

        SOUNDS.get("planet-bank-deposit-not-enough").play(sender);
    }

    private static void notifyMembersAboutPlanetBankDeposit(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_BANK_DEPOSIT_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        );
        final String sound = "planet-bank-deposit-notify-members";

        notifyAllOnlineMembers(
                members,
                playerId,
                msg,
                SOUNDS.get(sound)
        );

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_bank_deposit",
                Map.of(
                        "amount", String.valueOf(amount)
                )
        );
    }

    public static void notifySenderAboutPlanetBankDeposit(
            @NotNull Player sender,
            long planetBankBalance,
            long amount
    ) {
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_BANK_DEPOSIT_SUCCESS.get(),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        ));

        SOUNDS.get("planet-bank-deposit-success").play(sender);
    }

    public static void handlePlayerPlanetBankDeposit(@NotNull Player sender, @NotNull PlanetData planetData, long amount, long playerBalance) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
        PREconomyType.MONEY.withdraw(playerId, context, amount)
                .thenAccept(success -> {
                    if (!success) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_ECONOMY,
                                sender,
                                "An error has occurred while trying to withdraw money from the player for planet bank deposit."
                        );
                        return;
                    }

                    if (!planetData.depositToBank(amount)) {
                        notEnoughFundsToDepositToBank(sender, playerBalance);
                        return;
                    }

                    final UUID planetId = planetData.getPlanetId();

                    notifyMembersAboutPlanetBankDeposit(
                            planetId,
                            planetData.getMembersUUIDs(true),
                            playerId,
                            amount,
                            planetData.getBankBalance()
                    );

                    notifySenderAboutPlanetBankDeposit(sender, planetData.getBankBalance(), amount);
                });
    }

    public static boolean handleBankLimitExceeded(@NotNull Player player, long bankLimit, long newBankBalance) {
        if (bankLimit < newBankBalance) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_BANK_LIMIT_EXCEEDED.get(),
                    Placeholder.parsed("bank_limit", String.valueOf(bankLimit))
            ));
            SOUNDS.get("planet-bank-limit-exceeded").play(player);

            return true;
        }
        return false;
    }
}
