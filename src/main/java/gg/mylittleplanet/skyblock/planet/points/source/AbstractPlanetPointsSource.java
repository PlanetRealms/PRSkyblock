package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@Getter
@ToString(callSuper = true)
public abstract class AbstractPlanetPointsSource<K, V, C extends PlanetPointsContext> extends PlanetPointsSource<C> {
    protected final @NotNull Map<K, V> statsMap;

    public AbstractPlanetPointsSource(@NotNull PlanetPointsSourceType type) {
        this(type, new HashMap<>());
    }

    public AbstractPlanetPointsSource(@NotNull PlanetPointsSourceType type, @NotNull Map<K, V> statsMap) {
        super(type);
        this.statsMap = statsMap;
    }

    protected abstract @NotNull K getKeyFromContext(@NotNull C context);
    protected abstract @NotNull V getEmptyValue();
    protected abstract @NotNull V updateValue(@NotNull V oldVal, @NotNull C context);

    @Override
    public double getTotalPoints() {
        return statsMap.values().stream().mapToDouble(this::extractPoints).sum();
    }

    public int getTotalCount() {
        return statsMap.values().stream().mapToInt(this::extractCount).sum();
    }

    protected abstract double extractPoints(@NotNull V value);
    protected abstract int extractCount(@NotNull V value);

    public @NotNull V getStatForKey(@NotNull K key) {
        return statsMap.getOrDefault(key, getEmptyValue());
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        final K key = this.getKeyFromContext(context);
        final V current = statsMap.getOrDefault(key, this.getEmptyValue());
        final V updated = this.updateValue(current, context);
        statsMap.put(key, updated);
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_DATA,
                String.format(
                        "Added points to source %s for planet %s: %s -> %s",
                        this.getType(),
                        data.getPlanetId(),
                        current,
                        updated
                )
        );
        // Level up logic can also be abstracted into a hook
    }
}