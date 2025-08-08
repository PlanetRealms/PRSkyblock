package gg.mylittleplanet.skyblock.planet.bank;

import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import org.jetbrains.annotations.NotNull;

public class PlanetBankGUI extends ChestGui {
    private final StaticPane pane = new StaticPane(0, 0, 9, 3);

    public PlanetBankGUI(@NotNull PlanetData planetData) {
        super(3, "Planet Bank");
    }

    private void initialize() {

    }
}
