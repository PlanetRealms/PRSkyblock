package gg.mylittleplanet.skyblock.block;

import gg.mylittleplanet.skyblock.ability.impl.block_convert.BlockConvertAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.place.ReplantAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import gg.mylittleplanet.skyblock.loot.event.BlockLootDropEvent;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.crops.CropType;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.toolkit.utils.CropUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities.REGISTRY;

@UtilityClass
public class BlockBreakHandler {
    private static final Map<Integer, List<Consumer<BlockBreakEvent>>> HANDLERS = new TreeMap<>();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_WORLD_MANAGER = INSTANCE.getPlanetManager();

    public static void handleBlockBreak(@NotNull BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlock();

        final MLPPlayer mlpPlayer = PLAYER_MANAGER.getFromCache(player.getUniqueId());
        final ItemStack tool = player.getInventory().getItemInMainHand();

        final boolean playerPlaced = !isValidForBonus(block);
        final boolean isCrop = CropUtils.isCrop(block.getType());

        final boolean dropItems = event.isDropItems() && player.getGameMode() != GameMode.CREATIVE;

        boolean modifiedDrops;

        final List<ItemStack> customDrops = new ArrayList<>();

        final @Nullable var bonus = mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .runWithBonus(tool, Enchantment.FORTUNE);

        AtomicInteger lootLoops = new AtomicInteger(1);
        final List<ItemStack> drops = new ArrayList<>();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            event.setDropItems(false);

            if (dropItems) {
                System.out.println("PLAYER PLACED: " + playerPlaced);
                if (!playerPlaced && (!isCrop || tool.getType().name().endsWith("_HOE"))) {
                    final MultiLootAbility.LootType lootType = isCrop
                            ? MultiLootAbility.LootType.CROP_BREAK
                            : MultiLootAbility.LootType.BLOCK_BREAK;

                    final var context = new MultiLootAbilityExecutionContext(
                            lootType,
                            lootLoops.get()
                    );
                    REGISTRY.MULTI_LOOT.handle(new PetAbilityExecution(context, petInstance));
                    lootLoops.updateAndGet(v -> v * context.getNewLootLoops());
                }

                if (isCrop) {
                    final var cropType = CropType.fromBlock(block);
                    // if it's a vertical crop we need to get all blocks of the same type above the broken block
                    if (cropType == CropType.VERTICAL || cropType == CropType.BAMBOO) {
                        final @Nullable PlanetInstance planetInstance = PLANET_WORLD_MANAGER.getInstanceFromWorld(block.getWorld().getName());
                        if (planetInstance != null) {
                            final @Nullable PlanetCropInstance cropInstance = planetInstance.getActiveCrops().stream()
                                    .filter(crop -> crop.isPartOf(block))
                                    .findFirst()
                                    .orElse(null);
                            if (cropInstance != null) {
                                cropInstance.onBreak(block).stream()
                                        .filter(b -> !b.equals(block))
                                        .forEach(b -> {
                                            lootLoops.getAndIncrement();
                                            b.setType(Material.AIR);
                                        });
                            }
                        }
                    }
                }

                for (int i = 0; i < lootLoops.get(); i++) {
                    final var dropCause = isCrop
                            ? BlockLootDropEvent.DropCause.FARMING
                            : BlockLootDropEvent.DropCause.MINING;
                    ItemStack finalTool = tool;
                    if (dropCause == LootDropEvent.DropCause.FARMING) {
                        // We don't want fortune on crops to work on anything other than hoes,
                        if (!tool.getType().name().endsWith("_HOE")) {
                            finalTool = tool.clone();
                            finalTool.removeEnchantment(Enchantment.FORTUNE);
                        }
                    }
                    final List<ItemStack> loopDrops = new ArrayList<>(block.getDrops(finalTool, player));
                    new BlockLootDropEvent(mlpPlayer, dropCause, loopDrops, block).callEvent();
                    drops.addAll(loopDrops);
                }

                final var convertContext = new BlockConvertAbilityExecutionContext(
                        drops,
                        new ArrayList<>()
                );
                final var convertExecution = new PetAbilityExecution(convertContext, petInstance);

                // check if it was executed
                if (!REGISTRY.BLOCK_CONVERT.handle(convertExecution).isEmpty()) {
                    final var newDrops = convertContext.getProcessedDrops();

                    customDrops.addAll(newDrops);
                    modifiedDrops = true;
                } else {
                    final var smeltContext = new SmeltAbilityExecutionContext(
                            SmeltAbility.DropType.BLOCK,
                            drops,
                            new ArrayList<>()
                    );
                    final var smeltExecution = new PetAbilityExecution(smeltContext, petInstance);

                    // check if was executed
                    if (!REGISTRY.SMELT.handle(smeltExecution).isEmpty()) {
                        final var newDrops = smeltContext.getProcessedDrops();

                        customDrops.addAll(newDrops);
                        modifiedDrops = true;
                    } else {
                        modifiedDrops = false;
                    }
                }
            } else {
                modifiedDrops = false;
            }

            if (!block.hasMetadata("blockbreakevent-ignore")) {
                final var multiMineContext = new MultiMineAbilityExecutionContext(event);
                final List<MultiMineAbility> abilities = REGISTRY.MULTI_MINE.handle(
                        new PetAbilityExecution(multiMineContext, petInstance)
                );

                final var mode = isCrop
                        ? GridMineAbility.Mode.FARMING
                        : GridMineAbility.Mode.MINING;
                final var context = new GridMineAbilityExecutionContext(mlpPlayer, mode, block, new HashSet<>());
                REGISTRY.GRID_MINE.handle(
                        new PetAbilityExecution(context, petInstance)
                );

                final int additionalBreaks = multiMineContext.getTimesBroken();
                Map<Block, BlockData> multiMineBlocks = null;
                if (additionalBreaks > 0) {
                    final List<Block> blocksToBreak = new ArrayList<>(context.getBlocksToBreak());
                    // make sure the original block is included
                    blocksToBreak.add(block);

                    multiMineBlocks = blocksToBreak.stream()
                            .filter(multiBlock -> abilities.stream()
                                    /*
                                     only allow to break the block multiple times if we track is it is player placed or not
                                     otherwise players could just keep placing and breaking the same block to exploit
                                     multi-mine or multi loot abilities. Or if the crops are fully grown they are fine to break.
                                    */
                                    .filter(ability -> isValidForBonus(multiBlock))
                                    .anyMatch(ability -> ability.isViableBlock(block))
                            )
                            .collect(Collectors.toMap(
                                    b -> b,
                                    b -> b.getBlockData().clone()
                            ));
                }

                context.getBlocksToBreak().forEach(b -> destroyBlock(player, b));

                if (multiMineBlocks != null && !multiMineBlocks.isEmpty()) {
                    if (multiMineBlocks.containsKey(block)) {
                        // need to do the durability adjustment ourselves as we already broke the original block
                        // so the durability reduction won't happen automatically for the first (original) block
                        if (tool.getType().getMaxDurability() > 0) {
                            tool.editMeta(meta -> {
                                if (meta instanceof Damageable damageable)
                                    damageable.setDamage(damageable.getDamage() + 1);
                            });
                        }
                    }

                    for (int i = 0; i < additionalBreaks; i++) {
                        multiMineBlocks.forEach((multiBlock, originalState) -> {
                            NMSBlock.setBlockInstantly(multiBlock, originalState);

                            destroyBlock(player, multiBlock);
                        });
                    }
                }
            }

            if (dropItems) {
                final var dropsToInvContext = new DropToInvAbilityExecutionContext(
                        mlpPlayer,
                        DropToInvAbility.Type.BLOCK,
                        block.getLocation(),
                        modifiedDrops
                                ? customDrops
                                : drops
                );
                final var dropExecution = new PetAbilityExecution(dropsToInvContext, petInstance);

                // if not executed we need to drop the custom drops ourselves
                if (REGISTRY.DROP_TO_INV.handle(dropExecution).isEmpty()) {
                    dropsToInvContext.getItemsToDrop().forEach(drop ->
                            block.getWorld().dropItemNaturally(block.getLocation(), drop)
                    );
                }
            }

            if (isCrop) {

                final var placeContext = new ReplantAbilityExecutionContext(mlpPlayer, block);
                final var placeRan = !REGISTRY.REPLANT.handle(new PetAbilityExecution(placeContext, petInstance)).isEmpty();
                System.out.println("PLACE RAN = " + placeRan);
            }
        }

