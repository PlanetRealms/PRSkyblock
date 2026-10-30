package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class CrateGUIConfig extends GUIConfig {
    @Getter(AccessLevel.NONE)
    private final List<Integer> reelColumns;
    @Getter(AccessLevel.NONE)
    private final List<Integer> reelRows;
    @Getter(AccessLevel.NONE)
    private final Map<Integer, SelectionButtons> selections;
    private final String openButton;
    private final Animation animation;

    public CrateGUIConfig(String title, String[] pattern,
                          Map<Character, ButtonMapping> buttonMappings,
                          Map<String, GUIButton> items,
                          List<Integer> reelColumns, List<Integer> reelRows,
                          Map<Integer, SelectionButtons> selections, String openButton,
                          Animation animation) {
        super(title, pattern, buttonMappings, items);
        this.reelColumns = reelColumns;
        this.reelRows = reelRows;
        this.selections = selections;
        this.openButton = openButton;
        this.animation = animation;
    }

    @UnmodifiableView
    public List<Integer> getReelColumns() {
        return Collections.unmodifiableList(this.reelColumns);
    }

    @UnmodifiableView
    public List<Integer> getReelRows() {
        return Collections.unmodifiableList(this.reelRows);
    }

    @UnmodifiableView
    public Map<Integer, SelectionButtons> getSelections() {
        return Collections.unmodifiableMap(this.selections);
    }

    @NotNullByDefault
    public record SelectionButtons(String available, String selected) {
    }

    public record Animation(int spinSteps, int staggerTicks, int flashDelayTicks,
                            int flashIntervalTicks, int flashTransitions) {
    }
}
