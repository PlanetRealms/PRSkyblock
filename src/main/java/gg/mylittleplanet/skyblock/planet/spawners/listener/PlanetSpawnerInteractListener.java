package gg.mylittleplanet.skyblock.planet.spawners.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawner;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawnerInstance;
import gg.mylittleplanet.skyblock.planet.spawners.gui.ConfirmSpawnerPickupGUI;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypePDC;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Optional;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetSpawnerInteractListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetSpawnerTypeManager planetSpawnerTypeManager = INSTANCE.getPlanetSpawnerTypeManager();

    // do not ignoreCancelled because it's cancelled when it's AIR interaction
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        if (!event.getAction().isRightClick()) return;

        final Player player = event.getPlayer();
        final World playerWorld = player.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        final Block block = event.getClickedBlock();
        if (event.hasItem()) {
            final ItemStack itemStack = event.getItem();
            final ItemMeta itemMeta = itemStack.getItemMeta();

            final IPDCKey key = PlanetSpawnerTypePDC.INSTANCE;
            if (key.has(itemMeta)) {
                final PlanetSpawnerType type = this.planetSpawnerTypeManager.get(key.getString(itemMeta));
                if (type == null) return;

                // don't allow interact with spawner in hand, if there's no block
                // for some reason a block can be returned sometimes, but it's air
                if (!event.hasBlock() || block.getType() == Material.AIR) {
                    event.setCancelled(true);
                    return;
                }

                final Optional<PlanetSpawnerInstance> optional = this.getSpawner(planet, block);
                if (optional.isEmpty()) return;

                event.setCancelled(true);
                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                        player,
                        planet.getPlanetData(),
                        PlanetMemberSettingImpl.PLACE_AND_BREAK_SPAWNERS
                )) return;

                final PlanetSpawnerInstance instance = optional.get();
                if (player.isSneaking()) {
                    new ConfirmSpawnerPickupGUI(player, instance).show(player);
                    return;
                }

                final PlanetSpawner planetSpawner = instance.getPlanetSpawner();

                if (planetSpawner.getEntityType() != type.entityType()) {
                    player.sendMessage(ColorUtils.color(MLPMessages.CANNOT_STACK_ANOTHER_ENTITY.get()));
                    return;
                }

                if (planetSpawner.getStack() >= type.maxStack()) {
                    player.sendMessage(ColorUtils.color(
                            MLPMessages.MAX_SPAWNER_STACK_REACHED.get(),
                            Placeholder.parsed("max", type.maxStack() + "")
                    ));
                    return;
                }

                planetSpawner.setStack(planetSpawner.getStack() + 1);
                itemStack.setAmount(itemStack.getAmount() - 1);
                player.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SPAWNER_STACKED.get(),
                        Placeholder.parsed("current", planetSpawner.getStack() + ""),
                        Placeholder.parsed("max", type.maxStack() + "")
                ));
                INSTANCE.getSounds().get("planet-spawner-stacked").play(player);
                return;
            }
        }

        final Optional<PlanetSpawnerInstance> optional = this.getSpawner(planet, block);
        if (optional.isEmpty()) return;

        event.setCancelled(true);

        final PlanetSpawnerInstance instance = optional.get();
        if (player.isSneaking()) {
            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    player,
                    planet.getPlanetData(),
                    PlanetMemberSettingImpl.PLACE_AND_BREAK_SPAWNERS
            )) return;

            new ConfirmSpawnerPickupGUI(player, instance).show(player);
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.SPAWNER_CLICK_INFO.get(),
                Placeholder.parsed("stack", optional.get().getPlanetSpawner().getStack() + "")
        ));
    }

    private Optional<PlanetSpawnerInstance> getSpawner(PlanetInstance planet, Block block) {
        return Set.copyOf(planet.getActiveSpawners())
                .stream()
                .filter(planetSpawner -> planetSpawner.getLocation().getBlock().equals(block))
                .findFirst();
    }
}
