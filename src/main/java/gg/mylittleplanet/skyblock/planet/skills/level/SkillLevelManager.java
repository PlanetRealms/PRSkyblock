package gg.mylittleplanet.skyblock.planet.skills.level;

import gg.mylittleplanet.toolkit.data.DataMapManager;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public abstract class SkillLevelManager extends DataMapManager<Integer, SkillLevel> {

    public SkillLevelManager() {
        this.fill();
    }

    protected abstract void fill();

    public @NotNull SkillLevel getFirstLevelExp() {
        return this.get(this.getFirstLevel());
    }

    public int getFirstLevel() {
        return this.getKeys().toArray(Integer[]::new)[0];
    }

    public @NotNull SkillLevel getLastLevelExp() {
        return this.get(this.getLastLevel());
    }

    public int getLastLevel() {
        return this.getKeys().toArray(Integer[]::new)[this.getKeys().size() - 1];
    }

    @Override
    public @NotNull SkillLevel get(@NotNull Integer key) {
        return super.getOrDefault(key, () -> {
            // If the key does not exist, return the experience required for the last level
            if (key < this.getFirstLevel()) {
                INSTANCE.getLogger().warning("Key " + key + " is less than the first level. Returning first level experience.");
                return this.getFirstLevelExp();
            } else if (key > this.getLastLevel()) {
                INSTANCE.getLogger().warning("Key " + key + " is greater than the last level. Returning last level experience.");
                return this.getLastLevelExp();
            }
            throw new IllegalArgumentException("Key " + key + " is not a valid level.");
        });
    }

    /**
     * Calculates the level and experience.
     *
     * @param xp The current experience points.
     * @return The pair of level and experience
     */
    public @NotNull LevelInfo getLevel(final int xp) {
        int level = 0; // Start at level 1
        for (Map.Entry<Integer, SkillLevel> data : this.getMap().entrySet()) {
            if (data.getValue().xp() > xp)
                break;

            level = data.getKey();
        }
        return new LevelInfo(level, this.get(level));
    }

    /**
     * Calculates the progress towards the next level as a float between 0.0 and 1.0.
     *
     * @param xp The current experience points.
     * @return The progress towards the next level.
     */
    public float getProgress(int xp) {
        final LevelInfo data = this.getLevel(xp);
        final int level = data.level();
        final int levelExp = data.data().xp();
        final int nextLevelExp = this.get(level + 1).xp();

        return Math.min(1, (float) (xp - levelExp) / (nextLevelExp - levelExp));
    }

    public @NotNull String getProgressBar(int amount) {
        final double percentage = this.getProgress(amount);
        final int progressBarLength = 30;
        final String character = "|";
        final int filledBars = (int) Math.round(progressBarLength * percentage);

        return "<green>" + character.repeat(Math.max(0, filledBars)) +
                "<red>" + character.repeat(Math.max(0, progressBarLength - filledBars));
    }

    public record LevelInfo(int level, @NotNull SkillLevel data) {}
}
