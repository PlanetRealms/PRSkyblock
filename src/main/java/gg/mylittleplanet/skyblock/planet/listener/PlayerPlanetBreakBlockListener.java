package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.block.BlockBreakHandler;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenContext;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetBreakBlockListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.HIGH, this::onBreakBlock);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBreakBlock(BlockBreakEvent event) {
        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        final Block block = event.getBlock();
        if (!this.passBlockBreak(player, event, block))
            return;

        final PlanetData planetData = planet.getPlanetData();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());

        // might need to do internally if it becomes a performance issue bcs of additional event calls
        final PlayerPlanetBlockBreakEvent playerEvent = new PlayerPlanetBlockBreakEvent(planet, mlpPlayer, block, event.isDropItems());
        if (!playerEvent.callEvent()) {
            event.setCancelled(true);
            return;
        }

        event.setDropItems(playerEvent.isDropItems());

        if (planet.getPlayerOwnedBlocks().contains(block)) {
            planet.removePlayerOwnedBlock(block);
            return;
        }

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();

        final MomentumData momentumData = mlpPlayer.getMomentumData();
        final Material material = block.getType();
        final PlanetSkillConfig.PointsData pointData = this.skillManager.get(PlanetSkillType.MINING)
                .getPointsFromSubtype(material.name());

        planetData.addPoints(
                PlanetPointsSourceType.BLOCKS_BROKEN,
                new BlocksBrokenContext(pointData.basePoints(), pointData.amplifiedPoints(), 1, mlpPlayer, material)
        );
        if (pointData.basePoints() > 0) {
            momentumData.renewMomentum(mlpPlayer, MomentumActionType.MINING, material.name());
            this.grindAction(mlpPlayer, petInstance, PlanetSkillType.MINING);
        }
        
        final PlanetSkillConfig.PointsData cropPoints = this.skillManager.get(PlanetSkillType.FARMING)
                .getPointsFromSubtype(material.name());

        if (block.getBlockData() instanceof Ageable ageable && ageable.getAge() != ageable.getMaximumAge()) return;

        planetData.addPoints(
                PlanetPointsSourceType.CROPS_FARMED,
                new CropsFarmedContext(cropPoints.basePoints(), cropPoints.amplifiedPoints(), 1, mlpPlayer, material)
        );

        if (cropPoints.basePoints() > 0) {
            momentumData.renewMomentum(mlpPlayer, MomentumActionType.FARMING, material.name());
            this.grindAction(mlpPlayer, petInstance, PlanetSkillType.FARMING);
        }
    }

    private void grindAction(MLPPlayer mlpPlayer, PlayerPetInstance petInstance, PlanetSkillType skillType) {
        if (petInstance == null) return;

        final var context = new GrindingActionAbilityExecutionContext(skillType, new PlayerActionContext(mlpPlayer));
        final var execution = new PetAbilityExecution(context, petInstance);

        // ability was executed
        PetAbilities.REGISTRY.GRINDING_ACTION.handle(execution);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBucketFill(PlayerBucketFillEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlock();
        if (!this.passBlockBreak(player, event, block)) return;

        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (planet.getPlayerOwnedBlocks().contains(block)) {
            planet.removePlayerOwnedBlock(block);
            return;
        }
    }

    private boolean passBlockBreak(Player player, Cancellable event, Block block) {
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return false;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_YOUR_PLANET.get()));
            MLPSkyblock.INSTANCE.getSounds().get("planet-not-your-planet").play(player);
            event.setCancelled(true);
            return false;
        }

        if (!planet.contains(block)) {
            event.setCancelled(true);
            return false;
        }

        final PlanetData planetData = planet.getPlanetData();
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetData,
                PlanetMemberSettingImpl.BREAK_BLOCKS
        )) {
            event.setCancelled(true);
            return false;
        }

        return true;
    }
}
