package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class FishingFloatHookParticles {
    private @NotNull FishingLiquidType type;

    public void spawnSplashEffect(@NotNull Location location) {
        if (type == FishingLiquidType.LAVA) {
            final Location spawnBelow = location.clone().subtract(0.0, 0.04, 0.0);

            spawnBelow.getWorld().spawnParticle(
                    Particle.FLAME,
                    spawnBelow,
                    1,
                    0.15,
                    0.04,
                    0.15,
                    0.02
            );

            location.getWorld().spawnParticle(
                    Particle.SMOKE,
                    location.clone().add(0.0, 0.06, 0.0),
                    1,
                    0.15,
                    0.04,
                    0.15,
                    0.02
            );
        } else if (type == FishingLiquidType.WATER) {
            location.getWorld().spawnParticle(
                    Particle.SPLASH,
                    location,
                    3,
                    0.15,
                    0.05,
                    0.15,
                    0.1
            );
        }
    }
}
