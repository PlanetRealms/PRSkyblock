package com.planetrealms.skyblock.planet.advertisement.bid;

import com.planetrealms.commons.mongo.single.MongoSingleData;
import com.planetrealms.morphia.annotations.Entity;
import lombok.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@Entity(value = "auction.bid_data", useDiscriminator = false)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlanetAdvertisementBidData extends MongoSingleData {
    private @NotNull Map<@NotNull UUID, @NotNull Long> bids;
    private long endTimestamp;

    public PlanetAdvertisementBidData(long endTimestamp) {
        this.bids = new HashMap<>();
        this.endTimestamp = endTimestamp;
    }
}
