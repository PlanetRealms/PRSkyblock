package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Getter
public abstract class AbstractPlanetPointsSource<K, V, C extends PlanetPointsContext> extends PlanetPointsSource<C> {
    protected final @NotNull Map<K, V> stats;

    public AbstractPlanetPointsSource(@NotNull PlanetPointsSourceType type) {
        this(type, new HashMap<>());
    }

    public AbstractPlanetPointsSource(@NotNull PlanetPointsSourceType type, @NotNull Map<K, V> stats) {
        super(type);
        this.stats = stats;
    }

    protected abstract @NotNull K getKeyFromContext(@NotNull C context);
    protected abstract @NotNull V getEmptyValue();
    protected abstract @NotNull V updateValue(@NotNull V oldVal, @NotNull C context);

    @Override
    public int getTotalPoints() {
        return stats.values().stream().mapToInt(this::extractPoints).sum();
    }

    public int getTotalCount() {
        return stats.values().stream().mapToInt(this::extractCount).sum();
    }

    protected abstract int extractPoints(@NotNull V value);
    protected abstract int extractCount(@NotNull V value);

    public @NotNull V getStatForKey(@NotNull K key) {
        return stats.getOrDefault(key, getEmptyValue());
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        final K key = this.getKeyFromContext(context);
        final V current = stats.getOrDefault(key, this.getEmptyValue());
        final V updated = this.updateValue(current, context);
        stats.put(key, updated);
        // Level up logic can also be abstracted into a hook
    }
}