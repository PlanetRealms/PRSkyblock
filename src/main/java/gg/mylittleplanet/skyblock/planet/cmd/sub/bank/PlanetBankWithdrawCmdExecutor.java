package gg.mylittleplanet.skyblock.planet.cmd.sub.bank;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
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
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyMembers;

public class PlanetBankWithdrawCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final NumberFormat NUMBER_FORMAT = INSTANCE.getCompactNumberFormat();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void run(Player sender, CommandArguments args) {
        final UUID playerId = sender.getUniqueId();
        final long amount = args.getUnchecked(0);

        if (amount <= 0) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_WITHDRAW_INVALID_AMOUNT.get()));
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

                        REMOTE_PLANET_MANAGER.withdrawRemotePlanetBank(
                                sender,
                                server,
                                planetId,
                                amount
                        );

                        final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
                        MLPEconomyType.MONEY.deposit(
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
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank-withdraw", 3000)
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
                MLPMessages.PLANET_BANK_WITHDRAW_NOT_ENOUGH.get(),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        ));

        SOUNDS.get("planet-bank-withdraw-not-enough").play(sender);
    }

    public static void notifyMembersAboutPlanetBankWithdraw(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(planetBankBalance))
        );
        final String sound = "planet-bank-withdraw-notify-members";

        notifyMembers(
                members,
                playerId,
                msg,
                sound
        );

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bank_withdraw",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifySenderAboutPlanetBankWithdraw(
            @NotNull Player sender,
            long newPlanetBankBalance,
            long amount
    ) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_SUCCESS.get(),
                Placeholder.parsed("amount", NUMBER_FORMAT.format(amount)),
                Placeholder.parsed("bank_balance", NUMBER_FORMAT.format(newPlanetBankBalance))
        ));

        SOUNDS.get("planet-bank-withdraw-success").play(sender);
    }

    public static void handlePlayerPlanetBankWithdraw(@NotNull Player sender, @NotNull PlanetData planetData, long amount) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
        if (!MLPEconomyType.MONEY.deposit(playerId, context, amount))
            return;

        if (!planetData.withdrawFromBank(amount)) {
            notEnoughFundsToWithdrawFromBank(sender, planetData.getBankBalance());
            return;
        }

        final UUID planetId = planetData.getPlanetId();
        REMOTE_PLANET_MANAGER.withdrawRemotePlanetBank(
                sender,
                SERVER_ID,
                planetId,
                amount
        );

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
    }
}
