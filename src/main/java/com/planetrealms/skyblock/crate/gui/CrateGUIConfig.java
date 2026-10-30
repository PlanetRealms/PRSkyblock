package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class CrateGUIConfig extends GUIConfig {
    private final List<Integer> reelColumns;
    private final List<Integer> reelRows;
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

    public record SelectionButtons(String available, String selected) {
    }

    public record Animation(int spinSteps, int staggerTicks, int flashDelayTicks,
                            int flashIntervalTicks, int flashTransitions) {
    }
}
