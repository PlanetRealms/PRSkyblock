package com.planetrealms.skyblock.crate.model;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateHologramConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNullByDefault;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class CrateHologram extends Hologram {
    public static final IHologramPool<CrateHologram> POOL = INSTANCE.getHoloEasy().startPool(128, false, false);

    private final CrateConfig crate;

    public CrateHologram(CrateConfig crate, CrateHologramConfig config, Location location) {
        super(INSTANCE.getHoloEasy(), location.clone().add(0, config.height(), 0));
        this.crate = crate;
        double offset = 0;
        for (final String line : config.lines()) {
            this.displayTextLine(player -> this.format(line, player)).yOffset(offset);
            offset -= config.lineSpacing();
        }
    }

    private String format(String text, Player player) {
        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final String defaultId = this.crate.getDefaultSectionId();
        final int shards = prPlayer == null ? 0 : prPlayer.getCrateShards(this.crate.getSectionKey(defaultId));
        final var defaultSection = this.crate.getSection(defaultId);

        String formatted = text.replace("<crate>", this.crate.getDisplayName())
                .replace("<crate_id>", this.crate.getId())
                .replace("<shards>", String.valueOf(shards))
                .replace("<shards_required>", String.valueOf(defaultSection.shardsRequired()));

        for (final var entry : this.crate.getSections().entrySet()) {
            final String sectionId = entry.getKey();
            final int sectionShards = prPlayer == null ? 0 : prPlayer.getCrateShards(this.crate.getSectionKey(sectionId));
            formatted = formatted.replace("<shards_" + sectionId + ">", String.valueOf(sectionShards))
                    .replace("<shards_required_" + sectionId + ">", String.valueOf(entry.getValue().shardsRequired()));
        }
        return ColorUtils.toColoredLegacy(formatted);
    }

    public void update(Player player) {
        if (!this.isShownFor(player))
            return;

        for (final Line<?> line : this.getLines())
            line.update(player);
    }

    public void kill() {
        this.hide(POOL);
    }
}
