package gg.mylittleplanet.skyblock.player.item.held;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbility;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilitiesHandler;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.toolkit.task.*;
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

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerHeldItemCheckTask extends AbstractTask {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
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
                final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);
                if (mlpPlayer == null) continue; // Player can be null because of Velocity event timing

                final var petInstance = mlpPlayer.getSpawnedPet();
                if (petInstance == null) continue;

                final var applied = ((PetAbilitiesHandler<HoldAbility, HoldAbilityExecutionContext>) PetAbilities.REGISTRY.HOLD)
                        .getAppliedAbilities(playerId)
                        .values()
                        .stream()
                        .flatMap(Collection::stream)
                        .toList();
                PetAbilities.REGISTRY.HOLD.unHandleAll(new PetAbilityExecution(new HoldAbilityExecutionContext(mlpPlayer, lastItem), petInstance), applied);
                PetAbilities.REGISTRY.HOLD.handle(new PetAbilityExecution(new HoldAbilityExecutionContext(mlpPlayer, currentItem), petInstance));
            }

            lastHeldItems.put(playerId, currentItem);
        }
    }
}
