package com.planetrealms.skyblock.meteor.type;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.commons.random.RandomCollection;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class MeteorTypeManager extends SavingDataMapManager<String, MeteorType> {

    private final RandomCollection<MeteorType> randomMeteors = new RandomCollection<>();
    public MeteorTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "meteors/types.json"),
                MeteorType[].class,
                false
        );
    }

    public @NotNull MeteorType getRandomMeteor() {
        return this.randomMeteors.next();
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(MeteorType[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final MeteorType[] meteorTypes = (MeteorType[]) object;
        Arrays.stream(meteorTypes).forEach(meteorType -> {
            this.add(meteorType.type(), meteorType);
            this.randomMeteors.add(meteorType.weight(), meteorType);
        });
    }
}
