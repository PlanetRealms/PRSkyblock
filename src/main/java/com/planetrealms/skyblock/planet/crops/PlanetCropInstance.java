package com.planetrealms.skyblock.planet.crops;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.crops.impl.AgeableCrop;
import com.planetrealms.skyblock.planet.crops.impl.BambooCrop;
import com.planetrealms.skyblock.planet.crops.impl.DirectionalCrop;
import com.planetrealms.skyblock.planet.crops.impl.VerticalCrop;
import com.planetrealms.toolkit.utils.LocationDataParser;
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
