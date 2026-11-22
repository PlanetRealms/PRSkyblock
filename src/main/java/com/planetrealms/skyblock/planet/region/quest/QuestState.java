package com.planetrealms.skyblock.planet.region.quest;

import com.planetrealms.morphia.annotations.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashSet;
import java.util.Set;

/** Immutable after construction; safe to share with remote snapshots. */
@Entity
@Getter
@NoArgsConstructor
@NotNullByDefault
public final class QuestState {
    private long period;
    private double value;
    private Set<String> distinct = new HashSet<>();

    public QuestState(long period, double value, Set<String> distinct) {
        this.period = period;
        this.value = value;
        this.distinct = Set.copyOf(distinct);
    }

    public Set<String> getDistinct() {
        return Set.copyOf(this.distinct);
    }

    public QuestState advance(long period, double quantity, String variant, QuestSpec spec) {
        final double previous = this.period == period ? this.value : 0;
        if (previous >= spec.amount()) return this;
        final Set<String> values = new HashSet<>(this.period == period ? this.distinct : Set.of());
        final double next = switch (spec.aggregation()) {
            case COUNT -> previous + 1;
            case SUM -> previous + quantity;
            case MAX -> Math.max(previous, quantity);
            case DISTINCT -> {
                if (!variant.isEmpty()) values.add(variant);
                yield values.size();
            }
        };
        return new QuestState(period, Math.min(spec.amount(), next), values);
    }
}
