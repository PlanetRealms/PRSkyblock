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
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBankGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, 3);

    private final PlanetData planetData;
    private final PlanetBankGUIConfig bankGUIConfig;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public PlanetBankGUI(@NotNull PlanetData planetData) {
        super(
                3,
                ComponentHolder.of(ColorUtils.color(
                        planetData.getPlanetConfig().bankGUI().title()
                ))
        );

        this.planetData = planetData;
        this.bankGUIConfig = planetData.getPlanetConfig().bankGUI();

        this.initialize();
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
                                .onSuccess(amount -> {
                                    long newBalance = planetData.getPlanetBankBalance() + amount;
                                    planetData.setPlanetBankBalance(newBalance);
                                    MLPEconomyType.MONEY.withdraw(player.getUniqueId(), BigDecimal.valueOf(amount));

                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_BANK_DEPOSIT_SUCCESS.getValue(),
                                            Placeholder.parsed("amount", String.valueOf(amount)),
                                            Placeholder.parsed("planet_balance", String.valueOf(newBalance))
                                    ));
                                    sounds.get("planet-bank-deposit-success").play(player);

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            planetDataManager.saveValue(planetData)
                                    ));
                                    new PlanetBankGUI(planetData).show(player);
                                });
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
                    final long planetBalance = planetData.getPlanetBankBalance();

                    player.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_BANK_WITHDRAW_PROMPT.getValue(),
                            Placeholder.parsed("planet_balance", String.valueOf(planetBalance))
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
                                    if (amount > planetBalance) {
                                        player.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_BANK_WITHDRAW_NOT_ENOUGH.getValue(),
                                                Placeholder.parsed("planet_balance", String.valueOf(planetBalance))
                                        ));
                                        sounds.get("planet-bank-withdraw-not-enough").play(player);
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
                                .onSuccess(amount -> {
                                    long newBalance = planetBalance - amount;
                                    planetData.setPlanetBankBalance(newBalance);
                                    MLPEconomyType.MONEY.deposit(player.getUniqueId(), BigDecimal.valueOf(amount));

                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_BANK_WITHDRAW_SUCCESS.getValue(),
                                            Placeholder.parsed("amount", String.valueOf(amount)),
                                            Placeholder.parsed("planet_balance", String.valueOf(newBalance))
                                    ));
                                    sounds.get("planet-bank-withdraw-success").play(player);

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            planetDataManager.saveValue(planetData)
                                    ));

                                    new PlanetBankGUI(planetData).show(player);
                                });
                    }));
                }
        );
    }

    private GuiItem getInfoButton() {
        return new GuiItem(
                bankGUIConfig.infoButton()
                        .setTagResolvers(
                                Placeholder.parsed("bank_balance", String.valueOf(planetData.getPlanetBankBalance()))
                        )
                        .build(),
                event -> event.setCancelled(true)
        );
    }
}
