package com.planetrealms.skyblock.player.chat.filter.ai;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.LongAdder;

/**
 * Runtime statistics for one PRSkyblock instance.
 */
public final class AiChatFilterStatistics {
    private final LongAdder aiRequests = new LongAdder();
    private final LongAdder completedRequests = new LongAdder();
    private final LongAdder localMatches = new LongAdder();
    private final LongAdder aiViolations = new LongAdder();
    private final LongAdder apiErrors = new LongAdder();
    private final LongAdder inputTokens = new LongAdder();
    private final LongAdder cachedInputTokens = new LongAdder();
    private final LongAdder outputTokens = new LongAdder();
    private final LongAdder totalLatencyMillis = new LongAdder();

    void recordRequest() {
        this.aiRequests.increment();
    }

    void recordLocalMatch() {
        this.localMatches.increment();
    }

    void recordResponse(
            final long latencyMillis,
            final long inputTokens,
            final long cachedInputTokens,
            final long outputTokens,
            final boolean violation
    ) {
        this.completedRequests.increment();
        this.totalLatencyMillis.add(latencyMillis);
        this.inputTokens.add(inputTokens);
        this.cachedInputTokens.add(cachedInputTokens);
        this.outputTokens.add(outputTokens);

        if (violation)
            this.aiViolations.increment();
    }

    void recordApiError() {
        this.apiErrors.increment();
    }

    public @NotNull Snapshot snapshot() {
        final long completed = this.completedRequests.sum();
        final long latency = this.totalLatencyMillis.sum();

        return new Snapshot(
                this.aiRequests.sum(),
                completed,
                this.localMatches.sum(),
                this.aiViolations.sum(),
                this.apiErrors.sum(),
                this.inputTokens.sum(),
                this.cachedInputTokens.sum(),
                this.outputTokens.sum(),
                latency,
                completed == 0 ? 0 : latency / completed
        );
    }

    public record Snapshot(
            long aiRequests,
            long completedRequests,
            long localMatches,
            long aiViolations,
            long apiErrors,
            long inputTokens,
            long cachedInputTokens,
            long outputTokens,
            long totalLatencyMillis,
            long averageLatencyMillis
    ) {
    }
}
