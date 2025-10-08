package gg.mylittleplanet.skyblock.setttings.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AbstractSettingImpl {
    BOOLEAN(Boolean.class),
    ENUM(Enum.class);

    private final Class<?> clazz;
}
