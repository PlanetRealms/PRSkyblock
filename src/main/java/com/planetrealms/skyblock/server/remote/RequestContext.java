package com.planetrealms.skyblock.server.remote;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Describes how an RPC result should be observed. Transport errors are always logged
 * and propagated; response validation is explicit because not every response uses
 * Boolean.TRUE to mean success.
 */
public record RequestContext<R>(
        @NotNull DebugSourceImpl source,
        @NotNull String description,
        @NotNull Predicate<? super R> accepted
) {
    public RequestContext {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(accepted, "accepted");
    }

    public static <R> @NotNull RequestContext<R> anyReply(
            @NotNull DebugSourceImpl source,
            @NotNull String description
    ) {
        return new RequestContext<>(source, description, _ -> true);
    }

    public static @NotNull RequestContext<Boolean> positiveReply(
            @NotNull DebugSourceImpl source,
            @NotNull String description
    ) {
        return new RequestContext<>(source, description, Boolean.TRUE::equals);
    }
}
