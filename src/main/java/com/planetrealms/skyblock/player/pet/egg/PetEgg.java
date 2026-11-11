package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A persisted hatch job, owned by a player's hatch slot rather than a world location.
 * The timer continues while the player is offline.
 */
@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class PetEgg {
    private long hatchTimestamp;
    private @NotNull String tierId;
    private float hatchSpeedMultiplier;
    private int chance = 100;
    private boolean hatchSuccessful = true;

    private final transient AtomicBoolean opening = new AtomicBoolean();

    public boolean isHatched() {
        return System.currentTimeMillis() >= this.hatchTimestamp;
    }

    public boolean tryBeginOpening() {
        return this.opening.compareAndSet(false, true);
    }

    public void resetOpening() {
        this.opening.set(false);
    }
}
