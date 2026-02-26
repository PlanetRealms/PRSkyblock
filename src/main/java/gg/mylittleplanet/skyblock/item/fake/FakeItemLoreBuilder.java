package gg.mylittleplanet.skyblock.item.fake;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FakeItemLoreBuilder {
    private final @NotNull FakeItemData data;
    private @Nullable List<Component> lore;
    private boolean modified = false;

    public FakeItemLoreBuilder(@NotNull FakeItemData data) {
        this.data = data;
    }

    public @NotNull List<Component> getLore() {
        if (lore == null) {
            final var metaLore = data.getItemMeta().lore();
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
    
    public void addLine(int index, @NotNull Component line) {
        this.getLore().add(index, line);
        modified = true;
    }
    
    public void addLines(@NotNull List<@NotNull Component> lines) {
        this.getLore().addAll(lines);
        modified = true;
    }
    
    public void addLines(int index, @NotNull List<@NotNull Component> lines) {
        this.getLore().addAll(index, lines);
        modified = true;
    }

    /**
     * Flush once after all modifications have run.
     */
    public void apply() {
        if (!modified) 
            return;
        data.getItemMeta().lore(lore);
        data.setDirty(true);
    }
}