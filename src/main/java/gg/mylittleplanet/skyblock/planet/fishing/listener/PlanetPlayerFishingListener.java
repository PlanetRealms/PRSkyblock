package gg.mylittleplanet.skyblock.planet.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerFishingListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerStartFishing(PlayerStartFishingEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;

        final String worldName = player.getWorld().getName();
        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) return;

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);
        if (planetInstance == null) return;

        final PlanetUpgrades upgrades = planetInstance.getPlanetData().getUpgrades();

        final FishHook fishHook = event.getBukkitEvent().getHook();

        final var attribute = mlpPlayer.getAttributes().get(PlayerAttribute.FISH_TIME_MULTIPLIER);
        final double fishingSpeedBonus = attribute.getFinalAmount().doubleValue();
        final int minWait = (int) (upgrades.getFishingMinWaitTicks() / fishingSpeedBonus);
        final int maxWait = (int) (upgrades.getFishingMaxWaitTicks() / fishingSpeedBonus);

        fishHook.setWaitTime(minWait, maxWait);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerCaughtFish(PlayerFishingSuccessEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;

        final String worldName = player.getWorld().getName();
        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) return;

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);
        if (planetInstance == null) return;

        final PlanetData planetData = planetInstance.getPlanetData();

        final ItemStack fish = event.getCaughtItem();
        final Material material = fish.getType();
        final double points = skillManager.get(PlanetSkillType.FISHING).getPointsFromSubtype(material.name());

        // FIXME this won't work on lava fishing! We might need some way to add planet points even if not loaded here (remotely)
        planetData.addPoints(
                PlanetPointsSourceType.FISH_CAUGHT,
                new FishCaughtContext(points, fish.getAmount(), mlpPlayer, fish.getType())
        );
        mlpPlayer.getMomentumData().renewMomentum(mlpPlayer, MomentumActionType.FISHING, material.name());
    }
}
