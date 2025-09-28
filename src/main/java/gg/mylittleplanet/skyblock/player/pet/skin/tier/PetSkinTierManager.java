package gg.mylittleplanet.skyblock.player.pet.skin.tier;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class PetSkinTierManager extends SavingDataMapManager<String, PetSkinTier> {

    public PetSkinTierManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/skin_tiers.json"),
                PetSkinTier[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(PetSkinTier[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final PetSkinTier[] tiers = (PetSkinTier[]) object;
        Arrays.stream(tiers).forEach(tier -> this.add(tier.id(), tier));
    }
}
