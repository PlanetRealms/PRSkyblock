package com.planetrealms.skyblock.player.fishing;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.toolkit.utils.InvUtils;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

@UtilityClass
public class FishLootFullInvHandler {

    public static void handleFullInventory(@NotNull Player player, @NotNull Collection<ItemStack> leftoverDrops) {
        if (leftoverDrops.isEmpty()) return;

        final Component text = ColorUtils.color("<red><b>YOUR INVENTORY IS FULL! <reset><white>To claim all your fishing loot ");
        final Component clickHere = genClickComponent(player, leftoverDrops);

        player.sendMessage(text.append(clickHere));
    }

    private Component genClickComponent(Player player, Collection<ItemStack> leftoverDrops) {
        return ColorUtils.color(
                        "<green><b><hover:show_text:'Click to claim items<newline>Your inventory needs to have enough space!'>CLICK HERE</hover>"
                )
                .clickEvent(ClickEvent.callback(_ -> {
                            if (!InvUtils.canFit(player.getInventory(), leftoverDrops)) {
                                player.sendMessage(ColorUtils.color("<red><b>YOUR INVENTORY IS STILL FULL! <reset><white>Make sure you have enough space to claim your fishing loot."));
                                return;
                            }
                            player.getInventory().addItem(leftoverDrops.toArray(ItemStack[]::new));
                        },
                        ClickCallback.Options.builder()
                                .uses(ClickCallback.UNLIMITED_USES)
                                .build()
                ));
    }
}
