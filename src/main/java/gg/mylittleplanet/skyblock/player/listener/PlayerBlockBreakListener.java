package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@MLPListener
public class PlayerBlockBreakListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final Block block = event.getBlock();
        final ItemStack tool = player.getInventory().getItemInMainHand();

        final boolean dropItems = event.isDropItems() && player.getGameMode() != GameMode.CREATIVE;
        boolean smelted;
        final List<ItemStack> customDrops = new ArrayList<>();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            if (dropItems) {
                final var smeltContext = new SmeltAbilityContext(
                        petInstance,
                        SmeltAbility.DropType.BLOCK_DROPS,
                        block.getDrops(tool, player),
                        new ArrayList<>()
                );

                // check if was executed
                if (!PetSkinAbilities.SMELT.handle(smeltContext).isEmpty()) {
                    final var newDrops = smeltContext.getProcessedDrops();

                    System.out.println("SMELT EXECUTED: " + newDrops);
                    event.setDropItems(false);
                    customDrops.addAll(newDrops);
                    smelted = true;
                } else {
                    smelted = false;
                    System.out.println("SMELT NOT EXECUTED");
                }
            } else {
                smelted = false;
            }

            if (!block.hasMetadata("blockbreakevent-ignore")) {
                final var oreContext = new DoubleOreAbilityContext(petInstance, event);
                PetSkinAbilities.DOUBLE_ORE.handle(oreContext);

                final var context = new GridMineAbilityContext(petInstance, block, new HashSet<>());
                PetSkinAbilities.GRID_MINE.handle(context);
                context.getBlocksToBreak().forEach(b -> {
                    b.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(MLPSkyblock.INSTANCE, true));

                    final var newEvent = new BlockBreakEvent(b, player);
                    if (newEvent.callEvent())
                        this.destroyBlockUsingNMS(player, b, dropItems && !smelted);

                    b.removeMetadata("blockbreakevent-ignore", MLPSkyblock.INSTANCE);
                });
            }

            if (dropItems) {
                final var dropsToInvContext = new DropToInvAbilityContext(
                        petInstance,
                        DropToInvAbility.Type.BLOCK_DROPS,
                        block.getLocation(),
                        smelted
                                ? customDrops
                                : block.getDrops(tool, player)
                );
                // if not executed we need to drop the custom drops ourselves
                if (!PetSkinAbilities.DROP_TO_INV.handle(dropsToInvContext).isEmpty())
                    event.setDropItems(false);
                else
                    customDrops.forEach(drop -> block.getWorld().dropItemNaturally(block.getLocation(), drop));
            }
        }
    }

    protected void destroyBlockUsingNMS(@NotNull Player player, @NotNull Block block, boolean dropBlock) {
        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        level.destroyBlock(pos, dropBlock, ((CraftPlayer) player).getHandle());
    }
}
