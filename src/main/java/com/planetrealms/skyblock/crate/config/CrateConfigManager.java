package com.planetrealms.skyblock.crate.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.PRSkyblock;
import org.bukkit.inventory.ItemStack;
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
import java.util.function.Consumer;

@NotNullByDefault
public class CrateConfigManager extends SavingDataFilesMapManager<String, CrateConfig> {

    public CrateConfigManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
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

    public void saveLocations(CrateConfig crate, List<LocationData> locations) throws IOException {
        this.updateFile(crate, document -> document.add("locations", this.getGson().toJsonTree(locations)));
        crate.replaceLocations(locations);
    }

    public void setRewardItems(CrateConfig crate, CrateReward reward, ItemStack[] contents) throws IOException {
        final ItemStack[] previous = reward.getItems();
        reward.setItems(Arrays.stream(contents)
                .filter(item -> item != null && !item.isEmpty())
                .map(ItemStack::clone)
                .toArray(ItemStack[]::new));

        try {
            this.updateFile(crate, document -> {
                final JsonArray rewards = document.getAsJsonArray("rewards");
                for (final JsonElement element : rewards) {
                    final JsonObject entry = element.getAsJsonObject();
                    if (!entry.get("id").getAsString().equals(reward.getId()))
                        continue;

                    entry.add("items", this.getGson().toJsonTree(reward.getItems(), ItemStack[].class));
                    return;
                }

                throw new IllegalArgumentException("Reward not found in crate file: " + reward.getId());
            });
        } catch (IOException exception) {
            reward.setItems(previous);
            throw exception;
        } catch (RuntimeException exception) {
            reward.setItems(previous);
            throw new IOException("Could not serialize crate reward: " + reward.getId(), exception);
        }
    }

    private void updateFile(CrateConfig crate, Consumer<JsonObject> update) throws IOException {
        if (!crate.id().matches("[a-zA-Z0-9_-]+"))
            throw new IOException("Invalid crate ID: " + crate.id());

        final Path file = new File(this.getFile(), crate.id() + ".json").toPath();
        if (!Files.isRegularFile(file))
            throw new IOException("Crate config does not exist: " + file);

        final JsonObject document;
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            document = JsonParser.parseReader(reader).getAsJsonObject();
        }
        update.accept(document);

        Path temporaryFile = null;
        try {
            temporaryFile = Files.createTempFile(this.getFile().toPath(), crate.id() + "-", ".json.tmp");
            Files.writeString(temporaryFile, this.getGson().toJson(document), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            if (temporaryFile != null)
                Files.deleteIfExists(temporaryFile);
        }
    }
}
