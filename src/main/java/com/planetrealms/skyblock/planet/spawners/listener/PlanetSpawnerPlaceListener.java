package com.planetrealms.skyblock.planet.spawners.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawner;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerTypePDC;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import com.planetrealms.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.World;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetSpawnerPlaceListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetSpawnerTypeManager planetSpawnerTypeManager = INSTANCE.getPlanetSpawnerTypeManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent event) {
        final ItemStack itemStack = event.getItemInHand();
        final ItemMeta itemMeta = itemStack.getItemMeta();

        final IPDCKey key = PlanetSpawnerTypePDC.INSTANCE;
        if (!key.has(itemMeta)) return;

        final PlanetSpawnerType type = this.planetSpawnerTypeManager.get(key.getString(itemMeta));
        if (type == null) return;

        final Player player = event.getPlayer();
        final World playerWorld = player.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) {
            player.sendMessage(ColorUtils.color(PRMessages.CANNOT_PLACE_SPAWNER_HERE.get()));
            event.setCancelled(true);
            return;
        }

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planet.getPlanetData(),
                PlanetMemberSettingImpl.PLACE_AND_BREAK_SPAWNERS
        )) {
            event.setCancelled(true);
            return;
        }

        final int currentSpawners = planet.getActiveSpawners().size();
        final int maxSpawners = planet.getPlanetData().getUpgrades().getMaxSpawners();
        if (currentSpawners >= maxSpawners) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.MAX_SPAWNERS_REACHED.get(),
                    Placeholder.parsed("max", maxSpawners + "")
            ));
            event.setCancelled(true);
            return;
        }

        final LocationData locationData = LocationDataParser.fromBukkitLocation(event.getBlockPlaced().getLocation());

        final PlanetSpawner planetSpawner = new PlanetSpawner(locationData, type.entityType(), 1, type.spawnCooldown());
        planet.addNewSpawner(planetSpawner);

        if (event.getBlockPlaced().getState() instanceof CreatureSpawner spawner) {
            spawner.setSpawnedType(type.entityType());
            spawner.update();
        }

        player.sendMessage(ColorUtils.color(
                PRMessages.PLANET_SPAWNER_PLACED.get(),
                Placeholder.parsed("current", (currentSpawners + 1) + ""),
                Placeholder.parsed("max", maxSpawners + "")
        ));
        this.sounds.get("planet-spawner-placed").play(player);
    }
}
