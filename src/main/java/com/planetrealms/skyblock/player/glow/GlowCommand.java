package com.planetrealms.skyblock.player.glow;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * A color and a visibility animation are configured independently.
 * The existing /glow set command continues to select only the color.
 */
@PRCommand
public class GlowCommand extends PaperUsageCommandTree {
    private final PlayerGlowManager glowManager = INSTANCE.getPlayerGlowManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    
    public GlowCommand() {
        super("glow");

        this.withPermission("pr.admin.command.glow")
                .thenNestedWithUsage(
                        new LiteralArgument("set"),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new GlowColorArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String colorId = args.getUnchecked(1);
                                    final PRPlayer prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    if (prPlayer == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    if (!glowManager.ownsGlowColor(target, colorId)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + target.getName()
                                                + " has not unlocked color " + colorId + " (pr.glow." + colorId + ")."));
                                        return;
                                    }

                                    taskScheduler.schedule(Tasks.later(INSTANCE, 1L, ctx -> {
                                        if (!target.isOnline() || playerManager.getFromCache(target.getUniqueId()) != prPlayer)
                                            return;
                                        if (!glowManager.ownsGlowColor(target, colorId))
                                            return;
                                        glowManager.setGlowColor(prPlayer, colorId);
                                        sender.sendMessage(ColorUtils.color("<green>Set " + target.getName() + "'s glow color to " + colorId + "."));
                                    }));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("animation"),
                        new LiteralArgument("set"),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new GlowAnimationArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String animationId = args.getUnchecked(1);
                                    final PRPlayer prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    if (prPlayer == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    if (!glowManager.ownsGlowAnimation(target, animationId)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + target.getName()
                                                + " has not unlocked animation " + animationId
                                                + " (pr.glow.animation." + animationId + ")."));
                                        return;
                                    }

                                    taskScheduler.schedule(Tasks.later(INSTANCE, 1L, ctx -> {
                                        if (!target.isOnline() || playerManager.getFromCache(target.getUniqueId()) != prPlayer)
                                            return;
                                        if (!glowManager.ownsGlowAnimation(target, animationId))
                                            return;
                                        glowManager.setGlowAnimation(prPlayer, animationId);
                                        sender.sendMessage(ColorUtils.color("<green>Set " + target.getName() + "'s glow animation to " + animationId + "."));
                                    }));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("animation"),
                        new LiteralArgument("clear"),
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final PRPlayer prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    if (prPlayer == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    glowManager.setGlowAnimation(prPlayer, null);
                                    sender.sendMessage(ColorUtils.color("<green>Reset " + target.getName() + "'s glow animation to steady."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("clear"),
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final PRPlayer prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    if (prPlayer == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    glowManager.clearGlow(prPlayer);
                                    sender.sendMessage(ColorUtils.color("<green>Cleared " + target.getName() + "'s glow."));
                                })
                );
    }
}
