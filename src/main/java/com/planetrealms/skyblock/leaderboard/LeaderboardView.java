package com.planetrealms.skyblock.leaderboard;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A user-facing leaderboard made up of one or more ranked pages.
 *
 * <p>The ranked data stays in {@link AbstractLeaderboard} instances while this
 * class only describes how those rankings are presented together. A view with
 * multiple pages can therefore be used by both GUIs and holograms without
 * duplicating ranking state.</p>
 */
public record LeaderboardView(
        @NotNull String name,
        @NotNull List<@NotNull AbstractLeaderboard> pages
) {

    public LeaderboardView {
        if (pages.isEmpty())
            throw new IllegalArgumentException("A leaderboard view must contain at least one page");

        pages = List.copyOf(pages);
    }

    public int getPageCount() {
        return this.pages.size();
    }

    public @NotNull AbstractLeaderboard getPage(int index) {
        return this.pages.get(Math.floorMod(index, this.pages.size()));
    }

    public int getNextPageIndex(int currentIndex) {
        return Math.floorMod(currentIndex + 1, this.pages.size());
    }

    public int getPreviousPageIndex(int currentIndex) {
        return Math.floorMod(currentIndex - 1, this.pages.size());
    }
}
