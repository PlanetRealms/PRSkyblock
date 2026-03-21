package gg.mylittleplanet.skyblock.item.fake;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

@Getter
public abstract class FakeItemModification<C extends FakeItemModificationConfig> {
    private final @NotNull String id;
    private final @NotNull C config;

    // Each modification uses a unique invisible prefix for its lore lines
    // so removal is scoped and doesn't collide with other modifications
    // FIXME Check
    private final @NotNull Component lorePrefix;

    private final int orderIndex;

    protected FakeItemModification(@NotNull String id, @NotNull Class<C> configClass, int orderIndex) {
        this(id, FakeItemModificationConfig.loadConfig(configClass, id), orderIndex);
    }

    protected FakeItemModification(@NotNull String id, @NotNull C config, int orderIndex) {
        this.id = id;
        this.config = config;
        this.orderIndex = orderIndex;
        this.lorePrefix = Component.text("§z".repeat(orderIndex));
    }

    /**
     * Check if this specific modification should be applied to this item.
     * Delegates to config blacklist by default but can be overridden.
     */
    public boolean shouldApply(@NotNull MLPPlayer holder, @NotNull FakeItemData data) {
        if (!config.isEnabled()) return false;
        return config.hasRequiredNbt(data.getItemMeta())
                && !config.isBlacklisted(data.getMaterial(), data.getItemMeta());
    }

    /**
     * Apply the modification to the fake item data.
     * This is where display name, lore, material, custom model data, etc. get changed.
     */
    public abstract void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data);

    public void remove(@NotNull ItemMeta meta) {
        final var lore = meta.getLore();
        if (lore == null) return;

        final int expectedLen = this.getOrderIndex() * 2; // since we have §z pairs, each pair is 2 chars

        lore.removeIf(line -> {
            if (line == null || line.length() < expectedLen) return false;
            for (int i = 0; i < expectedLen; i++) {
                if (line.charAt(i) != '§' || line.charAt(i + 1) != 'z') return false;
                i++;  // Skip §z pair
            }
            return true;  // Matches exact number of §z repeated
        });

        if (lore.isEmpty())
            meta.setLore(null);
        else meta.setLore(lore);
    }
}