package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PointStats {
    public static final PointStats EMPTY = new PointStats(0, 0);
    private double points;
    private int count;
}