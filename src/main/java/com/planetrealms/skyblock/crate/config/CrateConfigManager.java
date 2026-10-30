package com.planetrealms.skyblock.crate.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.protocol.location.LocationData;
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

    public void saveLocations(CrateConfig crate, List<LocationData> locations) throws IOException {
        if (!crate.id().matches("[a-zA-Z0-9_-]+"))
            throw new IOException("Invalid crate ID: " + crate.id());

        final Path file = new File(this.getFile(), crate.id() + ".json").toPath();
        if (!Files.isRegularFile(file))
            throw new IOException("Crate config does not exist: " + file);

        final JsonObject document;
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            document = JsonParser.parseReader(reader).getAsJsonObject();
        }
        document.add("locations", this.getGson().toJsonTree(locations));

        Path temporaryFile = null;
        try {
            temporaryFile = Files.createTempFile(this.getFile().toPath(), crate.id() + "-", ".json.tmp");
            Files.writeString(temporaryFile, this.getGson().toJson(document), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
            crate.locations().clear();
            crate.locations().addAll(locations);
        } finally {
            if (temporaryFile != null)
                Files.deleteIfExists(temporaryFile);
        }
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
            // Update just the reward inventory NBT, preserving custom JSON fields,
            // GUI previews and future reward settings we do not yet interpret.
            final JsonObject document;
            try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                document = JsonParser.parseReader(reader).getAsJsonObject();
            }

            final JsonArray rewards = document.getAsJsonArray("rewards");
            boolean found = false;
            for (final JsonElement element : rewards) {
                final JsonObject entry = element.getAsJsonObject();
                if (!entry.get("id").getAsString().equals(reward.getId()))
                    continue;

                entry.add("items", this.getGson().toJsonTree(reward.getItems(), ItemStack[].class));
                found = true;
                break;
            }

            if (!found)
                throw new IOException("Reward not found in crate file: " + reward.getId());

            temporaryFile = Files.createTempFile(this.getFile().toPath(), crate.id() + "-", ".json.tmp");
            Files.writeString(temporaryFile, this.getGson().toJson(document), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            reward.setItems(previous);
            throw exception;
        } catch (RuntimeException exception) {
            reward.setItems(previous);
            throw new IOException("Could not serialize crate reward: " + reward.getId(), exception);
        } finally {
            if (temporaryFile != null)
                Files.deleteIfExists(temporaryFile);
        }
    }
}
