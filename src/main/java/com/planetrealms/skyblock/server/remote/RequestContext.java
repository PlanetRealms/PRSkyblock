package com.planetrealms.skyblock.server.remote;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.function.Predicate;

/**
 * Describes how an RPC result should be observed. Transport errors are always logged
 * and propagated; response validation is explicit because not every response uses
 * Boolean.TRUE to mean success.
 */
@NotNullByDefault
public record RequestContext<R>(
        DebugSourceImpl source,
        String description,
        Predicate<? super R> accepted
) {
    public static <R> RequestContext<R> anyReply(
            DebugSourceImpl source,
            String description
    ) {
        return new RequestContext<>(source, description, _ -> true);
    }

    public static RequestContext<Boolean> positiveReply(
            DebugSourceImpl source,
            String description
    ) {
        return new RequestContext<>(source, description, Boolean.TRUE::equals);
    }
}
