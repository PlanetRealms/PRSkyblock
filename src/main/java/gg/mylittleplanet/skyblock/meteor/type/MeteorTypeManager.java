package gg.mylittleplanet.skyblock.meteor.type;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class MeteorTypeManager extends SavingDataMapManager<String, MeteorType> {

    private final RandomCollection<MeteorType> randomMeteors = new RandomCollection<>();
    public MeteorTypeManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
            this.randomMeteors.add(meteorType.chance(), meteorType);
        });
    }
}
