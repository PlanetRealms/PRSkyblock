package gg.mylittleplanet.skyblock.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.stream.IntStream;

public class TickLoadDistributor {
    private final Logger logger;
    private final Map<Integer, AtomicInteger> tickLoads = new ConcurrentHashMap<>();
    private long totalTasksRegistered = 0;

    public TickLoadDistributor(@NotNull MLPSkyblock skyblock) {
        this.logger = skyblock.getLogger();

        skyblock.getTaskScheduler().schedule(
                Tasks.timerAsync(skyblock, 100L, 30000L, ctx ->
                        this.logLoadDistribution()
                )
        );
    }

    /**
     * Finds the least loaded tick within the specified range, considering the intensity of the new task.
     *
     * @param minTick   Minimum tick offset (inclusive)
     * @param maxTick   Maximum tick offset (inclusive)
     * @param intensity Intensity of the task to be scheduled
     * @return The tick with the lowest projected load, or minTick if range is invalid
     */
    public int getBestTick(@Range(from = 0, to = Integer.MAX_VALUE) int minTick,
                           @Range(from = 1, to = Integer.MAX_VALUE) int maxTick,
                           @Range(from = 1, to = 10) int intensity) {
        if (minTick > maxTick) {
            logger.warning("Invalid tick range: " + minTick + " to " + maxTick);
            return minTick;
        }

        final int bestTick = IntStream.rangeClosed(minTick, maxTick)
                .boxed()
                .min((tick1, tick2) -> {
                    int projectedLoad1 = getTickLoad(tick1) + intensity;
                    int projectedLoad2 = getTickLoad(tick2) + intensity;

                    // If projected loads are equal, prefer earlier tick for predictability
                    if (projectedLoad1 == projectedLoad2)
                        return Integer.compare(tick1, tick2);

                    return Integer.compare(projectedLoad1, projectedLoad2);
                })
                .orElse(minTick);

        logger.fine(
                "Best tick in range [" + minTick + "-" + maxTick +
                        "]: " + bestTick + " (load: " + getTickLoad(bestTick) + ")"
        );

        return bestTick;
    }

    /**
     * Register a task with performance intensity weighting
     * Call this when you schedule a task
     *
     * @param tick      The tick the task is scheduled on
     * @param intensity Performance intensity (1=light, 5=heavy, 10=very heavy)
     */
    public void registerTask(int tick, @Range(from = 1, to = 10) int intensity) {
        tickLoads.computeIfAbsent(tick, k -> new AtomicInteger(0))
                .addAndGet(intensity);
        totalTasksRegistered++;

        logger.fine("Registered task on tick " + tick +
                " with intensity " + intensity + " (total load: " + getTickLoad(tick) + ")");
    }

    /**
     * Unregister a task when it's cancelled
     *
     * @param tick      The tick the task was scheduled on
     * @param intensity The intensity that was used when registering
     */
    public void unregisterTask(int tick, @Range(from = 1, to = 10) int intensity) {
        final AtomicInteger load = tickLoads.get(tick);
        if (load != null && load.get() >= intensity) {
            load.addAndGet(-intensity);
            logger.fine("Unregistered task from tick " + tick +
                    " with intensity " + intensity + " (remaining load: " + this.getTickLoad(tick) + ")");
        } else {
            logger.warning("Attempted to unregister task with intensity " +
                    intensity + " from tick " + tick + " but load was only " +
                    (load != null ? load.get() : 0));
        }
    }

    /**
     * Gets the current load for a specific tick
     */
    public int getTickLoad(int tick) {
        return tickLoads.getOrDefault(tick, new AtomicInteger(0)).get();
    }

    /**
     * Gets the tick with maximum load in a range
     */
    public int getMaxLoadedTick(int minTick, int maxTick) {
        return IntStream.rangeClosed(minTick, maxTick)
                .boxed()
                .max((tick1, tick2) -> Integer.compare(this.getTickLoad(tick1), this.getTickLoad(tick2)))
                .orElse(minTick);
    }

    /**
     * Gets average load across a tick range
     */
    public double getAverageLoad(int minTick, int maxTick) {
        if (minTick > maxTick) return 0.0;

        double totalLoad = IntStream.rangeClosed(minTick, maxTick)
                .mapToDouble(this::getTickLoad)
                .sum();

        return totalLoad / (maxTick - minTick + 1);
    }

    /**
     * Manual logging trigger
     */
    public void logLoadDistribution() {
        if (tickLoads.isEmpty()) {
            logger.info("=== Tick Load Distribution === No active tasks");
            return;
        }

        final int minTick = tickLoads.keySet().stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(0);
        final int maxTick = tickLoads.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        logger.info("=== Tick Load Distribution ===");
        logger.info("Total tasks registered: " + totalTasksRegistered);
        logger.info("Active tick range: " + minTick + " to " + maxTick);
        logger.info("Average load: " + String.format("%.2f", this.getAverageLoad(minTick, maxTick)));

        // Log top 10 heaviest ticks
        logger.info("Heaviest loaded ticks:");
        tickLoads.entrySet().stream()
                .filter(entry -> entry.getValue().get() > 0)
                .sorted((e1, e2) -> Integer.compare(e2.getValue().get(), e1.getValue().get()))
                .limit(10)
                .forEach(entry -> logger.info(
                        "  Tick " + entry.getKey() + ": " + entry.getValue().get() + " load"));

        // Check for potential issues
        final double avgLoad = this.getAverageLoad(minTick, maxTick);
        for (int tick = minTick; tick <= maxTick; tick++) {
            int load = this.getTickLoad(tick);
            if (load > avgLoad * 2.0) {
                logger.warning(
                        "⚠ Tick " + tick + " is heavily loaded (" +
                                load + " vs avg " + String.format("%.1f", avgLoad) + ")"
                );
            }
        }

    }

    /**
     * Gets load distribution summary for a range
     */
    public @NotNull String getLoadSummary(int minTick, int maxTick) {
        if (minTick > maxTick) return "Invalid range";

        final double avgLoad = this.getAverageLoad(minTick, maxTick);
        final int maxLoad = this.getTickLoad(getMaxLoadedTick(minTick, maxTick));
        final int minLoad = IntStream.rangeClosed(minTick, maxTick)
                .map(this::getTickLoad)
                .min().orElse(0);

        return String.format("Range [%d-%d]: avg=%.1f, min=%d, max=%d",
                minTick, maxTick, avgLoad, minLoad, maxLoad);
    }

    /**
     * Reset all tracking (useful for testing or clean restart)
     */
    public void reset() {
        tickLoads.clear();
        totalTasksRegistered = 0;
        logger.info("Tick load distributor reset");
    }
}