package gg.mylittleplanet.skyblock.planet.spawners.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawner;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypePDC;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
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

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetSpawnerPlaceListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetSpawnerTypeManager planetSpawnerTypeManager = INSTANCE.getPlanetSpawnerTypeManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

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
            player.sendMessage(ColorUtils.color(MLPMessages.CANNOT_PLACE_SPAWNER_HERE.get()));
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
                    MLPMessages.MAX_SPAWNERS_REACHED.get(),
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
                MLPMessages.PLANET_SPAWNER_PLACED.get(),
                Placeholder.parsed("current", (currentSpawners + 1) + ""),
                Placeholder.parsed("max", maxSpawners + "")
        ));
        this.sounds.get("planet-spawner-placed").play(player);
    }
}
