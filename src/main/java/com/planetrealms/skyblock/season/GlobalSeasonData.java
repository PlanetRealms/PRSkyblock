package com.planetrealms.skyblock.season;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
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

