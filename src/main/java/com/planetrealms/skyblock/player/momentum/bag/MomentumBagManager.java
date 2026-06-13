package com.planetrealms.skyblock.player.momentum.bag;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Arrays;

public class MomentumBagManager extends SavingDataMapManager<String, MomentumBag> {

    public MomentumBagManager(@NotNull PRSkyblock plugin,
                              @NotNull DataSavingManager dataSavingManager,
                              @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "player/momentum_bags.json"),
                MomentumBag[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(MomentumBag[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final MomentumBag[] bags = (MomentumBag[]) object;
        Arrays.stream(bags).forEach(bag -> this.add(bag.id(), bag));
    }

    public @Nullable MomentumBag getBagFromStreak(@NotNull MomentumData momentumData) {
        MomentumBag highestBag = null;
        for (MomentumBag bag : this.getValues()) {
            if (momentumData.getCurrentStreak() >= bag.requiredStreak())
                highestBag = bag;
        }

        return highestBag;
    }
}
