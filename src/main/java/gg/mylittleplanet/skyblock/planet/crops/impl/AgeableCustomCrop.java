package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.crops.CustomCrop;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.jetbrains.annotations.NotNull;

public class AgeableCustomCrop implements CustomCrop {

    private final @NotNull Block block;
    private final @NotNull Ageable ageable;
    public AgeableCustomCrop(@NotNull Block block, @NotNull Ageable ageable) {
        this.block = block;
        this.ageable = ageable;
    }

    @Override
    public int getMaximumAge() {
        return this.ageable.getMaximumAge();
    }

    @Override
    public void setAge(int age) {
        this.ageable.setAge(age);
        this.block.setBlockData(this.ageable);
    }

    @Override
    public int getAge() {
        return this.ageable.getAge();
    }

    @Override
    public @NotNull Material getType() {
        return this.block.getType();
    }
}
