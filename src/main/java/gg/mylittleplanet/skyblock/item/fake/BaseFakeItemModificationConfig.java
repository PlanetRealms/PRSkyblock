package gg.mylittleplanet.skyblock.item.fake;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashSet;

@Getter
@RequiredArgsConstructor
public class BaseFakeItemModificationConfig implements FakeItemModificationConfig {
    private final boolean enabled;
    private final @NotNull EnumSet<@NotNull Material> blacklistedMaterials;
    private final @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt;
    private final @NotNull EnumSet<@NotNull Material> whitelistedMaterials;

    /**
     * Standard filtering check. Whitelist takes priority if non-empty.
     */
    public boolean isBlacklisted(@NotNull Material material, @Nullable ItemMeta meta) {
        if (!whitelistedMaterials.isEmpty() && !whitelistedMaterials.contains(material))
            return true;

        if (blacklistedMaterials.contains(material)) return true;

        if (meta == null) return false;
        final var pdc = meta.getPersistentDataContainer();
        for (NamespacedKey key : blacklistedNbt)
            if (pdc.has(key)) return true;
        return false;
    }
}