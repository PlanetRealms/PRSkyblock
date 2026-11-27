package com.planetrealms.skyblock.requirement.planet;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
@ToString
@EqualsAndHashCode
public abstract class RemotePlanetRequirement<V> implements ActionRequirement<RemotePlanetRequirementContext, V> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;
    private final @NotNull List<@NotNull String> notMetActions;
}
