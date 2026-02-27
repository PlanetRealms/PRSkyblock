package gg.mylittleplanet.skyblock.planet.skills.level;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

// FIXME is there any need for this to be abstract? Look at how it's handled in the adapter, weird
public abstract class PlanetSkillLevelManager extends DataMapManager<Integer, PlanetSkillLevel> {

    public PlanetSkillLevelManager() {
        this.fill();
    }

    protected abstract void fill();

    public @NotNull PlanetSkillLevel getFirstLevelAmount() {
        return this.get(this.getFirstLevel());
    }

    public int getFirstLevel() {
        return this.getKeys().toArray(Integer[]::new)[0];
    }

    public @NotNull PlanetSkillLevel getLastLevelAmount() {
        return this.get(this.getLastLevel());
    }

    public int getLastLevel() {
        return this.getKeys().toArray(Integer[]::new)[this.getKeys().size() - 1];
    }

    @Override
    public @NotNull PlanetSkillLevel get(@NotNull Integer key) {
        return super.getOrDefault(key, () -> {
            // If the key does not exist, return the amount required for the last level
            if (key < this.getFirstLevel()) {
                DEBUG_LOGGER.warn(
                        DebugSourceImpl.PLANET_SKILLS,
                        "Key " + key + " is less than the first level. Returning first level amount."
                );
                return this.getFirstLevelAmount();
            } else if (key > this.getLastLevel()) {
                DEBUG_LOGGER.warn(
                        DebugSourceImpl.PLANET_SKILLS,
                        "Key " + key + " is greater than the last level. Returning last level amount."
                );
                return this.getLastLevelAmount();
            }
            throw new IllegalArgumentException("Key " + key + " is not a valid level.");
        });
    }

    /**
     * Calculates the level and amount.
     *
     * @param amount The current amount.
     * @return The pair of level and amount
     */
    public @NotNull LevelInfo getLevel(final int amount) {
        int level = 0; // Start at level 1
        for (Map.Entry<Integer, PlanetSkillLevel> data : this.getMap().entrySet()) {
            if (data.getValue().amount() > amount)
                break;

            level = data.getKey();
        }
        return new LevelInfo(level, this.get(level));
    }

    /**
     * Calculates the progress towards the next level as a float between 0.0 and 1.0.
     *
     * @param amount The current amount.
     * @return The progress towards the next level.
     */
    public float getProgress(int amount) {
        final LevelInfo data = this.getLevel(amount);
        final int level = data.level();
        final int levelAmount = data.data().amount();
        final int nextLevelAmount = this.get(level + 1).amount();

        return Math.min(1, (float) (amount - levelAmount) / (nextLevelAmount - levelAmount));
    }

    public @NotNull String getProgressBar(int amount) {
        final double percentage = this.getProgress(amount);
        final int progressBarLength = 30;
        final String character = "|";
        final int filledBars = (int) Math.round(progressBarLength * percentage);

        return "<green>" + character.repeat(Math.max(0, filledBars)) +
                "<red>" + character.repeat(Math.max(0, progressBarLength - filledBars));
    }

    public record LevelInfo(int level, @NotNull PlanetSkillLevel data) {
    }
}
