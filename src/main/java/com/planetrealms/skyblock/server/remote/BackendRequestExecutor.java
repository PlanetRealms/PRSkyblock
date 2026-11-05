package com.planetrealms.skyblock.server.remote;

import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.protocol.communication.ProxyBoundRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;

/**
 * The application-facing entry point for acknowledged inter-server operations.
 *
 * <p>Domain services own the business operation and choose its authoritative
 * backend. This executor handles transport, local/remote dispatch and observing
 * the result without converting failures into successful replies.</p>
 *
 * <p>Do not call registered request handlers directly. A local operation must
 * call the same domain implementation that its remote request handler uses.</p>
 */
public final class BackendRequestExecutor {
    private final PRSkyblock plugin;

    public BackendRequestExecutor(@NotNull PRSkyblock plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public <R> @NotNull CompletableFuture<R> execute(
            @NotNull String targetServer,
            @NotNull ForwardRequest<R> remoteRequest,
            @NotNull Supplier<? extends CompletionStage<R>> localAction,
            @NotNull RequestContext<R> context
    ) {
        Objects.requireNonNull(localAction, "localAction");
        if (!targetServer.equals(plugin.getServerId()))
            return this.forward(targetServer, remoteRequest, context);

        final CompletionStage<R> localResult;
        try {
            localResult = Objects.requireNonNull(localAction.get(), "localAction result");
        } catch (Exception exception) {
            return this.observe(
                    CompletableFuture.failedFuture(exception),
                    context,
                    "local backend"
            );
        }
        return this.observe(localResult, context, "local backend");
    }

    public <R> @NotNull CompletableFuture<R> forward(
            @NotNull String targetServer,
            @NotNull ForwardRequest<R> request,
            @NotNull RequestContext<R> context
    ) {
        Objects.requireNonNull(targetServer, "targetServer");
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(context, "context");
        return this.observe(
                plugin.getCommunicator().forward(targetServer, request),
                context,
                "backend " + targetServer
        );
    }

    /** Default transport observation for typed backend RPCs. */
    public <R> @NotNull CompletableFuture<R> forward(
            @NotNull String targetServer,
            @NotNull ForwardRequest<R> request
    ) {
        return this.forward(
                targetServer,
                request,
                RequestContext.anyReply(
                        DebugSourceImpl.RABBITMQ,
                        request.getClass().getSimpleName()
                )
        );
    }

    public @NotNull CompletableFuture<Boolean> forwardBoolean(
            @NotNull String targetServer,
            @NotNull ForwardRequest<Boolean> request,
            @NotNull DebugSourceImpl source,
            @NotNull String description
    ) {
        return this.forward(
                targetServer,
                request,
                RequestContext.positiveReply(source, description)
        );
    }

    public <R> @NotNull CompletableFuture<R> requestProxy(
            @NotNull ProxyBoundRequest<R> request,
            @NotNull RequestContext<R> context
    ) {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(context, "context");
        return this.observe(
                plugin.getCommunicator().requestProxy(request),
                context,
                "proxy"
        );
    }

    /** Default transport observation for backend-to-proxy RPCs. */
    public <R> @NotNull CompletableFuture<R> requestProxy(
            @NotNull ProxyBoundRequest<R> request
    ) {
        return this.requestProxy(
                request,
                RequestContext.anyReply(
                        DebugSourceImpl.RABBITMQ,
                        request.getClass().getSimpleName()
                )
        );
    }

    private <R> @NotNull CompletableFuture<R> observe(
            @NotNull CompletionStage<R> stage,
            @NotNull RequestContext<R> context,
            @NotNull String destination
    ) {
        return stage.toCompletableFuture().whenComplete((response, error) -> {
            if (error != null) {
                PRSkyblock.DEBUG_LOGGER.error(
                        context.source(),
                        context.description() + " on " + destination + " failed",
                        error
                );
            } else if (!context.accepted().test(response)) {
                PRSkyblock.DEBUG_LOGGER.error(
                        context.source(),
                        context.description() + " on " + destination + " was rejected"
                );
            }
        });
    }
}
