package gg.mylittleplanet.skyblock.item.db;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.morphia.annotations.Indexed;
import lombok.*;
import org.jetbrains.annotations.NotNull;

@Entity(value = "items.counters", useDiscriminator = false)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter
public class ItemSequenceCounter {
    @Id
    private @NotNull String id;
    @Indexed
    private long value;
}