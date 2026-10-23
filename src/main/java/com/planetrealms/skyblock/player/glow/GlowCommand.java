package com.planetrealms.skyblock.player.glow;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Admin-facing command for GUI integrations and other command-based rewards.
 */
@PRCommand
public class GlowCommand extends PaperUsageCommandTree {

    public GlowCommand() {
        super("glow");

        this.withPermission("pr.admin.command.glow")
                .thenNestedWithUsage(
                        new LiteralArgument("set"),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new GlowArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String glowId = args.getUnchecked(1);
                                    final PRPlayer data = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                                    if (data == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }

                                    if (!INSTANCE.getPlayerGlowManager().ownsGlow(target, glowId)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + target.getName()
                                                + " has not unlocked " + glowId + " (pr.glow." + glowId + ")."));
                                        return;
                                    }

                                    INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, ctx -> {
                                        if (!target.isOnline() || INSTANCE.getPlayerManager().getFromCache(target.getUniqueId()) != data)
                                            return;

                                        INSTANCE.getPlayerGlowManager().setGlow(data, glowId);
                                        sender.sendMessage(ColorUtils.color("<green>Set " + target.getName() + "'s glow to " + glowId + "."));
                                    }));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("clear"),
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final PRPlayer data = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                                    if (data == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }

                                    INSTANCE.getPlayerGlowManager().setGlow(data, null);
                                    sender.sendMessage(ColorUtils.color("<green>Cleared " + target.getName() + "'s glow."));
                                })
                );
    }
}
