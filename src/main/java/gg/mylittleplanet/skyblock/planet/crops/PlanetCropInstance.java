package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import gg.mylittleplanet.skyblock.planet.crops.impl.AgeableCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.BambooCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.DirectionalCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.VerticalCrop;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
@Setter
public abstract class PlanetCropInstance {
    protected final @NotNull PlanetInstance planetInstance;
    protected final @NotNull PlanetCrop planetCrop;
    protected final @NotNull Block baseBlock;
    private double growthMultiplier;

    public PlanetCropInstance(@NotNull PlanetInstance planetInstance,
                              @NotNull PlanetCrop planetCrop) {
        this.planetInstance = planetInstance;
        this.planetCrop = planetCrop;
        this.baseBlock = planetCrop.getLocationData().toBukkitLocation().getBlock();
    }

    public static @NotNull PlanetCropInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PlanetCrop planetCrop) {
        return switch (planetCrop.getCropType()) {
            case AGEABLE -> new AgeableCrop(planetInstance, planetCrop);
            case BAMBOO -> new BambooCrop(planetInstance, planetCrop);
            case VERTICAL -> new VerticalCrop(planetInstance, planetCrop);
            case DIRECTIONAL -> new DirectionalCrop(planetInstance, planetCrop);
        };
    }

    /**
     * Initialize this crop instance.
     * This is called before the instance is actually added to the planet crop map.
     */
    public abstract void initialize();

    /**
     * Handles the breaking of a block that is part of this crop.
     *
     * @param block The block that was broken.
     * @return A list of blocks that were affected by the break action.
     */
    public abstract @NotNull List<@NotNull Block> onBreak(@NotNull Block block);

    /**
     * Attempts to grow this crop instance.
     */
    public abstract void grow();

    /**
     * Checks whether this crop can grow.
     * @return True if it can grow, false otherwise
     */
    public abstract boolean canGrow();

    /**
     * Gets the crop data from config.
     * @return Crop data
     */
    public abstract @NotNull CropData getCropData();

    /**
     * Checks whether this crop is still valid, eg, not destroyed.
     * @return True if the crop is valid, false otherwise
     */
    public abstract boolean isValid();

    /**
     * Checks if the block is part of this crop.
     * @param block Block to check
     * @return True if it's part of the crop, false otherwise.
     */
    public abstract boolean isPartOf(@NotNull Block block);

    /**
     * Save and remove this crop instance from the planet instance.
     * Please note that this does not remove it from the planet data, use #remove for that.
     */
    public void save() {
        this.planetInstance.getActiveCrops().remove(this);
    }

    /**
     * Remove this crop from the planet data.
     */
    public void remove() {
        this.save();
        this.planetInstance.getPlanetData().getCrops().remove(this.planetCrop);
    }

    /**
     * Checks if this block is the base block for this crop.
     * @param block Block to check
     * @return True if it's the base block, false otherwise.
     */
    public boolean isBaseBlock(@NotNull Block block) {
        return this.baseBlock.equals(block);
    }
}
