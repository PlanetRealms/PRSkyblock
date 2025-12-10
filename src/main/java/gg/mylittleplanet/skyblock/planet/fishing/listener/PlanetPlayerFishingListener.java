package gg.mylittleplanet.skyblock.planet.fishing.listener;

import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPointsUtils;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtContext;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerFishingListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerStartFishing(PlayerStartFishingEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (!planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);

        final PlanetUpgrades upgrades = remotePlanetData.getUpgrades();

        final FishHook fishHook = event.getBukkitEvent().getHook();

        final var attribute = mlpPlayer.getAttributes().getFishTimeMultiplier().getValue();
        final double fishingSpeedBonus = attribute.getFinalAmount();
        final int minWait = (int) (upgrades.getFishingMinWaitTicks() / fishingSpeedBonus);
        final int maxWait = (int) (upgrades.getFishingMaxWaitTicks() / fishingSpeedBonus);

        fishHook.setWaitTime(minWait, maxWait);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerCaughtFish(PlayerFishingSuccessEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (planetWorldManager.isPlanetWorld(worldName) && !planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        final Item fish = event.getCaughtItem();
        final ItemStack fishItem = fish.getItemStack();
        final Material material = fishItem.getType();
        final double points = skillManager.get(PlanetSkillType.FISHING).getPointsFromSubtype(material.name());

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        PlanetPointsUtils.addPoints(
                planetId,
                PlanetPointsSourceType.FISH_CAUGHT,
                new FishCaughtContext(points, fishItem.getAmount(), mlpPlayer, fishItem.getType())
        );

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new GrindingActionAbilityExecutionContext(PlanetSkillType.FISHING, new PlayerActionContext(mlpPlayer));
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed
            PetAbilities.REGISTRY.GRINDING_ACTION.handle(execution);
        }

        mlpPlayer.getMomentumData().renewMomentum(mlpPlayer, MomentumActionType.FISHING, material.name());
    }
}
