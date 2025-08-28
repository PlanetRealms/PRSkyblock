package gg.mylittleplanet.skyblock.season;

import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.*;

@Entity(value = "seasons")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public final class GlobalSeasonData {
    private int seasonNumber;
    private long seasonEndTimestamp;
}

