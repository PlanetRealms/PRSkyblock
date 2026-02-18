package gg.mylittleplanet.skyblock.item.fake.impl.worth;

import gg.mylittleplanet.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@Getter
public final class FakeItemWorthConfig extends BaseFakeItemModificationConfig {
    private final int defaultWorth;
    private final @NotNull EnumMap<@NotNull Material, @NotNull Integer> materialWorth;
    private final @NotNull HashMap<@NotNull NamespacedKey, @NotNull Integer> nbtWorth;
    private final @NotNull List<@NotNull String> lore;

    public FakeItemWorthConfig(boolean enabled,
                               @NotNull EnumSet<@NotNull Material> blacklistedMaterials,
                               @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt,
                               @NotNull EnumSet<@NotNull Material> whitelistedMaterials,
                               int defaultWorth,
                               @NotNull EnumMap<@NotNull Material, @NotNull Integer> materialWorth,
                               @NotNull HashMap<@NotNull NamespacedKey, @NotNull Integer> nbtWorth,
                               @NotNull List<@NotNull String> lore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, whitelistedMaterials);
        this.defaultWorth = defaultWorth;
        this.materialWorth = materialWorth;
        this.nbtWorth = nbtWorth;
        this.lore = lore;
    }
}