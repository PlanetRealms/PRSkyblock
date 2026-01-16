package gg.mylittleplanet.skyblock.actions;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import gg.mylittleplanet.skyblock.actions.impl.defaults.BroadcastAction;
import gg.mylittleplanet.skyblock.actions.impl.defaults.MessageAction;
import gg.mylittleplanet.skyblock.actions.impl.defaults.SoundAction;
import gg.mylittleplanet.skyblock.actions.impl.planet.PlanetBankModifyAction;
import gg.mylittleplanet.skyblock.actions.impl.player.*;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CustomActionManager extends DataMapManager<String, CustomAction<? extends ActionContext>> {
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
                Map.entry("OPEN_GUI", new OpenGUIAction()),
                Map.entry("PLAYER_COMMAND", new PlayerCommandAction()),
                Map.entry("OPEN_LEADERBOARD", new OpenLeaderboardAction())
        )));
    }

    @SuppressWarnings("unchecked")
    public <T extends ActionContext> void runAction(@NotNull T actionContext,
                                                    @NotNull List<@NotNull String> actions,
                                                    @NotNull Map<@NotNull String, @NotNull String> runTimePlaceholders) {
        // only support sync actions for now
        if (!Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.CUSTOM_ACTION,
                    "CustomActionManager#runAction called async, scheduling sync task instead"
            );
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> this.runAction(actionContext, actions, runTimePlaceholders)));
            return;
        }

        actionContext.addPlaceholders(runTimePlaceholders);
        for (String actionString : actions) {
            actionString = this.parseRandomPlaceholders(actionString); // parse random placeholders before anything else
            final boolean noArgAction = !actionString.contains(":");
            final String actionId = noArgAction
                    ? actionString
                    : actionString.substring(0, actionString.indexOf(":"));

            final CustomAction<?> action = this.get(actionId);
            if (action == null) {
                DEBUG_LOGGER.warn(DebugSourceImpl.CUSTOM_ACTION, "Unknown action id: " + actionId);
                return;
            }

            if (!action.getContextClass().isAssignableFrom(actionContext.getClass())) {
                DEBUG_LOGGER.warn(DebugSourceImpl.CUSTOM_ACTION, "Invalid context for action: " + actionId);
                return;
            }

            final String[] args = noArgAction
                    ? new String[0]
                    : actionString.substring(actionString.indexOf(":") + 1).split(":");
            this.parsePlaceholders(args, runTimePlaceholders);

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.CUSTOM_ACTION,
                    "Running action: " + actionId + " with args: " + String.join(", ", args)
                            + " for context: " + actionContext + " and placeholders: " + runTimePlaceholders
            );
            ((CustomAction<T>) action).runAction(actionContext, args, runTimePlaceholders);
        }
    }

    private void parsePlaceholders(String[] args, Map<String, String> runTimePlaceholders) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            for (Map.Entry<String, String> entry : runTimePlaceholders.entrySet()) {
                arg = arg.replace(entry.getKey(), entry.getValue());
            }

            args[i] = arg;
        }
    }

    // this could also be replaced by a PAPI extension, but then we would need to handle PAPI in all actions...
    private String parseRandomPlaceholders(String arg) {
        final String[] availableSplits = StringUtils.substringsBetween(arg, "<random:", ">");
        if (availableSplits != null) {
            for (String random : availableSplits) {
                final String[] split = random.split("-");

                if (split.length != 2) continue;

                final int min = Integer.parseInt(split[0]);
                final int max = Integer.parseInt(split[1]);

                arg = arg.replace("<random:" + random + ">", Integer.toString(ThreadLocalRandom.current().nextInt(min, max)));
            }
        }

        return arg;
    }
}
