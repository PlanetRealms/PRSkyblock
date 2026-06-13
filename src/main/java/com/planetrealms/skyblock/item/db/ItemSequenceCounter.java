package com.planetrealms.skyblock.item.db;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import lombok.*;
import org.jetbrains.annotations.NotNull;

@Entity(value = "items.counters", useDiscriminator = false)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter
public class ItemSequenceCounter {
    @Id
    private @NotNull String id;
    private long value;
}