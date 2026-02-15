package gg.mylittleplanet.skyblock.item.fake.worth;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.sell.PlayerSellEvent;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SellCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public SellCommand() {
        super("sell");

        this.executesPlayer((player, args) -> {
                    final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());

                    INSTANCE.getSounds().get("sell-gui-open").play(player);
                    new SellGUI(mlpPlayer).show(player);
                })
                .then(new LiteralArgument("hand")
                        .executesPlayer((player, args) -> {
                            final ItemStack itemStack = player.getInventory().getItemInMainHand();
                            if (ItemWorthConfig.getWorth(itemStack.getType(), itemStack.getItemMeta()) <= 0) {
                                player.sendMessage(ColorUtils.color(MLPMessages.SELL_HAND_NO_VALUE.get()));
                                sounds.get("sell-hand-no-value").play(player);
                                return;
                            }

                            final List<ItemStack> toSell = Arrays.stream(player.getInventory().getContents())
                                    .filter(Objects::nonNull)
                                    .filter(item -> item.isSimilar(itemStack))
                                    .toList();

                            final Map<ItemStack, Integer> worthMap = toSell.stream()
                                    .collect(Collectors.toMap(
                                                    item -> item,
                                                    item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount()
                                            )
                                    );

                            final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
                            new PlayerSellEvent(mlpPlayer, worthMap).callEvent();

                            final int totalWorth = worthMap.values()
                                    .stream()
                                    .mapToInt(value -> value)
                                    .sum();

                            mlpPlayer.modifyCurrencySafely(MLPEconomyType.MONEY, totalWorth);

                            player.sendMessage(ColorUtils.color(
                                    MLPMessages.SELL_HAND_SOLD.get(),
                                    Placeholder.parsed("item_count", String.valueOf(toSell.stream()
                                            .mapToInt(ItemStack::getAmount)
                                            .sum())
                                    ),
                                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
                            ));
                            sounds.get("sell-hand-sold").play(player);

                            player.getInventory().removeItem(toSell.toArray(ItemStack[]::new));
                        })
                )
                .then(new LiteralArgument("all")
                        .executesPlayer((player, args) -> {
                            final List<ItemStack> toSell = Arrays.stream(player.getInventory().getContents())
                                    .filter(Objects::nonNull)
                                    .filter(item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) > 0)
                                    .toList();

                            if (toSell.isEmpty()) {
                                player.sendMessage(ColorUtils.color(MLPMessages.SELL_ALL_NO_VALUE.get()));
                                sounds.get("sell-all-no-value").play(player);
                                return;
                            }

                            final Map<ItemStack, Integer> worthMap = toSell.stream()
                                    .collect(Collectors.toMap(
                                                    item -> item,
                                                    item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount()
                                            )
                                    );

                            final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
                            new PlayerSellEvent(mlpPlayer, worthMap).callEvent();

                            final int totalWorth = worthMap.values()
                                    .stream()
                                    .mapToInt(value -> value)
                                    .sum();

                            mlpPlayer.modifyCurrencySafely(MLPEconomyType.MONEY, totalWorth);

                            player.sendMessage(ColorUtils.color(
                                    MLPMessages.SELL_ALL_SOLD.get(),
                                    Placeholder.parsed("item_count", String.valueOf(toSell.stream()
                                            .mapToInt(ItemStack::getAmount)
                                            .sum())
                                    ),
                                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
                            ));
                            sounds.get("sell-all-sold").play(player);

                            player.getInventory().removeItem(toSell.toArray(ItemStack[]::new));
                        })
                );
    }
}
