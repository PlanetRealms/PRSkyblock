package com.planetrealms.skyblock.player.rank;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.gui.adapter.GUISlotsAdapter;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class RankGUIConfig extends GUIConfig {
    private final @NotNull List<@NotNull RankEntry> rankEntries;

    public RankGUIConfig(@NotNull String title,
                         @NotNull String @NotNull[] pattern,
                         @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                         @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                         @NotNull List<@NotNull RankEntry> rankEntries) {
        super(title, pattern, buttonMappings, items);
        this.rankEntries = rankEntries;
        this.rankEntries.sort((r1, r2) -> Integer.compare(r2.priority, r1.priority));
    }

    public record RankEntry(
            @NotNull String rankName,
            int priority,
            long starsCost,
            @NotNull List<@NotNull String> purchaseActions,
            @NotNull ConfigItemBuilder available,
            @NotNull ConfigItemBuilder discounted,
            @NotNull ConfigItemBuilder bought,
            @SerializedName(value = "slot", alternate = {"slots"})
            @JsonAdapter(GUISlotsAdapter.class)
            int @NotNull [] slots
    ) {}
}
