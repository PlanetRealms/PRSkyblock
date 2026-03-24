package gg.mylittleplanet.skyblock.planet.boosters.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import gg.mylittleplanet.commons.utils.EnumUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.*;


public class PlanetBoosterListGUI extends ConfigChestGUI {
    private final PaginatedMaskPane resultsPane;
    private final StaticPane buttonsPane;
    private final @NotNull RemotePlanetData remotePlanetData;
    private final @NotNull BoosterType boosterType;

    public PlanetBoosterListGUI(@NotNull RemotePlanetData planetData, @NotNull BoosterType boosterType) {
        super("planet_booster_list");
        this.resultsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.HIGH);
        this.buttonsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.remotePlanetData = planetData;
        this.boosterType = boosterType;

        this.initialize();
    }

    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();
        final List<Booster> entries = new ArrayList<>(this.remotePlanetData.getBoosters());
        entries.sort(Comparator.comparingLong(Booster::getExpireTime));

        for (@NotNull Booster entry : entries)
            if (entry.getType() == this.boosterType)
                items.add(this.getBoosterItem(entry));

        this.resultsPane.populateWithGuiItems(items, this.mask);

        this.drawPageButtons(this.resultsPane, this.buttonsPane);
        this.addPane(Slot.fromIndex(0), this.resultsPane);
        this.addPane(Slot.fromIndex(0), this.buttonsPane);
    }

    private GuiButton getBoosterItem(Booster booster) {
        return new GuiButton(this.config.getItems().get("entry").itemBuilder()
                .addTagResolvers(
                        Placeholder.parsed("type", EnumUtils.getFancyName(booster.getType())),
                        Placeholder.parsed("starts_in", System.currentTimeMillis() > booster.getStartTime()
                                ? "Currently active"
                                : TimeUtils.formatTime((booster.getStartTime() - System.currentTimeMillis()) / 1000)
                        ),
                        Placeholder.parsed("ends_in", System.currentTimeMillis() > booster.getExpireTime()
                                ? "Expired"
                                : TimeUtils.formatTime((booster.getExpireTime() - System.currentTimeMillis()) / 1000)
                        ),
                        Placeholder.parsed("multiplier", NumberUtils.roundBy(booster.getMultiplier(), 2) + "")
                )
                .build()
        );
    }
}
