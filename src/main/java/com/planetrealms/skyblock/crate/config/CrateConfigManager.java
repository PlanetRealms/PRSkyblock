package com.planetrealms.skyblock.crate.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

@NotNullByDefault
public class CrateConfigManager extends SavingDataFilesMapManager<String, CrateConfig> {

    public CrateConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder()
                        .setPrettyPrinting()
                        .disableHtmlEscaping()
                        .create(),
                new File(plugin.getDataFolder(), "crates"),
                List.of("pet.json", "armor.json"),
                false
        );
    }

    @Override
    public Type getTypeFromFileName(String key) {
        return CrateConfig.class;
    }

    public void setRewardItems(CrateConfig crate, CrateReward reward, ItemStack[] contents) throws IOException {
        // IDs originate in filenames; never allow a crate ID to escape crates/.
        if (!crate.id().matches("[a-zA-Z0-9_-]+"))
            throw new IOException("Invalid crate ID: " + crate.id());

        final Path file = new File(this.getFile(), crate.id() + ".json").toPath();
        if (!Files.isRegularFile(file))
            throw new IOException("Crate config does not exist: " + file);

        final ItemStack[] previous = reward.getItems();
        reward.setItems(Arrays.stream(contents)
                .filter(item -> item != null && !item.isEmpty())
                .map(ItemStack::clone)
                .toArray(ItemStack[]::new));

        Path temporaryFile = null;
        try {
            temporaryFile = Files.createTempFile(this.getFile().toPath(), crate.id() + "-", ".json.tmp");
            Files.writeString(temporaryFile, this.getGson().toJson(crate), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            reward.setItems(previous);
            throw exception;
        } finally {
            if (temporaryFile != null)
                Files.deleteIfExists(temporaryFile);
        }
    }
}
