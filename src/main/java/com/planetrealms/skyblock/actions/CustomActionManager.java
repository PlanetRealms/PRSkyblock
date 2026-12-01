package com.planetrealms.skyblock.actions;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.context.ActionContext;
import com.planetrealms.skyblock.actions.impl.defaults.BroadcastAction;
import com.planetrealms.skyblock.actions.impl.defaults.MessageAction;
import com.planetrealms.skyblock.actions.impl.defaults.SoundAction;
import com.planetrealms.skyblock.actions.impl.planet.PlanetBankModifyAction;
import com.planetrealms.skyblock.actions.impl.player.*;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Registry and executor for custom actions.
 *
 * <p>Non-async-safe actions run on the main thread, in list order, before
 * any async-safe actions are submitted. Async-safe actions may run
 * concurrently; their completion order is not guaranteed.
 */
@NotNullByDefault
public class CustomActionManager
        extends DataMapManager<String, CustomAction<? extends ActionContext>> {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public CustomActionManager() {
        super(new HashMap<>(Map.ofEntries(
                Map.entry("COMMAND", new CommandAction()),
                Map.entry("SOUND", new SoundAction()),
                Map.entry("MESSAGE", new MessageAction()),
                Map.entry("PLAYER_ATTRIBUTE", new PlayerAttributeAction()),
                Map.entry("REPAIR_ARMOR_PIECE", new RepairArmorPieceAction()),
                Map.entry("BROADCAST", new BroadcastAction()),
                Map.entry("PLANET_BANK_MODIFY", new PlanetBankModifyAction()),
                Map.entry("CLOSE_INVENTORY", new CloseInventoryAction()),
                Map.entry("PLAYER_COMMAND", new PlayerCommandAction()),
                Map.entry("GIVE_ITEM", new GiveItemAction())
        )));
    }

    /**
     * Validates and runs the configured actions.
     *
     * <p>If called on the main thread, non-async-safe actions are invoked
     * inline before this method returns. If called off-thread, dispatch of
     * the entire list is scheduled on the main thread instead. Set
     * {@code requireImmediateMainThread} when the caller depends on inline
     * execution, such as cancelling a synchronous Bukkit event.
     *
     * <p>The returned future completes after every action's returned future
     * completes. Never block on it from the main thread.
     *
     * @throws IllegalStateException if immediate main-thread execution was
     *                               required but the caller is off-thread
     */
    public <T extends ActionContext> CompletableFuture<Boolean> runActionAsync(
            T actionContext,
            List<String> actions,
            Map<String, String> runTimePlaceholders,
            boolean requireImmediateMainThread
    ) {
        if (requireImmediateMainThread && !Bukkit.isPrimaryThread()) {
            throw new IllegalStateException(
                    "Immediate main-thread action execution was requested "
                            + "from an asynchronous thread"
            );
        }
        
        HashMap<String, String> placeholders = new HashMap<>(runTimePlaceholders);

        if (!Bukkit.isPrimaryThread()) {
            CompletableFuture<Boolean> result = new CompletableFuture<>();

            try {
                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ignored -> {
                    try {
                        this.runActionsOnMainThread(
                                actionContext,
                                actions,
                                placeholders
                        ).whenComplete((success, error) -> {
                            if (error != null) {
                                result.completeExceptionally(error);
                            } else {
                                result.complete(success);
                            }
                        });
                    } catch (Throwable error) {
                        result.completeExceptionally(error);
                    }
                }));
            } catch (Throwable error) {
                result.completeExceptionally(error);
            }

            return result;
        }

        return this.runActionsOnMainThread(
                actionContext,
                actions,
                placeholders
        );
    }

    private <T extends ActionContext> CompletableFuture<Boolean> runActionsOnMainThread(
            T actionContext,
            List<String> actions,
            HashMap<String, String> runTimePlaceholders
    ) {
        if (!this.validateActions(actionContext, actions))
            return CompletableFuture.completedFuture(false);

        actionContext.addPlaceholders(runTimePlaceholders);
        Map<String, String> resolvedPlaceholders = Collections.unmodifiableMap(runTimePlaceholders);
        List<CompletableFuture<Boolean>> results = new ArrayList<>(actions.size());

        for (String originalActionString : actions) {
            final String actionString;
            try {
                actionString = this.parseRandomPlaceholders(
                        originalActionString
                );
            } catch (IllegalArgumentException error) {
                return CompletableFuture.failedFuture(error);
            }

            int separator = actionString.indexOf(':');
            String actionId = separator < 0
                    ? actionString
                    : actionString.substring(0, separator);
            String[] args = separator < 0
                    ? new String[0]
                    : actionString.substring(separator + 1).split(":", -1);

            CustomAction<?> action = this.get(actionId);

            if (action.isAsyncSafe()) {
                CompletableFuture<Boolean> asyncResult = new CompletableFuture<>();
                results.add(asyncResult);

                try {
                    this.taskScheduler.schedule(
                            Tasks.async(INSTANCE, ignored -> {
                                try {
                                    this.runAction(
                                                    action,
                                                    actionId,
                                                    args,
                                                    actionContext,
                                                    resolvedPlaceholders
                                            )
                                            .whenComplete((success, error) -> {
                                                if (error != null) {
                                                    asyncResult.completeExceptionally(error);
                                                } else {
                                                    asyncResult.complete(success);
                                                }
                                            });
                                } catch (Throwable error) {
                                    asyncResult.completeExceptionally(error);
                                }
                            })
                    );
                } catch (Throwable error) {
                    asyncResult.completeExceptionally(error);
                }
            } else {
                // Already on the main thread: invoke immediately, without
                // waiting for the action's returned future to complete.
                try {
                    results.add(this.runAction(
                            action,
                            actionId,
                            args,
                            actionContext,
                            resolvedPlaceholders
                    ));
                } catch (Throwable error) {
                    results.add(CompletableFuture.failedFuture(error));
                }
            }
        }

        return CompletableFuture
                .allOf(results.toArray(new CompletableFuture<?>[0]))
                .thenApply(ignored ->
                        results.stream().allMatch(CompletableFuture::join)
                );
    }

    /**
     * Checks all action IDs, context types and ordering before execution.
     * Non-async-safe actions must precede async-safe actions.
     */
    private boolean validateActions(
            ActionContext actionContext,
            List<String> actions
    ) {
        boolean foundAsyncAction = false;

        for (String actionString : actions) {
            int separator = actionString.indexOf(':');
            String actionId = separator < 0
                    ? actionString
                    : actionString.substring(0, separator);

            CustomAction<?> action = this.get(actionId);
            if (action == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CUSTOM_ACTION,
                        "Unknown action id: " + actionId
                );
                return false;
            }

            if (!action.getContextClass().isAssignableFrom(actionContext.getClass())) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CUSTOM_ACTION,
                        "Invalid context for action: " + actionId
                );
                return false;
            }

            if (action.isAsyncSafe()) {
                foundAsyncAction = true;
            } else if (foundAsyncAction) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CUSTOM_ACTION,
                        "Main thread action found after async action: "
                                + actionId
                );
                return false;
            }
        }

        return true;
    }

    private <T extends ActionContext> CompletableFuture<Boolean> runAction(
            CustomAction<?> action,
            String actionId,
            String[] args,
            T actionContext,
            Map<String, String> runTimePlaceholders
    ) {
        this.parsePlaceholders(args, runTimePlaceholders);

        DEBUG_LOGGER.debug(
                DebugSourceImpl.CUSTOM_ACTION,
                "Running action: " + actionId
                        + " with args: " + String.join(", ", args)
                        + " for context: " + actionContext
                        + " and placeholders: " + runTimePlaceholders
        );

        // The context type was checked by validateActions().
        //noinspection unchecked
        return ((CustomAction<T>) action).runAction(
                actionContext,
                args,
                runTimePlaceholders
        );
    }

    private void parsePlaceholders(
            String[] args,
            Map<String, String> runTimePlaceholders
    ) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            for (var entry : runTimePlaceholders.entrySet())
                arg = arg.replace(entry.getKey(), entry.getValue());

            args[i] = arg;
        }
    }

    private String parseRandomPlaceholders(String arg) {
        String[] availableSplits = StringUtils.substringsBetween(arg, "<random:", ">");

        if (availableSplits == null) return arg;

        for (String random : availableSplits) {
            String[] bounds = random.split("-", -1);
            if (bounds.length != 2) {
                throw new IllegalArgumentException(
                        "Invalid random placeholder: <random:" + random + ">"
                );
            }

            final int min;
            final int max;
            try {
                min = Integer.parseInt(bounds[0]);
                max = Integer.parseInt(bounds[1]);
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException(
                        "Invalid random placeholder: <random:" + random + ">",
                        error
                );
            }

            if (min >= max) {
                throw new IllegalArgumentException(
                        "Random placeholder requires min < max: <random:" + random + ">"
                );
            }

            arg = arg.replace(
                    "<random:" + random + ">",
                    Integer.toString(ThreadLocalRandom.current().nextInt(min, max))
            );
        }

        return arg;
    }
}
