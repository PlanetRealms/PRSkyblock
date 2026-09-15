package com.planetrealms.skyblock.ability.impl.place;

import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.impl.AgeableCrop;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.CropUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class ReplantAbilityExecutor extends AbilityExecutor<ReplantAbility, ReplantAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull ReplantAbility ability, @NotNull ReplantAbilityExecutionContext context) {
        final var prPlayer = context.getPlayer();
        final var player = prPlayer.getOnlinePlayer();
        final var tool = player.getInventory().getItemInMainHand();
        if (!tool.getType().name().endsWith("_HOE")) return false;

        final var block = context.getBlock();
        final Material cropMaterial = CropUtils.getCropMaterial(block.getType());
        final Material blockMaterial = CropUtils.getBlockMaterial(block.getType());
        if (blockMaterial == null || cropMaterial == null) return false;

        final var planetManager = INSTANCE.getPlanetManager();
        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(block.getWorld().getName());
        if (planetInstance == null) return false;

        if (!this.playerHasTheBlock(player, cropMaterial) || !this.isCorrectCrop(planetInstance, block)) return false;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 3L, ctx -> {
            block.setType(blockMaterial);
            planetInstance.addPlayerOwnedBlock(block);
            planetInstance.addNewCrop(block);
        }));
        return true;
    }

    public boolean playerHasTheBlock(@NotNull Player player, @NotNull Material material) {
        return player.getInventory().contains(material);
    }

    public boolean isCorrectCrop(@NotNull PlanetInstance planetInstance, @NotNull Block block) {
        final var cropInstance = planetInstance.getActiveCrops().stream()
                .filter(crop -> crop.isBaseBlock(block))
                .findFirst()
                .orElse(null);
        if (cropInstance == null) return false;
        if (!cropInstance.isBaseBlock(block)) return false;
        if (cropInstance instanceof AgeableCrop ageableCrop)
            return !ageableCrop.canGrow();

        return true;
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

}
