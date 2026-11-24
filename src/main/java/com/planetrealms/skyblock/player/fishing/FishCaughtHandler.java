package com.planetrealms.skyblock.player.fishing;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.ability.impl.multi_loot.MultiLootAbility;
import com.planetrealms.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.smelt.SmeltAbility;
import com.planetrealms.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import com.planetrealms.skyblock.loot.event.FishingLootDropEvent;
import com.planetrealms.skyblock.loot.event.LootDropEvent;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import com.planetrealms.skyblock.player.fishing.nms.NMSFishing;
import com.planetrealms.skyblock.planet.listener.PlayerPlanetActivityListener;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import lombok.experimental.UtilityClass;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.player.pet.ability.PetAbilities.REGISTRY;

@UtilityClass
public class FishCaughtHandler {

    public static void handleFishCaught(@NotNull PlayerFishingSuccessEvent event) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                "Handling fish caught event for player: " + event.getPlayer().getPlayerName()
        );
        final var prPlayer = event.getPlayer();
        final var player = prPlayer.getOnlinePlayer();
        if (player == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_FISHING,
                    "Player is not online, cannot handle fish caught event for player: " + prPlayer.getPlayerName()
            );
            return;
        }
        final var fishHookInstance = event.getFishHookInstance();
        final var fishHook = fishHookInstance.getFishHook();
        final var tool = fishHookInstance.getRodItem();

        boolean smelted = false;

        final List<ItemStack> customDrops = new ArrayList<>();

        final @Nullable var bonus = prPlayer.getAttributes().getEnchantmentBonus().getValue()
                .runWithBonus(tool, Enchantment.LUCK_OF_THE_SEA);

        int lootLoops = 1;
        final List<ItemStack> drops = new ArrayList<>();

        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();
        if (petInstance != null) {
            final MultiLootAbility.LootType lootType = MultiLootAbility.LootType.FISH_CATCH;

            final var context = new MultiLootAbilityExecutionContext(
                    lootType,
                    lootLoops
            );
            REGISTRY.MULTI_LOOT.handle(new PetAbilityExecution(context, petInstance));
            lootLoops *= context.getNewLootLoops();
        }

        for (int i = 0; i < lootLoops; i++) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_FISHING,
                    "Processing fish catch loop: " + i
            );
            final List<ItemStack> loopDrops = new ArrayList<>(NMSFishing.getDrops(player, tool, fishHook));
            final var dropCause = LootDropEvent.DropCause.FISHING;
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_FISHING,
                    "Calling FishingLootDropEvent for player: " + prPlayer.getPlayerName() + " with drops: " + loopDrops
            );
            new FishingLootDropEvent(prPlayer, dropCause, loopDrops).callEvent();
            drops.addAll(loopDrops);
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                "Total drops after fishing loops: " + drops
        );

        if (petInstance != null) {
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
            }

            final List<ItemStack> finalDrops = smelted
                    ? customDrops
                    : drops;

            final Collection<ItemStack> leftoverDrops = player.getInventory().addItem(finalDrops.toArray(ItemStack[]::new)).values();

            FishLootFullInvHandler.handleFullInventory(player, leftoverDrops);
        }

        if (bonus != null)
            bonus.remove();

        // Automatically give EXP to player instead of dropping it on ground
        final var exp = 0; // FIXME figure out exp to drop
        player.giveExp(exp, true);
        PlayerPlanetActivityListener.recordExp(player, exp);
    }
}
