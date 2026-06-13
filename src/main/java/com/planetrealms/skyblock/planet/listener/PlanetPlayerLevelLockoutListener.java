package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.config.level.PlanetLevelConfig;
import com.planetrealms.skyblock.planet.config.level.PlanetLevelConfigManager;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetPlayerLevelLockoutListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetLevelConfigManager levelConfigManager = INSTANCE.getPlanetLevelConfigManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.hasItem()) return;

        final Player player = event.getPlayer();
        final World world = player.getWorld();

        final PlanetLevelConfig levelUpgrades = this.levelConfigManager.getData();

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(world.getName());
        final int currentLevel = planet == null ?
                1 :
                planet.getPlanetData().getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);

        final ItemStack itemStack = event.getItem();
        if (!itemStack.hasItemMeta()) return;

        final Material type = itemStack.getType();
        final ItemMeta itemMeta = itemStack.getItemMeta();

        final int requiredLevel = levelUpgrades.getRequiredLevel(type, itemMeta);
        if (requiredLevel <= currentLevel) return;

        player.sendMessage(ColorUtils.color(
                PRMessages.ITEM_LOCKED_OUT.get(),
                Placeholder.parsed("level", requiredLevel + "")
        ));
        INSTANCE.getSounds().get("item-locked-out").play(player);

        event.setCancelled(true);
    }
}
