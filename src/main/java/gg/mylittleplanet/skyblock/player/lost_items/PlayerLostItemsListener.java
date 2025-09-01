package gg.mylittleplanet.skyblock.player.lost_items;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

@MLPListener
public class PlayerLostItemsListener implements Listener {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerNetworkJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();

        if (!mlpPlayer.getLostItems().isEmpty()) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_LOST_ITEMS_NOT_EMPTY_NOTIFY.getValue(),
                    Placeholder.parsed("item_count", String.valueOf(mlpPlayer.getLostItems().size()))
            ));
            sounds.get("player-lost-items-not-empty-notify").play(player);
        }
    }
}
