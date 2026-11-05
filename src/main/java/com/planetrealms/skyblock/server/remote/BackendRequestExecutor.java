package com.planetrealms.skyblock.server.remote;

import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.protocol.communication.ProxyBoundRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNullByDefault;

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
@NotNullByDefault
public final class BackendRequestExecutor {
    private final PRSkyblock plugin;

    public BackendRequestExecutor(PRSkyblock plugin) {
        this.plugin = plugin;
    }

    public <R> CompletableFuture<R> execute(
            String targetServer,
            ForwardRequest<R> remoteRequest,
            Supplier<? extends CompletionStage<R>> localAction,
            RequestContext<R> context
    ) {
        if (!targetServer.equals(plugin.getServerId()))
            return this.forward(targetServer, remoteRequest, context);

        final CompletionStage<R> localResult;
        try {
            localResult = localAction.get();
        } catch (Exception exception) {
            return this.observe(
                    CompletableFuture.failedFuture(exception),
                    context,
                    "local backend"
            );
        }
        return this.observe(localResult, context, "local backend");
    }

    public <R> CompletableFuture<R> forward(
            String targetServer,
            ForwardRequest<R> request,
            RequestContext<R> context
    ) {
        return this.observe(
                plugin.getCommunicator().forward(targetServer, request),
                context,
                "backend " + targetServer
        );
    }

    /** Default transport observation for typed backend RPCs. */
    public <R> CompletableFuture<R> forward(
            String targetServer,
            ForwardRequest<R> request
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

    public CompletableFuture<Boolean> forwardBoolean(
            String targetServer,
            ForwardRequest<Boolean> request,
            DebugSourceImpl source,
            String description
    ) {
        return this.forward(
                targetServer,
                request,
                RequestContext.positiveReply(source, description)
        );
    }

    public <R> CompletableFuture<R> requestProxy(
            ProxyBoundRequest<R> request,
            RequestContext<R> context
    ) {
        return this.observe(
                plugin.getCommunicator().requestProxy(request),
                context,
                "proxy"
        );
    }

    /** Default transport observation for backend-to-proxy RPCs. */
    public <R> CompletableFuture<R> requestProxy(
            ProxyBoundRequest<R> request
    ) {
        return this.requestProxy(
                request,
                RequestContext.anyReply(
                        DebugSourceImpl.RABBITMQ,
                        request.getClass().getSimpleName()
                )
        );
    }

    private <R> CompletableFuture<R> observe(
            CompletionStage<R> stage,
            RequestContext<R> context,
            String destination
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
