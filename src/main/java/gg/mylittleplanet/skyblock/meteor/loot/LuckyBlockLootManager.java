package gg.mylittleplanet.skyblock.meteor.loot;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataManager;
import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class LuckyBlockLootManager extends SavingDataManager<LuckyBlockLoot> {

    private final RandomCollection<LuckyBlockLoot> randomMeteors = new RandomCollection<>();
    public LuckyBlockLootManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "meteors/lucky_blocks.json"),
                LuckyBlockLoot[].class
        );
    }

    public @NotNull LuckyBlockLoot getRandomLoot() {
        return this.randomMeteors.next();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final LuckyBlockLoot[] loots = (LuckyBlockLoot[]) object;
        Arrays.stream(loots).forEach(loot -> {
            this.add(loot);
            this.randomMeteors.add(loot.chance(), loot);
        });
    }
}
