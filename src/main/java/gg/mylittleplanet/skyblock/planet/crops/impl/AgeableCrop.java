package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCrop;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.jetbrains.annotations.NotNull;

public class AgeableCrop extends PlanetCropInstance {
    private final @NotNull Block block;
    private final @NotNull Ageable ageable;
    private boolean broken;

    public AgeableCrop(@NotNull PlanetInstance planetInstance,
                       @NotNull PlanetCrop planetCrop) {
        super(planetInstance, planetCrop);
        this.block = planetCrop.getLocationData().toBukkitLocation().getBlock();

        if (!(this.block.getBlockData() instanceof Ageable ageableCrop))
            throw new IllegalArgumentException("Invalid block data for an ageable crop!");

        this.ageable = ageableCrop;
    }

    @Override
    public void initialize() {
        // Nothing to do here - since it's a single block.
    }

    @Override
    public void onBreak(@NotNull Block block) {
        this.broken = true;
    }

    @Override
    public void grow() {
        this.ageable.setAge(this.ageable.getAge() + 1);
        this.block.setBlockData(this.ageable);
    }

    @Override
    public boolean canGrow() {
        return this.ageable.getAge() < this.ageable.getMaximumAge();
    }

    @Override
    public @NotNull CropData getCropData() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(this.block.getType());
    }

    @Override
    public boolean isValid() {
        return !this.broken && this.block.getBlockData() instanceof Ageable;
    }

    @Override
    public boolean isPartOf(@NotNull Block block) {
        return this.block.equals(block);
    }
}
