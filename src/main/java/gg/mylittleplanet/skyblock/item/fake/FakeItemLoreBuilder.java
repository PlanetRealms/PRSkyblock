package gg.mylittleplanet.skyblock.item.fake;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FakeItemLoreBuilder {

    private final @NotNull ItemMeta meta;
    private @Nullable List<Component> lore;
    private boolean modified = false;

    public FakeItemLoreBuilder(@NotNull ItemMeta meta) {
        this.meta = meta;
    }

    public @NotNull List<Component> getLore() {
        if (lore == null) {
            final var metaLore = meta.lore();
            lore = metaLore != null
                    ? new ArrayList<>(metaLore)
                    : new ArrayList<>();
        }
        return lore;
    }

    public void addLine(@NotNull Component line) {
        this.getLore().add(line);
        modified = true;
    }

    /**
     * Flush once after all modifications have run.
     */
    public void apply() {
        if (!modified) {
            System.out.println("LORE APPLY BUT NOT MODIFIED");
            return;
        }
        meta.lore(lore);
    }
}