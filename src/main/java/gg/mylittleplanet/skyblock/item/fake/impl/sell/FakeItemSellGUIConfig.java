package gg.mylittleplanet.skyblock.item.fake.impl.sell;

import gg.mylittleplanet.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@Getter
public final class FakeItemSellGUIConfig extends BaseFakeItemModificationConfig {
    private final @NotNull List<@NotNull String> leftClickLore; 
    private final @NotNull List<@NotNull String> rightClickLore;

    public FakeItemSellGUIConfig(boolean enabled,
                                 @NotNull EnumSet<@NotNull Material> blacklistedMaterials,
                                 @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt,
                                 @NotNull EnumSet<@NotNull Material> whitelistedMaterials, 
                                 @NotNull List<@NotNull String> leftClickLore, 
                                 @NotNull List<@NotNull String> rightClickLore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, whitelistedMaterials);
        this.leftClickLore = leftClickLore;
        this.rightClickLore = rightClickLore;
    }
}