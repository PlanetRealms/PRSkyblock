package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.protocol.ai.chat.ProtocolAiChatUsageData;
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

    public @NotNull ProtocolAiChatUsageData getUsageData(final int learnedFilterCount) {
        return new ProtocolAiChatUsageData(
                this.aiRequests.sum(),
                this.completedRequests.sum(),
                this.localMatches.sum(),
                this.aiViolations.sum(),
                this.apiErrors.sum(),
                this.inputTokens.sum(),
                this.cachedInputTokens.sum(),
                this.outputTokens.sum(),
                this.totalLatencyMillis.sum(),
                learnedFilterCount
        );
    }
}
