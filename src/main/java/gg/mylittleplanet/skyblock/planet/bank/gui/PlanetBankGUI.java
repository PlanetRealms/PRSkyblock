package gg.mylittleplanet.skyblock.planet.bank.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.bank.config.PlanetBankGUIConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBankGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, 3);

    private final PlanetBankGUIConfig bankGUIConfig;
    private final long planetBalance;
    private final long planetBankLimit;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final NumberFormat numberFormat = INSTANCE.getCompactNumberFormat();

    public PlanetBankGUI(@NotNull RemotePlanetData remotePlanetData) {
        super(
                3,
                ComponentHolder.of(ColorUtils.color(
                        remotePlanetData.getPlanetConfig().bankGUI().title()
                ))
        );

        this.bankGUIConfig = remotePlanetData.getPlanetConfig().bankGUI();
        this.planetBalance = remotePlanetData.getBankBalance();
        this.planetBankLimit = remotePlanetData.getBankLimit();

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        pane.addItem(this.getDepositButton(), Slot.fromIndex(bankGUIConfig.depositButtonSlot()));
        pane.addItem(this.getWithdrawButton(), Slot.fromIndex(bankGUIConfig.withdrawButtonSlot()));
        pane.addItem(this.getInfoButton(), Slot.fromIndex(bankGUIConfig.infoButtonSlot()));

        this.addPane(pane);
    }

    private GuiItem getDepositButton() {
        return new GuiItem(
                bankGUIConfig.depositButton().build(),
                event -> {
                    event.setCancelled(true);

                    final Player player = ((Player) event.getWhoClicked());
                    final long playerBalance = MLPEconomyType.MONEY.getBalance(player.getUniqueId());
                    final String formattedBal = numberFormat.format(playerBalance);

                    player.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_BANK_DEPOSIT_PROMPT.get(),
                            Placeholder.parsed("player_balance", formattedBal)
                    ));
                    sounds.get("planet-bank-deposit-prompt").play(player);
                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                        // Handle deposit action
                        new ChatCallback<>(player, ChatCallback.Parser.FORMATTED_LONG)
                                .onCondition(amount -> {
                                    if (amount <= 0) {
                                        player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.get()));
                                        sounds.get("positive-number").play(player);
                                        return false;
                                    }
                                    if (amount > playerBalance) {
                                        player.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_BANK_DEPOSIT_NOT_ENOUGH.get(),
                                                Placeholder.parsed("player_balance", formattedBal)
                                        ));
                                        sounds.get("planet-bank-deposit-not-enough").play(player);
                                        return false;
                                    }

                                    return true;
                                })
                                .onFail(amountStr -> {
                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.NOT_VALID_NUMBER.get(),
                                            Placeholder.parsed("input", amountStr)
                                    ));
                                    sounds.get("not-valid-number").play(player);
                                })
                                .onCancel(player1 -> {
                                    player1.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_DEPOSIT_CANCELLED.get()));
                                    sounds.get("planet-bank-deposit-cancelled").play(player1);
                                })
                                .onSuccess(amount ->
                                        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                            player.performCommand("planet bank deposit " + amount);
                                            taskScheduler.schedule(Tasks.later(INSTANCE, 8, ctx3 ->
                                                    player.performCommand("planet bank")
                                            ));
                                        }))
                                );
                    }));
                }
        );
    }

    private GuiItem getWithdrawButton() {
        return new GuiItem(
                bankGUIConfig.withdrawButton().build(),
                event -> {
                    event.setCancelled(true);

                    final Player player = ((Player) event.getWhoClicked());

                    player.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_BANK_WITHDRAW_PROMPT.get(),
                            Placeholder.parsed("bank_balance", numberFormat.format(planetBalance))
                    ));
                    sounds.get("planet-bank-withdraw-prompt").play(player);
                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        // Handle withdraw action
                        new ChatCallback<>(player, ChatCallback.Parser.FORMATTED_LONG)
                                .onCondition(amount -> {
                                    if (amount <= 0) {
                                        player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.get()));
                                        sounds.get("positive-number").play(player);
                                        return false;
                                    }

                                    return true;
                                })
                                .onFail(amountStr -> {
                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.NOT_VALID_NUMBER.get(),
                                            Placeholder.parsed("input", amountStr)
                                    ));
                                    sounds.get("not-valid-number").play(player);
                                })
                                .onCancel(player1 -> {
                                    player1.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_WITHDRAW_CANCELLED.get()));
                                    sounds.get("planet-bank-withdraw-cancelled").play(player1);
                                })
                                .onSuccess(amount ->
                                        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                            player.performCommand("planet bank withdraw " + amount);
                                            taskScheduler.schedule(Tasks.later(INSTANCE, 8, ctx3 ->
                                                    player.performCommand("planet bank")
                                            ));
                                        }))
                                );
                    }));
                }
        );
    }

    private GuiItem getInfoButton() {
        System.out.println("BALANCE = " + planetBalance + ", LIMIT = " + planetBankLimit);
        System.out.println("FORMATTED BALANCE = " + numberFormat.format(planetBalance) + ", FORMATTED LIMIT = " + numberFormat.format(planetBankLimit));
        return new GuiItem(
                bankGUIConfig.infoButton().clone()
                        .setTagResolvers(
                                Placeholder.parsed("bank_balance", numberFormat.format(planetBalance)),
                                Placeholder.parsed("bank_limit", numberFormat.format(planetBankLimit))
                        )
                        .build(),
                event -> event.setCancelled(true)
        );
    }
}
