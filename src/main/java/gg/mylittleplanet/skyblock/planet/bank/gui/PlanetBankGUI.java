package gg.mylittleplanet.skyblock.planet.bank.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.bank.config.PlanetBankGUIConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBankGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, 3);

    private final PlanetBankGUIConfig bankGUIConfig;
    private final long planetBalance;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PlanetBankGUI(@NotNull String templateName, long planetBalance) {
        super(
                3,
                ComponentHolder.of(ColorUtils.color(
                        getPlanetConfig(templateName).bankGUI().title()
                ))
        );

        this.bankGUIConfig = getPlanetConfig(templateName).bankGUI();
        System.out.println("CONSTRUCTOR PLANET BALANCE = " + planetBalance);
        this.planetBalance = planetBalance;

        this.initialize();
    }

    private static PlanetConfig getPlanetConfig(@NotNull String templateName) {
        return INSTANCE.getPlanetConfigManager().get(templateName);
    }

    private void initialize() {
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

                    player.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_BANK_DEPOSIT_PROMPT.getValue(),
                            Placeholder.parsed("player_balance", String.valueOf(playerBalance))
                    ));
                    sounds.get("planet-bank-deposit-prompt").play(player);
                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                        // Handle deposit action
                        new ChatCallback<>(player, ChatCallback.Parser.INTEGER)
                                .onCondition(amount -> {
                                    if (amount <= 0) {
                                        player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.getValue()));
                                        sounds.get("positive-number").play(player);
                                        return false;
                                    }
                                    if (amount > playerBalance) {
                                        player.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_BANK_DEPOSIT_NOT_ENOUGH.getValue(),
                                                Placeholder.parsed("player_balance", String.valueOf(playerBalance))
                                        ));
                                        sounds.get("planet-bank-deposit-not-enough").play(player);
                                        return false;
                                    }

                                    return true;
                                })
                                .onFail(amountStr -> {
                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.NOT_VALID_NUMBER.getValue(),
                                            Placeholder.parsed("input", amountStr)
                                    ));
                                    sounds.get("not-valid-number").play(player);
                                })
                                .onCancel(player1 -> {
                                    player1.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_DEPOSIT_CANCELLED.getValue()));
                                    sounds.get("planet-deposit-cancelled").play(player1);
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
                            MLPMessages.PLANET_BANK_WITHDRAW_PROMPT.getValue(),
                            Placeholder.parsed("bank_balance", String.valueOf(planetBalance))
                    ));
                    sounds.get("planet-bank-withdraw-prompt").play(player);
                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                        // Handle withdraw action
                        new ChatCallback<>(player, ChatCallback.Parser.INTEGER)
                                .onCondition(amount -> {
                                    if (amount <= 0) {
                                        player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.getValue()));
                                        sounds.get("positive-number").play(player);
                                        return false;
                                    }

                                    return true;
                                })
                                .onFail(amountStr -> {
                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.NOT_VALID_NUMBER.getValue(),
                                            Placeholder.parsed("input", amountStr)
                                    ));
                                    sounds.get("not-valid-number").play(player);
                                })
                                .onCancel(player1 -> {
                                    player1.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_WITHDRAW_CANCELLED.getValue()));
                                    sounds.get("planet-withdraw-cancelled").play(player1);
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
        System.out.println("INFO BUTTON PLANET BALANCE = " + planetBalance);
        return new GuiItem(
                bankGUIConfig.infoButton()
                        .setTagResolvers(
                                Placeholder.parsed("bank_balance", String.valueOf(planetBalance))
                        )
                        .build(),
                event -> event.setCancelled(true)
        );
    }
}
