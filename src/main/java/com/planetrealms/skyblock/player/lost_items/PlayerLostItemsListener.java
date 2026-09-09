package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PlayerNetworkJoinEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

@PRListener
public class PlayerLostItemsListener implements Listener {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerNetworkJoinEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Player player = prPlayer.getOnlinePlayer();

        if (!prPlayer.getLostItems().isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.PLAYER_LOST_ITEMS_NOT_EMPTY_NOTIFY.get(),
                    Placeholder.parsed("item_count", String.valueOf(prPlayer.getLostItems().size()))
            ));
            sounds.get("player-lost-items-not-empty-notify").play(player);
        }
    }
}
