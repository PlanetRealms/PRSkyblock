package gg.mylittleplanet.skyblock.player.pet.egg;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

public class PetEggHologram extends Hologram {
    private static final IHologramPool<PetEggHologram> POOL = MLPSkyblock.INSTANCE.getHoloEasy().startPool(100, false);

    private final @NotNull PetEggInstance petEggInstance;
    private double offset = 0.0;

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
        this.createLine(player -> ColorUtils.toColoredLegacy(
                "<gold><bold>Hatching Egg"
        ));

        this.createLine(player -> {
            final long hatchTimeSec = (this.petEggInstance.getPetEgg().hatchTimestamp() - System.currentTimeMillis()) / 1000;
            if (hatchTimeSec > 0) {
                return ColorUtils.toColoredLegacy(
                        "<white>Time Left: <yellow>" + TimeUtils.formatTime(hatchTimeSec)
                );
            }

            return ColorUtils.toColoredLegacy(
                    "<green>Click egg to pickup!"
            );
        });
    }

    private void createLine(@NotNull Function<Player, String> text)  {
        this.textLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }
}
