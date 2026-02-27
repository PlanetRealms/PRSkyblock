package gg.mylittleplanet.skyblock.item.fake;

import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public interface FakeItemModificationConfig {

    /**
     * Standard filtering check. Whitelist takes priority if non-empty.
     */
    boolean isBlacklisted(@NotNull Material material, @Nullable ItemMeta meta);

    boolean hasRequiredNbt(@NotNull ItemMeta meta);

    boolean isEnabled();

    @SneakyThrows
    static <C extends FakeItemModificationConfig> C loadConfig(@NotNull Class<C> configClass, @NotNull String id) {
        final var file = INSTANCE.getFileLoader().loadSingleFile(
                new File(INSTANCE.getDataFolder(), "item/modifications/" + id + ".json")
        );
        try (Reader reader = new FileReader(file)) {
            return INSTANCE.getGson().fromJson(reader, configClass);
        }
    }
}