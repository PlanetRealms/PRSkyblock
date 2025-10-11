package gg.mylittleplanet.skyblock.planet.spawners;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import lombok.Getter;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class PlanetSpawnerInstance {

    private static final BlockFace[] FACES = {
            BlockFace.NORTH,
            BlockFace.NORTH_EAST,
            BlockFace.EAST,
            BlockFace.SOUTH_EAST,
            BlockFace.SOUTH,
            BlockFace.SOUTH_WEST,
            BlockFace.WEST,
            BlockFace.NORTH_WEST,
            BlockFace.UP,
            BlockFace.DOWN
    };

    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull PlanetSpawner planetSpawner;
    private final @NotNull PlanetSpawnerType planetSpawnerType;
    private final @NotNull Location location;

    private int timeRemaining;

    private PlanetSpawnerInstance(@NotNull PlanetInstance planetInstance,
                                  @NotNull PlanetSpawner planetSpawner) {
        this.planetInstance = planetInstance;
        this.planetSpawner = planetSpawner;
        this.planetSpawnerType = INSTANCE.getPlanetSpawnerTypeManager().getOrThrow(planetSpawner.getEntityType().name());
        this.location = planetSpawner.getLocationData().toBukkitLocation();
        this.timeRemaining = planetSpawner.getTimeRemaining();
    }

    public static @NotNull PlanetSpawnerInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PlanetSpawner planetSpawner) {
        return new PlanetSpawnerInstance(planetInstance, planetSpawner);
    }

    public void tick() {
        this.timeRemaining--;
        if (this.timeRemaining == 0) {
            this.spawn();
            this.resetTime();
        }
    }

    public void resetTime() {
        this.timeRemaining = this.planetSpawnerType.getSpawnCooldown(this.planetInstance.getPlanetData());
    }

    public void spawn() {
        System.out.println("Nearby players check");
        if (this.location.getNearbyPlayers(this.planetSpawnerType.activationRadius()).isEmpty()) return;

        System.out.println("Nearby entities check");
        final EntityType entityType = this.planetSpawnerType.entityType();
        final Collection<LivingEntity> nearbyEntities = this.location.getNearbyLivingEntities(
                this.planetSpawnerType.spawnRadius(),
                entity -> entity.getType() == entityType
        );

        if (nearbyEntities.size() >= this.planetSpawnerType.maxNearbyMobs()) return;

        System.out.println("Location check");
        Location spawnLocation = this.getSpawnLocation();
        if (spawnLocation == null) return;

        spawnLocation = spawnLocation.add(0.5, 0, 0.5);

        final World world = spawnLocation.getWorld();

        System.out.println("Spawning");

        final int stack = this.planetSpawner.getStack();
        MobStackerManager.spawnStackedMob(entityType, nearbyEntities, spawnLocation, stack);

        world.spawnParticle(
                Particle.DUST,
                spawnLocation,
                5,
                0.35,
                0.35,
                0.35,
                3,
                new Particle.DustOptions(Color.WHITE, 4)
        );
    }

    private @Nullable Location getSpawnLocation() {
        final int radius = this.planetSpawnerType.spawnRadius();

        final double x = this.getRandomOffset(radius);
        final double z = this.getRandomOffset(radius);

        final Vector vector = new Vector(x, 0, z);
        final Location spawnLocation = this.location.clone().add(vector);

        final Block block = spawnLocation.getBlock();
        if (!block.getType().isAir()) {
            for (BlockFace face : FACES) {
                final Block alternative = block.getRelative(face);
                if (alternative.getType().isAir())
                    return alternative.getLocation();
            }

            return null;
        }

        return block.getLocation();
    }

    private double getRandomOffset(int radius) {
        return ThreadLocalRandom.current().nextDouble(-radius, radius);
    }

    public void save() {
        this.planetSpawner.setTimeRemaining(this.timeRemaining);
        this.planetInstance.getActiveSpawners().remove(this);
    }

    public void remove() {
        this.save();
        this.planetInstance.getPlanetData().getSpawners().remove(this.planetSpawner);
    }
}
