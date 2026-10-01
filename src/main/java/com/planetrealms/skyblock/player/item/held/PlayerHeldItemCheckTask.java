package com.planetrealms.skyblock.player.item.held;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.skyblock.ability.impl.hold.HoldAbility;
import com.planetrealms.skyblock.ability.impl.hold.HoldAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilitiesHandler;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import com.planetrealms.toolkit.task.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHeldItemCheckTask extends AbstractTask {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final Cache<UUID, @Nullable ItemStack> lastHeldItems = CacheBuilder.newBuilder()
            .maximumSize(500)
            .expireAfterAccess(Duration.ofSeconds(10))
            .build();

    public PlayerHeldItemCheckTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(2L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            final UUID playerId = player.getUniqueId();
            final ItemStack currentItem = player.getInventory().getItemInMainHand();
            final ItemStack lastItem = lastHeldItems.getIfPresent(playerId);

            // Item has changed
            if (!Objects.equals(currentItem, lastItem)) {
                final PRPlayer prPlayer = playerManager.getFromCache(playerId);
                if (prPlayer == null) continue; // Player can be null because of Velocity event timing; retry next tick

                final var petInstance = prPlayer.getSpawnedPet();
                if (petInstance != null) {
                    final var applied = ((PetAbilitiesHandler<HoldAbility, HoldAbilityExecutionContext>) PetAbilities.REGISTRY.HOLD)
                            .getAppliedAbilities(playerId)
                            .values()
                            .stream()
                            .flatMap(Collection::stream)
                            .toList();
                    PetAbilities.REGISTRY.HOLD.unHandleAll(new PetAbilityExecution(new HoldAbilityExecutionContext(prPlayer, lastItem), petInstance), applied);
                    PetAbilities.REGISTRY.HOLD.handle(new PetAbilityExecution(new HoldAbilityExecutionContext(prPlayer, currentItem), petInstance));
                }

                // Performance optimization: Only write to cache when the held item actually changes.
                // Avoids redundant Guava cache write-lock and queue overhead on every 2-tick task iteration.
                lastHeldItems.put(playerId, currentItem);
            }
        }
    }
}
