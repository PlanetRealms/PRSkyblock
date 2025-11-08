package gg.mylittleplanet.skyblock.block;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.MultiMineAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.MultiMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.MultiMineAbilityTask;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot.MultiLootAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import gg.mylittleplanet.toolkit.utils.CropUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class BlockBreakHandler {
    private static final Map<Integer, List<Consumer<BlockBreakEvent>>> HANDLERS = new TreeMap<>();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    // FIXME hook into MULTI_BREAK ability!
    public static void handleBlockBreak(@NotNull BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlock();

        final MLPPlayer mlpPlayer = PLAYER_MANAGER.getFromCache(player.getUniqueId());
        final ItemStack tool = player.getInventory().getItemInMainHand();

        final boolean dropItems = event.isDropItems() && player.getGameMode() != GameMode.CREATIVE;
        boolean smelted;

        event.setDropItems(false);

        final List<ItemStack> customDrops = new ArrayList<>();

        final @Nullable var bonus = mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .runWithBonus(tool, Enchantment.FORTUNE);

        int lootLoops = 1;
        final List<ItemStack> drops = new ArrayList<>();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            if (dropItems) {
                final MultiLootAbility.LootType lootType = CropUtils.isCrop(block.getType())
                        ? MultiLootAbility.LootType.CROP
                        : MultiLootAbility.LootType.BLOCK;

                final var context = new MultiLootAbilityContext(
                        petInstance,
                        lootType,
                        lootLoops
                );
                PetSkinAbilities.MULTI_LOOT.handle(context);
                lootLoops += context.getNewLootLoops();

                for (int i = 0; i < lootLoops; i++)
                    drops.addAll(block.getDrops(tool, player));

                final var smeltContext = new SmeltAbilityContext(
                        petInstance,
                        SmeltAbility.DropType.BLOCK_DROPS,
                        drops,
                        new ArrayList<>()
                );

                // check if was executed
                if (!PetSkinAbilities.SMELT.handle(smeltContext).isEmpty()) {
                    final var newDrops = smeltContext.getProcessedDrops();

                    System.out.println("SMELT EXECUTED: " + newDrops);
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
                final var oreContext = new MultiMineAbilityContext(petInstance, event);
                final List<MultiMineAbility> abilities = PetSkinAbilities.DOUBLE_ORE.handle(oreContext);

                final var context = new GridMineAbilityContext(petInstance, block, new HashSet<>());
                PetSkinAbilities.GRID_MINE.handle(context);

                final int amountOfExtraBreaks = oreContext.getBlocksBroken();
                if (amountOfExtraBreaks > 0)
                    INSTANCE.getTaskScheduler().schedule(new MultiMineAbilityTask(
                            player,
                            context.getBlocksToBreak().stream()
                                    .filter(multiBlock -> abilities.stream()
                                            .anyMatch(ability -> ability.isViableBlock(block)))
                                    .collect(Collectors.toSet()),
                            amountOfExtraBreaks)
                    );

                context.getBlocksToBreak().forEach(b -> {
                    b.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(INSTANCE, true));

                    NMSBlock.destroyBlock(player, b, newEvent -> {
                        for (List<Consumer<BlockBreakEvent>> handlers : HANDLERS.values())
                            for (Consumer<BlockBreakEvent> handler : handlers)
                                handler.accept(newEvent);
                        handleBlockBreak(newEvent);
                    });

                    b.removeMetadata("blockbreakevent-ignore", INSTANCE);
                });
            }

            if (dropItems) {
                final var dropsToInvContext = new DropToInvAbilityContext(
                        petInstance,
                        DropToInvAbility.Type.BLOCK_DROPS,
                        block.getLocation(),
                        smelted
                                ? customDrops
                                : drops
                );
                // if not executed we need to drop the custom drops ourselves
                if (PetSkinAbilities.DROP_TO_INV.handle(dropsToInvContext).isEmpty())
                    customDrops.forEach(drop -> block.getWorld().dropItemNaturally(block.getLocation(), drop).isValid());
            }
        }

        if (bonus != null)
            bonus.remove();
    }

    public static void registerInternalHandler(@NotNull EventPriority priority, @NotNull Consumer<@NotNull BlockBreakEvent> handler) {
        HANDLERS.computeIfAbsent(priority.getSlot(), k -> new ArrayList<>()).add(handler);
    }
}
