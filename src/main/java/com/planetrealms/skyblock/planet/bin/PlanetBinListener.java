package com.planetrealms.skyblock.planet.bin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import oshi.util.tuples.Pair;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Listens for item drops and pickups on planets, managing items that fall below the bin level.
 * Items that fall below the bin level are removed and added to the planet's binned items.
 */
@PRListener
public class PlanetBinListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final Cache<UUID, Item> trackedItems = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(15))
            .build();
    private final Cache<UUID, Pair<UUID, UUID>> itemToPlanetAndPlayer = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(15))
            .build();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public PlanetBinListener() {
        this.runCheckTask();
    }

    private void runCheckTask() {
        taskScheduler.schedule(Tasks.timerAsync(INSTANCE, 0, 5, ctx -> {
            for (Map.Entry<UUID, Item> entry : trackedItems.asMap().entrySet()) {
                final Item item = entry.getValue();
                if (!item.isValid() || item.isDead()) {
                    trackedItems.invalidate(entry.getKey());
                    itemToPlanetAndPlayer.invalidate(entry.getKey());
                    continue;
                }

                final Pair<UUID, UUID> uuidPair = itemToPlanetAndPlayer.getIfPresent(entry.getKey());
                if (uuidPair == null) continue;
                final PlanetInstance planetInstance = planetManager.get(uuidPair.getA());
                if (planetInstance == null) continue;
                final PlanetData planetData = planetInstance.getPlanetData();

                final PlanetConfig planetConfig = planetData.getPlanetConfig();
                final PlanetBinConfig planetBinConfig = planetConfig.binConfig();

                if (item.getLocation().getY() < planetBinConfig.getYLevel()) {
                    trackedItems.invalidate(entry.getKey());
                    itemToPlanetAndPlayer.invalidate(entry.getKey());

                    final ItemStack itemStack = item.getItemStack().clone();
                    planetData.addItemsToBin(new BinnedItem(
                            itemStack,
                            System.currentTimeMillis() + planetBinConfig.getItemExpiryMillis()
                    ));

                    final UUID playerUUID = uuidPair.getB();
                    final Player player = Bukkit.getPlayer(playerUUID);
                    if (player != null && planetData.getMembersUUIDs(true).contains(playerUUID)) {
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLANET_BIN_NOTIFY.get(),
                                Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack)
                                        .hoverEvent(itemStack)
                                ),
                                Placeholder.parsed("item_count", String.valueOf(itemStack.getAmount()))
                        ));
                        sounds.get("planet-bin-notify").play(player);
                    }


                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                            item.remove()
                    ));
                }
            }
        }));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onItemDrop(PlayerDropItemEvent event) {
        final Player player = event.getPlayer();
        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planetInstance == null) return;

        final PlanetData planetData = planetInstance.getPlanetData();

        Item droppedItem = event.getItemDrop();
        trackedItems.put(droppedItem.getUniqueId(), droppedItem);
        itemToPlanetAndPlayer.put(droppedItem.getUniqueId(), new Pair<>(planetData.getPlanetId(), player.getUniqueId()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onItemPickup(EntityPickupItemEvent event) {
        UUID itemUUID = event.getItem().getUniqueId();
        trackedItems.invalidate(itemUUID);
        itemToPlanetAndPlayer.invalidate(itemUUID);
    }
    
    // notify player when he goes to his planet that he has items in the bin
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerPlanetEnterEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final PlanetInstance planetInstance = event.getPlanetInstance();

        // only notify if he joined his own planet
        if (!playerManager.getPlanetIdForPlayer(prPlayer.getPlayerId()).equals(planetInstance.getPlanetId())) return;
        
        final PlanetData planetData = planetInstance.getPlanetData();
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            planetData.filterBinnedItems();
            if (planetData.getBinnedItems().isEmpty()) return;

            final var player = prPlayer.getOnlinePlayer();

            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    player,
                    planetData,
                    PlanetMemberSettingImpl.PLANET_BIN
            )) return;

            player.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_BIN_HAS_ITEMS.get(),
                    Placeholder.parsed("item_count", String.valueOf(planetData.getBinnedItems().size()))
            ));
            sounds.get("planet-bin-has-items").play(player);
        }));
    }
}