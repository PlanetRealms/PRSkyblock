package gg.mylittleplanet.skyblock.economy.context;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class EconomyContext {

    private final @NotNull EconomyAction action;
}
