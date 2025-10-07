package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class FeedCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public FeedCommand() {
        super("feed");

        this.withPermission("mlp.command.feed")
                .withAliases("eat")
                .executesPlayer((sender, args) -> {
                    // FIXME see if this actually works
                    if (this.cooldownManager.handleActionCooldown(sender, "cmd.feed")) return;

                    final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.feed.cooldown", 0);
                   this.cooldownManager.addActionCooldown(sender, "cmd.feed", cooldownMillis);

                    sender.setFoodLevel(20);
                    sender.setSaturation(20f);

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_FEED.get()));
                    sounds.get("player-feed").play(sender);
                })
                .then(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.feed")
                        .executes((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);

                            target.setFoodLevel(20);
                            target.setSaturation(20f);

                            target.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_FEED_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName())
                            ));
                            sounds.get("player-feed-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_FEED_SENDER.get(),
                                    Placeholder.parsed("player", target.getName())
                            ));
                            if (sender instanceof Player player)
                                sounds.get("player-feed-sender").play(player);
                        })
                );
    }
}
