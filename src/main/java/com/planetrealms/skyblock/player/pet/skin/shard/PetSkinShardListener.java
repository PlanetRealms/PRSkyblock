package com.planetrealms.skyblock.player.pet.skin.shard;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocket;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketItem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PetSkinShardListener implements Listener {
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onShardApply(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        final ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        final ItemStack cursorItem = event.getCursor();

        // Check if cursor is a shard and clicked item is a socket
        final PetSkinShardConfig shard = PetSkinShardItem.fromItem(cursorItem);
        if (shard == null) return;
        final PetSkinSocket socket = PetSkinSocketItem.fromItem(clickedItem);
        if (socket == null) return;

        // Check if shard doesn't already have all required shards applied
        if (socket.getAppliedShardIds().size() >= socket.getConfig().requiredShardAmount())
            return;

        if (ThreadLocalRandom.current().nextFloat() * 100 > shard.successChance()) {
            // remove the shard item
            cursorItem.setAmount(cursorItem.getAmount() - 1);
            player.setItemOnCursor(cursorItem.getAmount() > 0
                    ? cursorItem
                    : null
            );
            event.setCancelled(true);

            player.sendMessage(ColorUtils.color(PRMessages.PET_SHARD_APPLY_FAIL.get()));
            sounds.get("pet-shard-apply-fail").play(player);
                    
            return;
        }

        event.setCancelled(true);

        cursorItem.setAmount(cursorItem.getAmount() - 1);
        player.setItemOnCursor(cursorItem.getAmount() > 0
                ? cursorItem
                : null
        );

        socket.getAppliedShardIds().add(shard.id());
        event.setCurrentItem(PetSkinSocketItem.getItem(socket));

        player.sendMessage(ColorUtils.color(PRMessages.PET_SHARD_APPLY_SUCCESS.get()));
        sounds.get("pet-shard-apply-success").play(player);
    }
}
