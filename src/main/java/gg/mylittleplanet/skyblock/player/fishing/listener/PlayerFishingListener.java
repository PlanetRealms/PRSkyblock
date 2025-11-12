package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.loot.event.FishingLootDropEvent;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.nms.NMSFishing;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities.REGISTRY;

@MLPListener
public class PlayerFishingListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onPlayerStartFishing(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.FISHING) return;

        final Player player = event.getPlayer();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (!new PlayerStartFishingEvent(mlpPlayer, event).callEvent())
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    private void onPlayerCaughtFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        final Player player = event.getPlayer();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (!(event.getCaught() instanceof Item item)) return;

        event.setExpToDrop(0); // we handle exp ourselves later
        if (!new PlayerFishingSuccessEvent(mlpPlayer, event, item).callEvent())
            event.setCancelled(true);
    }

    // FIXME move somewhere else
    // FIXME apply ench bonuses and make sure drops are correct??
    @EventHandler(ignoreCancelled = true)
    private void onPlayerFishingLoot(PlayerFishingSuccessEvent event) {
        final var mlpPlayer = event.getPlayer();
        final var player = mlpPlayer.getOnlinePlayer();
        final var tool = event.getFishingRod();
        final var originalDrop = event.getCaughtItem();
        System.out.println("ORIGINAL DROP = " + originalDrop);

        boolean smelted;

        final List<ItemStack> customDrops = new ArrayList<>();

        final @Nullable var bonus = mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .runWithBonus(tool, Enchantment.LUCK_OF_THE_SEA);

        int lootLoops = 1;
        final List<ItemStack> drops = new ArrayList<>();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final MultiLootAbility.LootType lootType = MultiLootAbility.LootType.FISH_CATCH;

            final var context = new MultiLootAbilityExecutionContext(
                    lootType,
                    lootLoops
            );
            REGISTRY.MULTI_LOOT.handle(new PetAbilityExecution(context, petInstance));
            lootLoops *= context.getNewLootLoops();

            for (int i = 0; i < lootLoops; i++) {
                final List<ItemStack> loopDrops = new ArrayList<>(NMSFishing.getDrops(player, tool, event.getHook()));
                final var dropCause = LootDropEvent.DropCause.FISHING;
                new FishingLootDropEvent(mlpPlayer, dropCause, loopDrops).callEvent();
                drops.addAll(loopDrops);
            }

            final var smeltContext = new SmeltAbilityExecutionContext(
                    SmeltAbility.DropType.FISHING,
                    drops,
                    new ArrayList<>()
            );
            final var smeltExecution = new PetAbilityExecution(smeltContext, petInstance);

            // check if was executed
            if (!REGISTRY.SMELT.handle(smeltExecution).isEmpty()) {
                final var newDrops = smeltContext.getProcessedDrops();

                customDrops.addAll(newDrops);
                smelted = true;
            } else {
                smelted = false;
            }

            final var dropsToInvContext = new DropToInvAbilityExecutionContext(
                    mlpPlayer,
                    DropToInvAbility.Type.FISHING,
                    player.getLocation(),
                    smelted
                            ? customDrops
                            : drops
            );
            final var dropExecution = new PetAbilityExecution(dropsToInvContext, petInstance);

            // if not executed we need to drop the custom drops ourselves
            if (REGISTRY.DROP_TO_INV.handle(dropExecution).isEmpty()) {
                dropsToInvContext.getItemsToDrop().forEach(drop -> {
                    player.getWorld().dropItemNaturally(originalDrop.getLocation(), drop);
                });
            } else {
                dropsToInvContext.getDroppedItems().forEach(item ->
                        item.setVelocity(originalDrop.getVelocity())
                );
            }
        }

        if (bonus != null)
            bonus.remove();

        // Automatically give EXP to player instead of dropping it on ground
        final var exp = event.getExpToDrop();
        event.setExpToDrop(0);
        player.giveExp(exp, true);

        originalDrop.remove();
    }
}
