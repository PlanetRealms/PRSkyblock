package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class FeedCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public FeedCommand() {
        super("feed");

        this.withPermission("pr.command.feed")
                .withAliases("eat")
                .executesPlayer((sender, args) -> {
                    if (this.cooldownManager.handleActionCooldown(sender, "cmd.feed")) return;

                    final int cooldownMillis = PermissionUtils.getMinAmount(sender, "pr.command.feed.cooldown", 0);
                   this.cooldownManager.addActionCooldown(sender, "cmd.feed", cooldownMillis);

                    sender.setFoodLevel(20);
                    sender.setSaturation(20f);

                    sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_FEED.get()));
                    sounds.get("player-feed").play(sender);
                })
                .then(new EntitySelectorArgument.OnePlayer("player")
                        .withPermission("pr.admin.command.feed")
                        .executes((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);

                            target.setFoodLevel(20);
                            target.setSaturation(20f);

                            target.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_FEED_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName())
                            ));
                            sounds.get("player-feed-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_FEED_SENDER.get(),
                                    Placeholder.parsed("player", target.getName())
                            ));
                            if (sender instanceof Player player)
                                sounds.get("player-feed-sender").play(player);
                        })
                );
    }
}
