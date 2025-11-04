package gg.mylittleplanet.skyblock.player.attribute;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PlayerAttribute<T> {
    private T value;
}
