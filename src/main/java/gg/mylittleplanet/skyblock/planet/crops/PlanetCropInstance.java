package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import gg.mylittleplanet.skyblock.planet.crops.impl.AgeableCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.BambooCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.DirectionalCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.VerticalCrop;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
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
        this.baseBlock = LocationDataParser.toBukkitLocation(planetCrop.getLocationData()).getBlock();
    }

    public static @NotNull PlanetCropInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PlanetCrop planetCrop) {
        return switch (planetCrop.getCropType()) {
            case AGEABLE -> new AgeableCrop(planetInstance, planetCrop);
            case BAMBOO -> new BambooCrop(planetInstance, planetCrop);
            case VERTICAL -> new VerticalCrop(planetInstance, planetCrop);
            case DIRECTIONAL -> new DirectionalCrop(planetInstance, planetCrop);
        };
    }

    public abstract void initialize();
    public abstract @NotNull List<@NotNull Block> onBreak(@NotNull Block block);
    public abstract void grow();
    public abstract boolean canGrow();
    public abstract @NotNull CropData getCropData();
    public abstract boolean isValid();
    public abstract boolean isPartOf(@NotNull Block block);

    public void save() {
        this.planetInstance.removeActiveCrop(this);
    }

    public void remove() {
        this.save();
        this.planetInstance.getPlanetData().removeCrop(this.planetCrop);
    }

    public boolean isBaseBlock(@NotNull Block block) {
        return this.baseBlock.equals(block);
    }
}
