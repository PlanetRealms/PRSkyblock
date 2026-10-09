package com.planetrealms.skyblock.leaderboard.gui.config;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.gui.adapter.GUISlotsAdapter;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class LeaderboardGUIConfig extends GUIConfig {
    @SerializedName(value = "ownEntrySlot", alternate = {"ownEntrySlots"})
    @JsonAdapter(GUISlotsAdapter.class)
    private final int @NotNull [] ownEntrySlots;
    private final int maxLeaderboardEntries;
    private final @NotNull Map<@NotNull Integer, @NotNull String> entryColors;

    public LeaderboardGUIConfig(@NotNull String title,
                                @NotNull String @NotNull [] pattern,
                                @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                int @NotNull [] ownEntrySlots,
                                int maxLeaderboardEntries,
                                @NotNull Map<@NotNull Integer, @NotNull String> entryColors) {
        super(title, pattern, buttonMappings, items);
        this.ownEntrySlots = ownEntrySlots;
        this.maxLeaderboardEntries = maxLeaderboardEntries;
        this.entryColors = entryColors;
    }
}
