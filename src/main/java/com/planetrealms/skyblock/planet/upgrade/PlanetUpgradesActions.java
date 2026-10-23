package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgrade;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesActions {

    public static CompletableFuture<Boolean> runInitiatorActionsAfterUpgrade(@NotNull PRPlayer player,
                                                                             @NotNull RemotePlanetData planetData,
                                                                             @NotNull PlanetUpgrade planetUpgrade) {
        final Object upgradeInstance = planetData.getCurrentUpgradeInstance(planetUpgrade);

        final List<@NotNull String> actionsForInitiator = switch (planetUpgrade) {
            case MEMBER_LIMIT -> ((PlanetMemberLimitUpgrade) upgradeInstance).actionsForInitiator();
            case BANK_LIMIT -> ((PlanetBankLimitUpgrade) upgradeInstance).actionsForInitiator();
            case CROPS_GROWTH_SPEED -> ((PlanetCropsGrowthUpgrade) upgradeInstance).actionsForInitiator();
            case GENERATOR_COOLDOWN -> ((PlanetGeneratorCooldownUpgrade) upgradeInstance).actionsForInitiator();
            case SPAWNER_TIME -> ((PlanetSpawnerTimeUpgrade) upgradeInstance).actionsForInitiator();
            case FISHING_TIME -> ((PlanetFishingTimeUpgrade) upgradeInstance).actionsForInitiator();
            case SPAWNER_AMOUNT -> ((PlanetSpawnerAmountUpgrade) upgradeInstance).actionsForInitiator();
        };

        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        return actionManager.runActionAsync(
                new RemotePlanetActionContext(player, planetData),
                actionsForInitiator,
                new HashMap<>(),
                false
        );
    }

    public static CompletableFuture<Void> runMemberActionsAfterUpgrade(@NotNull UUID playerId,
                                                                       @NotNull RemotePlanetData planetData,
                                                                       @NotNull PlanetUpgrade planetUpgrade) {
        final Object upgradeInstance = planetData.getCurrentUpgradeInstance(planetUpgrade);

        final List<@NotNull String> actionsForMember = switch (planetUpgrade) {
            case MEMBER_LIMIT -> ((PlanetMemberLimitUpgrade) upgradeInstance).actionsForMembers();
            case BANK_LIMIT -> ((PlanetBankLimitUpgrade) upgradeInstance).actionsForMembers();
            case CROPS_GROWTH_SPEED -> ((PlanetCropsGrowthUpgrade) upgradeInstance).actionsForMembers();
            case GENERATOR_COOLDOWN -> ((PlanetGeneratorCooldownUpgrade) upgradeInstance).actionsForMembers();
            case SPAWNER_TIME -> ((PlanetSpawnerTimeUpgrade) upgradeInstance).actionsForMembers();
            case FISHING_TIME -> ((PlanetFishingTimeUpgrade) upgradeInstance).actionsForMembers();
            case SPAWNER_AMOUNT -> ((PlanetSpawnerAmountUpgrade) upgradeInstance).actionsForMembers();
        };

        return runMemberActions(
                playerId,
                actionsForMember,
                planetData
        );
    }

    private static CompletableFuture<Void> runMemberActions(@NotNull UUID playerId,
                                                            @NotNull List<@NotNull String> actionsForMembers,
                                                            @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

        final List<CompletableFuture<Boolean>> results = new ArrayList<>();

        // the actions for the initiator will be run separately
        planetData.getMembersUUIDs(true).stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .filter(member -> !member.getUniqueId().equals(playerId)) // don't run actions for the initiator
                .forEach(member -> {
                    final PRPlayer PRMember = INSTANCE.getPlayerManager().getFromCache(member.getUniqueId());
                    results.add(
                            actionManager.runActionAsync(
                                    new RemotePlanetActionContext(PRMember, planetData),
                                    actionsForMembers,
                                    new HashMap<>(Map.of(
                                            "<initiator_name>", playerManager.getPlayerNameByIdSafe(playerId)
                                    )),
                                    false
                            )
                    );
                });

        return CompletableFuture.allOf(results.toArray(CompletableFuture[]::new));
    }

    /**
     * Apply restored per-region reward actions after a successful local unlock.
     */
    // FIXME this is a little out of place but also fits here due to the member actions?? idk
    public static CompletableFuture<Void> runRegionUnlockActions(@NotNull PRPlayer player,
                                                                 @NotNull RemotePlanetData planetData,
                                                                 @NotNull PlanetRegionConfig planetRegionConfig) {
        return INSTANCE.getCustomActionManager()
                .runActionAsync(
                        new RemotePlanetActionContext(player, planetData),
                        planetRegionConfig.actionsForInitiator(),
                        new HashMap<>(),
                        false
                )
                .thenCompose(_ ->
                        runMemberActions(
                                player.getPlayerId(),
                                planetRegionConfig.actionsForMembers(),
                                planetData
                        )
                );
    }

}