        if (bonus != null)
            bonus.remove();

        // Automatically give EXP to player instead of dropping it on ground
        final var exp = event.getExpToDrop();
        event.setExpToDrop(0);
        player.giveExp(exp, true);
    }

    private static void destroyBlock(@NotNull Player player, @NotNull Block block) {
        block.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(INSTANCE, true));
        NMSBlock.destroyBlock(player, block, newEvent -> {
            for (List<Consumer<BlockBreakEvent>> handlers : HANDLERS.values())
                for (Consumer<BlockBreakEvent> handler : handlers)
                    handler.accept(newEvent);
        });
        block.removeMetadata("blockbreakevent-ignore", INSTANCE);
    }

    private static boolean isValidForBonus(@NotNull Block block) {
        final PlanetInstance planetInstance = PLANET_WORLD_MANAGER.getInstanceFromWorld(block.getWorld().getName());
        if (planetInstance != null)
            return !planetInstance.getPlayerOwnedBlocks().contains(block)
                    || (block.getBlockData() instanceof Ageable ageable && ageable.getAge() >= ageable.getMaximumAge());
        return false;
    }

    public static void registerInternalHandler(@NotNull EventPriority priority, @NotNull Consumer<@NotNull BlockBreakEvent> handler) {
        HANDLERS.computeIfAbsent(priority.getSlot(), k -> new ArrayList<>()).add(handler);
    }
}
