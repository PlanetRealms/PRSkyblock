package gg.mylittleplanet.skyblock.season;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import lombok.*;

@Entity(value = "seasons", useDiscriminator = false)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class GlobalSeasonData {
    @Id
    private int seasonNumber;
    private long seasonEndTimestamp;
}

