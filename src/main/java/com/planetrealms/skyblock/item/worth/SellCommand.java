package com.planetrealms.skyblock.item.worth;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.sell.PlayerSellEvent;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class SellCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public SellCommand() {
        super("sell");

        this.executesPlayer((player, args) -> {
                    final PRPlayer PRPlayer = playerManager.getFromCache(player.getUniqueId());

                    INSTANCE.getSounds().get("sell-gui-open").play(player);
                    new SellGUI(PRPlayer).show(player);
                })
                .then(new LiteralArgument("hand")
                        .executesPlayer((player, args) -> {
                            final ItemStack itemStack = player.getInventory().getItemInMainHand();

                            if (ItemWorthConfig.getWorth(itemStack.getType(), itemStack.getItemMeta()) <= 0) {
                                player.sendMessage(ColorUtils.color(PRMessages.SELL_HAND_NO_VALUE.get()));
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

                            final PRPlayer PRPlayer = playerManager.getFromCache(player.getUniqueId());
                            new PlayerSellEvent(PRPlayer, worthMap).callEvent();

                            final int totalWorth = worthMap.values()
                                    .stream()
                                    .mapToInt(value -> value)
                                    .sum();

                            PRPlayer.modifyCurrencySafely(PREconomyType.MONEY, totalWorth);

                            player.sendMessage(ColorUtils.color(
                                    PRMessages.SELL_HAND_SOLD.get(),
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
                                player.sendMessage(ColorUtils.color(PRMessages.SELL_ALL_NO_VALUE.get()));
                                sounds.get("sell-all-no-value").play(player);
                                return;
                            }

                            final Map<ItemStack, Integer> worthMap = toSell.stream()
                                    .collect(Collectors.toMap(
                                                    item -> item,
                                                    item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount()
                                            )
                                    );

                            final PRPlayer PRPlayer = playerManager.getFromCache(player.getUniqueId());
                            new PlayerSellEvent(PRPlayer, worthMap).callEvent();

                            final int totalWorth = worthMap.values()
                                    .stream()
                                    .mapToInt(value -> value)
                                    .sum();

                            PRPlayer.modifyCurrencySafely(PREconomyType.MONEY, totalWorth);

                            player.sendMessage(ColorUtils.color(
                                    PRMessages.SELL_ALL_SOLD.get(),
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
