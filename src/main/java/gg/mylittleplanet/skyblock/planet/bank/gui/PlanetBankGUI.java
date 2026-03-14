package gg.mylittleplanet.skyblock.planet.bank.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBankGUI extends ConfigChestGUI {
    private final StaticPane pane = new StaticPane(9, 3);

    private final long planetBalance;
    private final long planetBankLimit;

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final NumberFormat numberFormat = INSTANCE.getCompactNumberFormat();

    public PlanetBankGUI(@NotNull RemotePlanetData remotePlanetData) {
        super("planet_bank");

        this.planetBalance = remotePlanetData.getBankBalance();
        this.planetBankLimit = remotePlanetData.getUpgrades().getBankLimit();

        this.addResolver(Placeholder.parsed("bank_balance", numberFormat.format(planetBalance)));
        this.addResolver(Placeholder.parsed("bank_limit", numberFormat.format(planetBankLimit)));

        final float percentage = ((float) planetBalance / planetBalance) * 100.0f;
        this.addResolver(Placeholder.parsed("bank_percentage", NumberUtils.roundBy(percentage, 1) + ""));

        this.initialize();
    }

    @Override
    public void fill() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.setButton(pane, "deposit", new TagResolver[0], this::depositAction);
        this.setButton(pane, "withdraw", new TagResolver[0], this::withdrawAction);
        this.setButton(
                pane,
                "info",
                new TagResolver[0],
                event -> event.setCancelled(true)
        );
        this.addPane(Slot.fromIndex(0), pane);
    }

    private void depositAction(InventoryClickEvent event) {
        event.setCancelled(true);

        final Player player = ((Player) event.getWhoClicked());
        final long playerBalance = MLPEconomyType.MONEY.getBalance(player.getUniqueId());
        final String formattedBal = numberFormat.format(playerBalance);

        sounds.get("planet-bank-deposit-prompt").play(player);
        player.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_PROMPT.get(),
                Placeholder.parsed("player_balance", formattedBal)
        ));

        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
            // Handle deposit action
            new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, player)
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
                    .onCancel(() -> {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_DEPOSIT_CANCELLED.get()));
                        sounds.get("planet-bank-deposit-cancelled").play(player);
                    })
                    .onSuccess(amount ->
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                player.performCommand("planet bank deposit " + amount);
                                taskScheduler.schedule(Tasks.later(INSTANCE, 8, ctx3 ->
                                        player.performCommand("planet bank")
                                ));
                            }))
                    )
                    .display();
        }));
    }

    private void withdrawAction(InventoryClickEvent event) {

        event.setCancelled(true);

        final Player player = ((Player) event.getWhoClicked());

        sounds.get("planet-bank-withdraw-prompt").play(player);
        player.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_PROMPT.get(),
                Placeholder.parsed("bank_balance", numberFormat.format(planetBalance))
        ));

        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

            // Handle withdraw action
            new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, player)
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
                    .onCancel(() -> {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BANK_WITHDRAW_CANCELLED.get()));
                        sounds.get("planet-bank-withdraw-cancelled").play(player);
                    })
                    .onSuccess(amount ->
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                player.performCommand("planet bank withdraw " + amount);
                                taskScheduler.schedule(Tasks.later(INSTANCE, 8, ctx3 ->
                                        player.performCommand("planet bank")
                                ));
                            }))
                    )
                    .display();
        }));
    }
}
