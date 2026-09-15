package com.planetrealms.skyblock.player.fishing;

import com.planetrealms.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import com.planetrealms.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.multi_loot.MultiLootAbility;
import com.planetrealms.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.smelt.SmeltAbility;
import com.planetrealms.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.loot.event.FishingLootDropEvent;
import com.planetrealms.skyblock.loot.event.LootDropEvent;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import com.planetrealms.skyblock.player.fishing.nms.NMSFishing;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import lombok.experimental.UtilityClass;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.player.pet.ability.PetAbilities.REGISTRY;

@UtilityClass
public class FishCaughtHandler {

    public static void handleFishCaught(@NotNull PlayerFishingSuccessEvent event) {
        final var prPlayer = event.getPlayer();
        final var player = prPlayer.getOnlinePlayer();
        final var fishHookInstance = event.getFishHookInstance();
        final var fishHook = fishHookInstance.getFishHook();
        final var tool = fishHookInstance.getRodItem();
        final var originalDrop = event.getCaughtItem();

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
            final List<ItemStack> loopDrops = new ArrayList<>(NMSFishing.getDrops(player, tool, fishHook));
            final var dropCause = LootDropEvent.DropCause.FISHING;
            new FishingLootDropEvent(prPlayer, dropCause, loopDrops).callEvent();
            drops.addAll(loopDrops);
        }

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


            final var dropsToInvContext = new DropToInvAbilityExecutionContext(
                    prPlayer,
                    DropToInvAbility.Type.FISHING,
                    player.getLocation(),
                    smelted
                            ? customDrops
                            : drops
            );
            final var dropExecution = new PetAbilityExecution(dropsToInvContext, petInstance);

            // if not executed we need to drop the custom drops ourselves
            if (REGISTRY.DROP_TO_INV.handle(dropExecution).isEmpty()) {
                dropsToInvContext.getItemsToDrop().forEach(drop -> 
                        // FIXME how come we don't set the velocity here but we do below? Maybe it's valid, but if it is, explain in comment why
                        player.getWorld().dropItemNaturally(originalDrop.getLocation(), drop)
                );
            } else {
                dropsToInvContext.getDroppedItems().forEach(item ->
                        item.setVelocity(originalDrop.getVelocity())
                );
            }
            
            final var gridingContext = new GrindingActionAbilityExecutionContext(PlanetSkillType.FISHING, new PlayerActionContext(prPlayer));
            final var gridingExecution = new PetAbilityExecution(gridingContext, petInstance);
            REGISTRY.GRINDING_ACTION.handle(gridingExecution);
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
