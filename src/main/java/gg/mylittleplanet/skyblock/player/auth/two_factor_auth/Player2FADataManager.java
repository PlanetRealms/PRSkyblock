package gg.mylittleplanet.skyblock.player.auth.two_factor_auth;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapManager;
import gg.mylittleplanet.skyblock.player.auth.two_factor_auth.event.Player2FAVerifyTimeoutEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.UUID;

public class Player2FADataManager extends MongoDataMapManager<UUID, Player2FAData> {
    private final Cache<UUID, TwoFactorSetupResult> setupCache = CacheBuilder.newBuilder()
            .build();
    private final Cache<UUID, Player2FAData> waitingForVerificationCache = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(5))
            .removalListener(notification -> {
                if (notification.wasEvicted() && notification.getValue() instanceof Player2FAData data) {
                    new Player2FAVerifyTimeoutEvent(data.getPlayerId());
                }
            })
            .build();

    public Player2FADataManager(@NotNull MLPSkyblock plugin,
                                @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(Duration.ofMinutes(5))
                        .removalListener(listener -> {
                            // When a player is removed from the cache, save it to the database
                            if (listener.wasEvicted() && listener.getValue() instanceof Player2FAData data) {
                                plugin.getTaskScheduler().schedule(Tasks.async(plugin, ctx -> {
                                    final Player2FADataManager manager = plugin.getPlayer2FADataManager();
                                    manager.saveValue(data);
                                }));
                            }
                        })
                        .build(),
                plugin,
                datastore,
                Player2FAData.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    public void addSetupRequest(@NotNull UUID playerId, @NotNull TwoFactorSetupResult setupResult) {
        setupCache.put(playerId, setupResult);
    }

    public @Nullable TwoFactorSetupResult getSetupRequest(@NotNull UUID playerId) {
        return setupCache.getIfPresent(playerId);
    }

    public void removeSetupRequest(@NotNull UUID playerId) {
        setupCache.invalidate(playerId);
    }

    public void addVerificationRequest(@NotNull UUID playerId, @NotNull Player2FAData data) {
        waitingForVerificationCache.put(playerId, data);
    }

    public @Nullable Player2FAData getVerificationRequest(@NotNull UUID playerId) {
        return waitingForVerificationCache.getIfPresent(playerId);
    }

    public boolean isWaitingForVerificationOrSetup(@NotNull UUID playerId) {
        return waitingForVerificationCache.getIfPresent(playerId) != null
                || setupCache.getIfPresent(playerId) != null;
    }

    public boolean isWaitingForSetup(@NotNull UUID playerId) {
        return setupCache.getIfPresent(playerId) != null;
    }

    public void removeWaitingForVerification(@NotNull UUID playerId) {
        waitingForVerificationCache.invalidate(playerId);
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        // FIXME are you sure?
        // no scheduling needed, we save immediately on every new value
    }

    @Override
    protected UUID extractKeyFromValue(Player2FAData value) {
        return value.getPlayerId();
    }
}
