package gg.mylittleplanet.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataMapManager;
import gg.mylittleplanet.toolkit.file.FileLoader;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {

    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = MLPSkyblock.INSTANCE.getHoloEasy().startPool(128, false);

    public LeaderboardHologramManager(@NotNull JavaPlugin plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "leaderboards/hologram_locations.json"),
                new TypeToken<List<LeaderboardHologramData>>() {}.getType()
        );
    }

    public void updateHolograms() {
        this.linesManager.refresh();
        this.pool.getHolograms().forEach(LeaderboardHologram::update);
    }

    @Override
    public boolean add(@NotNull LeaderboardHologramData key, @NotNull LeaderboardHologram value) {
        value.show(this.pool);
        return super.add(key, value);
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        this.linesManager.refresh();

        final File file = this.getFile();
        final JavaPlugin plugin = this.getPlugin();

        if (!file.exists()) {
            if (!createDefault) return true;

            FileLoader.loadSingleFile(plugin, file);
        }

        try (FileReader reader = new FileReader(file)) {
            List<LeaderboardHologramData> locations = this.getGson().fromJson(reader, this.getMapType());
            if (locations != null)
                locations.stream().map(LeaderboardHologram::new)
                        .forEach(hologram -> this.add(hologram.getHologramData(), hologram));

            return true;
        } catch (IOException err) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load " + file.getPath(), err);
            return false;
        }
    }

    @Override
    public boolean saveAction() {
        final File file = this.getFile();
        if (!file.exists())
            file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            this.getGson().toJson(this.getSaveObject(), this.getMapType(), writer);
            return true;
        } catch (IOException err) {
            this.getPlugin().getLogger().log(Level.SEVERE, "Failed to save " + file.getPath(), err);
            return false;
        }
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getKeys();
    }
}
