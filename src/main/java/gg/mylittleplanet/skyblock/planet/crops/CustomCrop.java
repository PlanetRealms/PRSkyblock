package gg.mylittleplanet.skyblock.planet.crops;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public interface CustomCrop {

    /**
     * Get the maximum age of this custom crop.
     * @return Maximum age
     */
    int getMaximumAge();

    /**
     * Set the age of this crop.
     */
    void setAge(int age);

    /**
     * Get the current age of this custom crop.
     */
    int getAge();

    /**
     * Gets the material of this crop.
     */
    @NotNull Material getType();
}
