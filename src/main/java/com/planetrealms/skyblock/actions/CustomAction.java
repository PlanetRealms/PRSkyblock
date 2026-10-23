package com.planetrealms.skyblock.actions;

import com.planetrealms.skyblock.actions.context.ActionContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@NotNullByDefault
@Getter
@Accessors(makeFinal = true)
public abstract class CustomAction<T extends ActionContext> {
    private final Class<T> contextClass;
    private final boolean asyncSafe;

    public abstract CompletableFuture<Boolean> runAction(T context,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders
    );
}
