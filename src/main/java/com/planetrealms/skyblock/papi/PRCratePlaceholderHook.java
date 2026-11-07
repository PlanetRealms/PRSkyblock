package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateSection;
import com.planetrealms.skyblock.player.PRPlayer;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PRCratePlaceholderHook extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {
        return "prcrate";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Wega";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.startsWith("shards_required_")) {
            final String key = params.substring("shards_required_".length());
            return String.valueOf(this.getRequiredShards(key));
        }

        final boolean remaining = params.startsWith("shards_remaining_");
        if (!remaining && !params.startsWith("shards_"))
            return null;

        final String key = params.substring(remaining ? "shards_remaining_".length() : "shards_".length());
        final PRPlayer prPlayer = INSTANCE.getPlayerManager().get(player.getUniqueId(), false);
        if (prPlayer == null)
            return "";

        final int shards = prPlayer.getCrateShards(key);
        return String.valueOf(remaining ? Math.max(0, this.getRequiredShards(key) - shards) : shards);
    }

    private int getRequiredShards(String key) {
        final CrateConfig crate = INSTANCE.getCrateConfigManager().get(key);
        if (crate != null) {
            final CrateSection section = crate.getSection(crate.getDefaultSectionId());
            return section == null ? 0 : section.shardsRequired();
        }

        for (final CrateConfig candidate : INSTANCE.getCrateConfigManager().getValues())
            for (final var entry : candidate.getSections().entrySet())
                if (candidate.getSectionKey(entry.getKey()).equals(key))
                    return entry.getValue().shardsRequired();

        return 0;
    }
}
