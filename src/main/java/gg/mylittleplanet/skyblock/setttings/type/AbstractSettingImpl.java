package gg.mylittleplanet.skyblock.setttings.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AbstractSettingImpl {
    BOOLEAN(Boolean.class);

    private final Class<?> clazz;
}
