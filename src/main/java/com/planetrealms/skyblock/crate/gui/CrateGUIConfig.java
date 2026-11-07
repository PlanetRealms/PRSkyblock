package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class CrateGUIConfig extends GUIConfig {
    @Getter(onMethod_ = @Unmodifiable)
    private final @Unmodifiable List<Integer> reelColumns;
    @Getter(onMethod_ = @Unmodifiable)
    private final @Unmodifiable List<Integer> reelRows;
    @Getter(onMethod_ = @Unmodifiable)
    private final @Unmodifiable Map<Integer, SelectionButtons> selections;
    @Getter(onMethod_ = @Unmodifiable)
    private final @Unmodifiable Map<String, SelectionButtons> sections;
    private final String openButton;
    private final Animation animation;

    public CrateGUIConfig(
            String title,
            String[] pattern,
            Map<Character, ButtonMapping> buttonMappings,
            Map<String, GUIButton> items,
            List<Integer> reelColumns,
            List<Integer> reelRows,
            Map<Integer, SelectionButtons> selections,
            Map<String, SelectionButtons> sections,
            String openButton,
            Animation animation
    ) {
        super(title, pattern, buttonMappings, items);
        this.reelColumns = List.copyOf(reelColumns);
        this.reelRows = List.copyOf(reelRows);
        this.selections = Map.copyOf(selections);
        this.sections = Map.copyOf(sections);
        this.openButton = openButton;
        this.animation = animation;
    }

    /**
     * Gson can populate fields without invoking the constructor, so normalize
     * deserialized configurations through the defensive-copy constructor.
     */
    public CrateGUIConfig immutableCopy() {
        return new CrateGUIConfig(
                this.getTitle(),
                this.getPattern(),
                this.getButtonMappings(),
                this.getItems(),
                this.reelColumns,
                this.reelRows,
                this.selections,
                this.sections,
                this.openButton,
                this.animation
        );
    }

    public record SelectionButtons(String available, String selected) {
    }

    public record Animation(
            int spinSteps,
            int staggerTicks,
            int flashDelayTicks,
            int flashIntervalTicks,
            int flashTransitions
    ) {
    }
}
