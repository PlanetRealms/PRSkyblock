package gg.mylittleplanet.skyblock.player.pet.egg;

import com.google.common.util.concurrent.AtomicDouble;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.TextLine;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.util.List;

// FIXME sometimes gets stuck when taking out the egg from the GUI - IT'S RIGHT WHEN GETTING PLACED. CREATES TWO HOLOS
public class PetEggHologram extends Hologram {
    private static final IHologramPool<PetEggHologram> POOL = MLPSkyblock.INSTANCE.getHoloEasy().startPool(100, false);

    private final @NotNull PetEggInstance petEggInstance;
    private boolean finishedHatching;

    public PetEggHologram(@NotNull PetEggInstance petEggInstance) {
        super(
                MLPSkyblock.INSTANCE.getHoloEasy(),
                petEggInstance.getMob().getLocation().clone()
        );
        this.petEggInstance = petEggInstance;

        this.initialize();
        this.show(POOL);
    }

    private void initialize() {
        this.getLines().addAll(this.getNewLines());
    }

    private List<TextLine> getNewLines() {
        final List<String> hatchedLines = PetConfig.Egg.Hologram.HATCHING.get();
        final List<String> readyLines = PetConfig.Egg.Hologram.READY.get();

        final AtomicDouble offsetCounter = new AtomicDouble(0);
        final long timeLeftSec = (this.petEggInstance.getPetEgg().getHatchTimestamp() - System.currentTimeMillis()) / 1000;
        if (timeLeftSec > 0) {
            this.finishedHatching = false;
            return hatchedLines.stream()
                    .map(str -> new TextLine(
                                    this,
                                    player -> ColorUtils.toColoredLegacy(
                                            str.replace("<time>", TimeUtils.formatTime(timeLeftSec))
                                    )
                            ).yOffset(offsetCounter.getAndAdd(-0.25))
                    )
                    .toList();
        } else {
            this.finishedHatching = true;
            return readyLines.stream()
                    .map(str -> new TextLine(
                                    this,
                                    player -> ColorUtils.toColoredLegacy(str)
                            ).yOffset(offsetCounter.getAndAdd(-0.25))
                    )
                    .toList();
        }
    }

    public void update() {
        System.out.println("HOLOS BEFORE = " + POOL.getHolograms().size());
        // is static content, no need to update
        if (this.finishedHatching) return;

        // need to update for the time left countdown
        this.replaceLines(this.getNewLines());

        System.out.println("HOLOS TOTAL = " + POOL.getHolograms().size());
    }

    public void kill() {
        this.hide(POOL);
    }
}
