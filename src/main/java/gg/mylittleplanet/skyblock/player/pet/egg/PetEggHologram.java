package gg.mylittleplanet.skyblock.player.pet.egg;

import com.google.common.util.concurrent.AtomicDouble;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.TextLine;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PetEggHologram extends Hologram {
    private static final IHologramPool<PetEggHologram> POOL = MLPSkyblock.INSTANCE.getHoloEasy().startPool(100, false);

    private final @NotNull PetEggInstance petEggInstance;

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
        final List<String> hatchedLines = PetConfig.Egg.Hologram.HATCHING.getValue();
        final List<String> readyLines = PetConfig.Egg.Hologram.READY.getValue();

        final AtomicDouble offsetCounter = new AtomicDouble(0);
        final long timeLeftSec = (this.petEggInstance.getPetEgg().hatchTimestamp() - System.currentTimeMillis()) / 1000;
        if (timeLeftSec > 0) {
            return hatchedLines.stream()
                    .map(str -> new TextLine(
                                    this,
                                    player -> ColorUtils.toColoredLegacy(
                                            str.replace("<time>", TimeUtils.formatTime(
                                                    (this.petEggInstance.getPetEgg().hatchTimestamp() - System.currentTimeMillis()) / 1000
                                            ))
                                    )
                            ).yOffset(offsetCounter.getAndAdd(-0.25))
                    )
                    .toList();
        } else {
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
        this.replaceLines(this.getNewLines());
    }
}
