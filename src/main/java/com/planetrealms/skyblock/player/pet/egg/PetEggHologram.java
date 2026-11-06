package com.planetrealms.skyblock.player.pet.egg;

import com.google.common.util.concurrent.AtomicDouble;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.TextLine;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PetEggHologram extends Hologram {
    public static final IHologramPool<PetEggHologram> POOL = PRSkyblock.INSTANCE.getHoloEasy().startPool(100, false, false);

    private final @NotNull PetEggInstance petEggInstance;
    private boolean finishedHatching;

    public PetEggHologram(@NotNull PetEggInstance petEggInstance) {
        super(
                PRSkyblock.INSTANCE.getHoloEasy(),
                petEggInstance.getLocation().clone()
        );
        this.petEggInstance = petEggInstance;

        this.initialize();
    }

    private void initialize() {
        this.getLines().addAll(this.getNewLines());
    }

    private List<TextLine> getNewLines() {
        final String tierId = this.petEggInstance.getPetEgg().getTierId();
        final String tierName = Character.toUpperCase(tierId.charAt(0)) + tierId.substring(1);
        final List<String> hatchingLines = new ArrayList<>(PetConfig.Egg.Hologram.HATCHING.get());
        final float hatchSpeed = this.petEggInstance.getPetEgg().getHatchSpeedMultiplier();
        if (hatchSpeed > 1.0f) {
            final int bonusPercent = Math.round((hatchSpeed - 1.0f) * 100);
            hatchingLines.add(
                    PetConfig.Egg.Hologram.HATCHING_BOOSTER.get()
                            .replace("<bonus>", String.valueOf(bonusPercent))
            );
        }

        final List<String> readyLines = PetConfig.Egg.Hologram.READY.get();

        final AtomicDouble offsetCounter = new AtomicDouble(0);
        final long timeLeftSec = (this.petEggInstance.getPetEgg().getHatchTimestamp() - System.currentTimeMillis()) / 1000;
        if (timeLeftSec > 0) {
            this.finishedHatching = false;
            return hatchingLines.stream()
                    .map(str -> new TextLine(
                                    this,
                                    player -> ColorUtils.toColoredLegacy(
                                            str.replace("<tier>", tierName)
                                                    .replace("<time>", TimeUtils.formatTime(timeLeftSec))
                                    )
                            ).yOffset(offsetCounter.getAndAdd(-0.25))
                    )
                    .toList();
        } else {
            this.finishedHatching = true;
            return readyLines.stream()
                    .map(str -> new TextLine(
                                    this,
                                    player -> ColorUtils.toColoredLegacy(str.replace("<tier>", tierName))
                            ).yOffset(offsetCounter.getAndAdd(-0.25))
                    )
                    .toList();
        }
    }

    public void update() {
        // is static content, no need to update
        if (this.finishedHatching) return;

        // need to update for the time left countdown
        this.replaceLines(this.getNewLines());
    }

    public void kill() {
        this.hide(POOL);
    }
}
