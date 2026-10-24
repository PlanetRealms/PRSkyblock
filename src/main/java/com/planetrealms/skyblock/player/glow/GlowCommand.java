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
 * A color and a visibility animation are configured independently.
 * The existing /glow set command continues to select only the color.
 */
@PRCommand
public class GlowCommand extends PaperUsageCommandTree {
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
                                    final PRPlayer data = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                                    if (data == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    if (!INSTANCE.getPlayerGlowManager().ownsGlowColor(target, colorId)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + target.getName()
                                                + " has not unlocked color " + colorId + " (pr.glow." + colorId + ")."));
                                        return;
                                    }

                                    INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, ctx -> {
                                        if (!target.isOnline() || INSTANCE.getPlayerManager().getFromCache(target.getUniqueId()) != data)
                                            return;
                                        if (!INSTANCE.getPlayerGlowManager().ownsGlowColor(target, colorId))
                                            return;
                                        INSTANCE.getPlayerGlowManager().setGlowColor(data, colorId);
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
                                    final PRPlayer data = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                                    if (data == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    if (!INSTANCE.getPlayerGlowManager().ownsGlowAnimation(target, animationId)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + target.getName()
                                                + " has not unlocked animation " + animationId
                                                + " (pr.glow.animation." + animationId + ")."));
                                        return;
                                    }

                                    INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, ctx -> {
                                        if (!target.isOnline() || INSTANCE.getPlayerManager().getFromCache(target.getUniqueId()) != data)
                                            return;
                                        if (!INSTANCE.getPlayerGlowManager().ownsGlowAnimation(target, animationId))
                                            return;
                                        INSTANCE.getPlayerGlowManager().setGlowAnimation(data, animationId);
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
                                    final PRPlayer data = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                                    if (data == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player data is not loaded."));
                                        return;
                                    }
                                    INSTANCE.getPlayerGlowManager().setGlowAnimation(data, null);
                                    sender.sendMessage(ColorUtils.color("<green>Reset " + target.getName() + "'s glow animation to steady."));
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
                                    INSTANCE.getPlayerGlowManager().clearGlow(data);
                                    sender.sendMessage(ColorUtils.color("<green>Cleared " + target.getName() + "'s glow."));
                                })
                );
    }
}
