package com.planetrealms.skyblock.planet.boosters.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.commons.utils.EnumUtils;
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
        final List<ProtocolBooster> entries = new ArrayList<>(this.remotePlanetData.getBoosters());
        entries.sort(Comparator.comparingLong(ProtocolBooster::getExpireTime));

        for (@NotNull ProtocolBooster entry : entries)
            if (entry.getType() == this.boosterType)
                items.add(this.getBoosterItem(entry));

        this.resultsPane.populateWithGuiItems(items, this.mask);

        this.drawPageButtons(this.resultsPane, this.buttonsPane);
        this.addPane(Slot.fromIndex(0), this.resultsPane);
        this.addPane(Slot.fromIndex(0), this.buttonsPane);
    }

    private GuiItem getBoosterItem(ProtocolBooster booster) {
        return GuiButton.of(this.config.getItems().get("entry").itemBuilder()
                .addTagResolvers(
                        Placeholder.parsed("type", EnumUtils.getFancyName(booster.getType())),
                        Placeholder.parsed("starts_in", System.currentTimeMillis() > booster.getStartTime()
                                ? "Currently active"
                                : TimeUtils.formatTime((booster.getStartTime() - System.currentTimeMillis()) / 1000)
                        ),
                        Placeholder.parsed("ends_in", booster.isPermanent()
                                ? "Permanent"
                                : System.currentTimeMillis() > booster.getExpireTime()
                                ? "Expired"
                                : TimeUtils.formatTime((booster.getExpireTime() - System.currentTimeMillis()) / 1000)
                        ),
                        Placeholder.parsed("multiplier", NumberUtils.roundBy(booster.getMultiplier(), 2) + "")
                )
                .builder()
        );
    }
}
