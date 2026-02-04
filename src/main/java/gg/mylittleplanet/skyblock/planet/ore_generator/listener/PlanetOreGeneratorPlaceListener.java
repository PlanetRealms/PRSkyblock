package gg.mylittleplanet.skyblock.planet.ore_generator.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.ore_generator.PlanetOreGenerator;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypeManager;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypePDC;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetOreGeneratorPlaceListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetOreGeneratorTypeManager generatorTypeManager = INSTANCE.getPlanetOreGeneratorTypeManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event) {
        final ItemStack itemStack = event.getItemInHand();
        final ItemMeta itemMeta = itemStack.getItemMeta();

        final IPDCKey key = PlanetOreGeneratorTypePDC.INSTANCE;
        if (!key.has(itemMeta)) return;

        final String typeStr = key.getString(itemMeta);
        final PlanetOreGeneratorType type = this.generatorTypeManager.get(typeStr);
        if (type == null) return;

        final Player player = event.getPlayer();
        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.CANNOT_PLACE_ORE_GENERATOR_HERE.get()));
            event.setCancelled(true);
            return;
        }

        final PlanetData planetData = planet.getPlanetData();
        final int gens = planetData.getOreGenerators().size();
        final int slots = planetData.getOreGeneratorSlots();
        if (gens >= slots) {
            player.sendMessage(ColorUtils.color(MLPMessages.MAXIMUM_ORE_GENERATORS_REACHED.get()));
            this.sounds.get("max-planet-generators-reached").play(player);
            event.setCancelled(true);
            return;
        }

        final LocationData locationData = LocationDataParser.fromBukkitLocation(event.getBlockPlaced().getLocation());

        final PlanetOreGenerator planetOreGenerator = new PlanetOreGenerator(locationData, type.id());
        planet.addNewGenerator(planetOreGenerator);

        this.sounds.get("planet-generator-placed").play(player);

        final int slotsRemaining = slots - (gens + 1);
        player.sendMessage(ColorUtils.color(
                MLPMessages.PLACED_ORE_GENERATOR.get(),
                Placeholder.parsed("slots", slotsRemaining + "")
        ));
    }
}
