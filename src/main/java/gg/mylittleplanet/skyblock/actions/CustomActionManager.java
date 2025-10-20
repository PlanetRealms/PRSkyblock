package gg.mylittleplanet.skyblock.actions;

import gg.mylittleplanet.commons.data.DataMapManager;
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
import java.util.logging.Logger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CustomActionManager extends DataMapManager<String, CustomAction<? extends ActionContext>> {
    private final Logger logger = INSTANCE.getLogger();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public CustomActionManager() {
        super(new HashMap<>(Map.of(
                "COMMAND", new CommandAction(),
                "SOUND", new SoundAction(),
                "MESSAGE", new MessageAction(),
                "PLAYER_ATTRIBUTE", new PlayerAttributeAction(),
                "REPAIR_ARMOR_PIECE", new RepairArmorPieceAction(),
                "BROADCAST", new BroadcastAction(),
                "PLANET_BANK_MODIFY", new PlanetBankModifyAction(),
                "CLOSE_INVENTORY", new CloseInventoryAction(),
                "OPEN_GUI", new OpenGUIAction()
        )));
    }

    @SuppressWarnings("unchecked")
    public <T extends ActionContext> void runAction(@NotNull T actionContext,
                                                    @NotNull List<@NotNull String> actions,
                                                    @NotNull Map<@NotNull String, @NotNull String> runTimePlaceholders) {
        // only support sync actions for now
        if (!Bukkit.isPrimaryThread()) {
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> this.runAction(actionContext, actions, runTimePlaceholders)));
            return;
        }

        actionContext.addPlaceholders(runTimePlaceholders);
        for (String actionString : actions) {
            final boolean noArgAction = !actionString.contains(":");
            final String actionId = noArgAction
                    ? actionString
                    : actionString.substring(0, actionString.indexOf(":"));

            final CustomAction<?> action = this.get(actionId);
            if (action == null) {
                logger.warning("Unknown action id: " + actionId);
                return;
            }

            if (!action.getContextClass().isAssignableFrom(actionContext.getClass())) {
                logger.warning("Invalid context for action: " + actionId);
                return;
            }

            final String[] args = noArgAction
                    ? new String[0]
                    : actionString.substring(actionString.indexOf(":") + 1).split(":");
            this.parsePlaceholders(args, runTimePlaceholders);
            this.parseRandomPlaceholders(args);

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
    private void parseRandomPlaceholders(String[] args) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            String[] availableSplits = StringUtils.substringsBetween(arg, "<random:", ">");
            if (availableSplits != null) {
                for (String random : availableSplits) {
                    final String[] split = random.split("-");

                    if (split.length != 2) continue;

                    final int min = Integer.parseInt(split[0]);
                    final int max = Integer.parseInt(split[1]);

                    arg = arg.replace("<random:" + random + ">", Integer.toString(ThreadLocalRandom.current().nextInt(min, max)));
                }
            }

            args[i] = arg;
        }
    }
}
