package gg.mylittleplanet.skyblock.player.pet.shard;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.player.pet.socket.PetSocket;
import gg.mylittleplanet.skyblock.player.pet.socket.PetSocketItem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PetShardListener implements Listener {
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler
    private void onShardApply(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        final ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        final ItemStack cursorItem = event.getCursor();

        // Check if cursor is a shard and clicked item is a socket
        final PetShardConfig shard = PetShardItem.fromItem(cursorItem);
        final PetSocket socket = PetSocketItem.fromItem(clickedItem);
        if (shard == null || socket == null) return;

        // Check if shard doesn't already have all required shards applied
        if (socket.appliedShardIds().size() >= socket.config().requiredShardAmount())
            return;

        if (ThreadLocalRandom.current().nextFloat() * 100 > shard.successChance()) {
            // FIXME Play fail sound and send message
            player.sendMessage("no luck haha");
            return;
        }

        event.setCancelled(true);

        cursorItem.setAmount(cursorItem.getAmount() - 1);
        event.setCursor(cursorItem.getAmount() > 0
                ? cursorItem
                : null
        );
        event.setCurrentItem(PetSocketItem.getItem(socket));

        // FIXME Play sound and send message
        player.sendMessage("success haha");
    }
}
