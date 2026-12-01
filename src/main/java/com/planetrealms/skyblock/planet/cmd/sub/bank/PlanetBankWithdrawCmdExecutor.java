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
import com.planetrealms.skyblock.planet.remote.communication.player.bank.PlanetPlayerBankWithdrawRequest;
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

public class PlanetBankWithdrawCmdExecutor extends PlanetCommandExecutor {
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
            sender.sendMessage(ColorUtils.color(PRMessages.PLANET_BANK_WITHDRAW_INVALID_AMOUNT.get()));
            SOUNDS.get("planet-bank-withdraw-invalid-amount").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bank-withdraw", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-bank-withdraw"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_bank_withdraw_cmd",
                    sender,
                    planetId,
                    planetInstance -> {
                        final var planetData = planetInstance.getPlanetData();
                        final var remotePlanetData = RemotePlanetData.of(planetData);
                        if (!passPreWithdrawChecks(sender, remotePlanetData, amount))
                            return;

                        handlePlayerPlanetBankWithdraw(
                                sender,
                                planetData,
                                amount
                        );
                    },
                    (server, remotePlanetData) -> {
                        if (!passPreWithdrawChecks(sender, remotePlanetData, amount))
                            return;

                        final long planetBankBalance = remotePlanetData.getBankBalance();

                        final BackendCommunicator communicator = INSTANCE.getCommunicator();
                        REQUEST_EXECUTOR.forward(server, new PlanetPlayerBankWithdrawRequest(planetId, sender.getUniqueId(), amount)).thenAccept(success -> {
                            if (!Boolean.TRUE.equals(success)) {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        sender,
                                        "Failed to withdraw " + amount + " from remote planet bank for planet " + planetId
                                );
                                return;
                            }

                            final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
                            PREconomyType.MONEY.deposit(
                                    playerId,
                                    context,
                                    amount
                            );

                            notifyMembersAboutPlanetBankWithdraw(
                                    planetId,
                                    remotePlanetData.getMembersUUIDs(true),
                                    playerId,
                                    amount,
                                    planetBankBalance - amount
                            );

                            notifySenderAboutPlanetBankWithdraw(
                                    sender,
                                    planetBankBalance - amount,
                                    amount
                            );
                        }).exceptionally(ex -> {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "Exception encountered during remote planet bank withdraw for player " + playerId,
                                    ex
                            );
                            return null;
                        });
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank-withdraw", 3000),
                    true
            );
        }));
    }

    private boolean passPreWithdrawChecks(@NotNull Player sender, @NotNull RemotePlanetData remotePlanetData, long amount) {
        final long planetBankBalance = remotePlanetData.getBankBalance();

        if (planetBankBalance < amount) {
            notEnoughFundsToWithdrawFromBank(sender, amount);
            return false;
        }

        return PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                remotePlanetData,
                PlanetMemberSettingImpl.ACCESS_PLANET_BANK
        );
    }

    public static void notEnoughFundsToWithdrawFromBank(@NotNull Player sender, long planetBankBalance) {
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_BANK_WITHDRAW_NOT_ENOUGH.get(),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        ));

        SOUNDS.get("planet-bank-withdraw-not-enough").play(sender);
    }

    private static void notifyMembersAboutPlanetBankWithdraw(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_BANK_WITHDRAW_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        );
        final String sound = "planet-bank-withdraw-notify-members";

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
                "planet_bank_withdraw",
                Map.of(
                        "amount", String.valueOf(amount)
                )
        );
    }

    public static void notifySenderAboutPlanetBankWithdraw(
            @NotNull Player sender,
            long newPlanetBankBalance,
            long amount
    ) {
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_BANK_WITHDRAW_SUCCESS.get(),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(newPlanetBankBalance))
        ));

        SOUNDS.get("planet-bank-withdraw-success").play(sender);
    }

    public static void handlePlayerPlanetBankWithdraw(@NotNull Player sender, @NotNull PlanetData planetData, long amount) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
        PREconomyType.MONEY.deposit(playerId, context, amount)
                .thenAccept(success -> {
                    if (!success) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_ECONOMY,
                                sender,
                                String.format("Failed to deposit %d to player %s during planet bank withdraw", amount, playerId)
                        );
                        return;
                    }

                    if (!planetData.withdrawFromBank(amount)) {
                        notEnoughFundsToWithdrawFromBank(sender, planetData.getBankBalance());
                        return;
                    }

                    final UUID planetId = planetData.getPlanetId();

                    notifyMembersAboutPlanetBankWithdraw(
                            planetId,
                            planetData.getMembersUUIDs(true),
                            playerId,
                            amount,
                            planetData.getBankBalance()
                    );

                    notifySenderAboutPlanetBankWithdraw(
                            sender,
                            planetData.getBankBalance(),
                            amount
                    );
                });
    }
}
