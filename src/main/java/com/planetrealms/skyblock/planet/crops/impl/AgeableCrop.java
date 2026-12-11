package com.planetrealms.skyblock.planet.crops.impl;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.CropType;
import com.planetrealms.skyblock.planet.crops.PlanetCrop;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AgeableCrop extends PlanetCropInstance {
    private final @NotNull Ageable ageable;
    private boolean broken;

    public AgeableCrop(@NotNull PlanetInstance planetInstance,
                       @NotNull PlanetCrop planetCrop) {
        super(planetInstance, planetCrop);

        if (!(this.baseBlock.getBlockData() instanceof Ageable ageableCrop))
            throw new IllegalArgumentException("Invalid block data for an ageable crop!");

        this.ageable = ageableCrop;
    }

    @Override
    public void initialize() {
        // Nothing to do here - since it's a single block.
    }

    @Override
    public @NotNull List<@NotNull Block> onBreak(@NotNull Block block) {
        this.broken = true;
        return List.of(this.baseBlock);
    }

    @Override
    public void grow() {
        this.ageable.setAge(this.ageable.getAge() + 1);
        this.baseBlock.setBlockData(this.ageable);
    }

    @Override
    public boolean canGrow() {
        return this.ageable.getAge() < this.ageable.getMaximumAge();
    }

    @Override
    public @NotNull CropData getCropData() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(this.baseBlock.getType());
    }

    @Override
    public boolean isValid() {
        return !this.broken && CropType.AGEABLE.matches(this.baseBlock);
    }

    @Override
    public boolean isPartOf(@NotNull Block block) {
        return this.baseBlock.equals(block);
    }
}
