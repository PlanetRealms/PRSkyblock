package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.skyblock.item.fake.BaseFakeItemModificationConfig;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

@Getter
public final class FakeItemEnchantmentBonusConfig extends BaseFakeItemModificationConfig {
    private final @NotNull List<@NotNull Component> headerLore;
    private final @NotNull List<@NotNull String> entryLore;
    private final @NotNull List<@NotNull Component> footerLore;

    public FakeItemEnchantmentBonusConfig(boolean enabled,
                                          @NotNull EnumSet<@NotNull Material> blacklistedMaterials,
                                          @NotNull HashSet<@NotNull NamespacedKey> blacklistedNbt,
                                          @NotNull HashSet<@NotNull NamespacedKey> requiredNbt,
                                          @NotNull EnumSet<@NotNull Material> whitelistedMaterials,
                                          @NotNull List<@NotNull Component> headerLore, 
                                          @NotNull List<@NotNull String> entryLore, 
                                          @NotNull List<@NotNull Component> footerLore) {
        super(enabled, blacklistedMaterials, blacklistedNbt, requiredNbt, whitelistedMaterials);
        this.headerLore = headerLore;
        this.entryLore = entryLore;
        this.footerLore = footerLore;
    }
}