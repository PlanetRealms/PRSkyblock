package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@MLPListener
public class PlayerBlockBreakListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onBlockBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final Block block = event.getBlock();
        final ItemStack tool = player.getInventory().getItemInMainHand();

        final List<ItemStack> customDrops = new ArrayList<>();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            if (event.isDropItems() && player.getGameMode() != GameMode.CREATIVE) {
                final var smeltContext = new SmeltAbilityContext(petInstance, block.getDrops(tool, player), new ArrayList<>());

                // check if was executed
                if (!PetSkinAbilities.SMELT.handle(smeltContext).isEmpty()) {
                    final var newDrops = smeltContext.getProcessedDrops();

                    event.setDropItems(false);
                    customDrops.addAll(newDrops);
                }
            }

            if (!block.hasMetadata("blockbreakevent-ignore")) {
                final var context = new GridMineAbilityContext(petInstance, block, new HashSet<>());
                PetSkinAbilities.GRID_MINE.handle(context);
                context.getBlocksToBreak().forEach(b -> {
                    b.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(MLPSkyblock.INSTANCE, true));

                    final var newEvent = new BlockBreakEvent(b, player);
                    if (newEvent.callEvent()) {
                        final boolean dropItems = newEvent.isDropItems() && player.getGameMode() != GameMode.CREATIVE;
                        this.destroyBlockUsingNMS(player, b, dropItems);
                    }

                    b.removeMetadata("blockbreakevent-ignore", MLPSkyblock.INSTANCE);
                });
            }

            final var dropsToInvContext = new DropToInvAbilityContext(petInstance);
            // check if was executed
            if (!PetSkinAbilities.DROP_TO_INV.handle(dropsToInvContext).isEmpty()) {
                if (customDrops.isEmpty())
                    customDrops.addAll(block.getDrops(tool, player));

                event.setDropItems(false);
                customDrops.forEach(drop -> {
                    final Collection<ItemStack> unAdded = player.getInventory().addItem(drop).values();
                    if (!unAdded.isEmpty())
                        mlpPlayer.addLostItems(unAdded);
                });
            } else if (!customDrops.isEmpty()) {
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
