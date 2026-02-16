package gg.mylittleplanet.skyblock.item.db;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import lombok.*;

@Entity(value = "items.counters", useDiscriminator = false)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter
public class ItemSequenceCounter {
    @Id
    private String id;
    private long value;
}