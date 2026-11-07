package com.planetrealms.skyblock.kit.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.kit.cmd.arg.KitArgument;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.player.PlayerRequirementContext;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
@NotNullByDefault
public class KitCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public KitCommand() {
        super("kit");

        this.then(new KitArgument()
                .executesPlayer((sender, args) -> {
                    final KitConfig kitConfig = args.getUnchecked(0);
                    assert kitConfig != null;
                    final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());
                    if (player == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                "Player data not found for player " + sender.getName() + " when executing kit command for kit " + kitConfig.getId()
                        );
                        return;
                    }

                    this.giveKit(player, kitConfig);
                })
        );
    }

    /**
     * Gives the kit items to the player and runs the associated actions.
     *
     * @param prPlayer The player to whom the kit items will be given.
     */
    public void giveKit(PRPlayer prPlayer, KitConfig kitConfig) {
        final Player player = prPlayer.getOnlinePlayer();

        final long lastUsed = prPlayer.getLastKitUsage().getOrDefault(kitConfig.getId(), 0L);
        final long timeLeft = (lastUsed + kitConfig.getCooldownMillis() - System.currentTimeMillis());
        if (timeLeft > 0) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.KIT_ON_COOLDOWN.get(),
                    Placeholder.parsed("time", TimeUtils.formatTime(timeLeft / 1000))
            ));
            sounds.get("kit-on-cooldown").play(player);
        }

        final PlayerRequirementContext requirementContext = new PlayerRequirementContext(prPlayer);
        final List<ActionRequirement> failedRequirements = kitConfig.getRequirements().stream()
                .filter(requirement -> !requirement.isMet(requirementContext))
                .toList();

        if (!failedRequirements.isEmpty()) {
            final PlayerActionContext actionContext = new PlayerActionContext(prPlayer);

            failedRequirements.forEach(requirement -> actionManager.runActionAsync(
                    actionContext,
                    requirement.getParsedNotMetActions(),
                    new HashMap<>(),
                    false
            ));
            return;
        }

        if (!InvUtils.canFit(player.getInventory(), kitConfig.getItems())) {
            player.sendMessage(ColorUtils.color(PRMessages.KIT_TAKE_NOT_ENOUGH_SPACE.get()));
            sounds.get("kit-take-not-enough-space").play(player);
            return;
        }

        PlayerItemDelivery.deliver(prPlayer, Arrays.asList(kitConfig.getItems()));

        // save for cooldown purposes
        prPlayer.getLastKitUsage().put(kitConfig.getId(), System.currentTimeMillis());

        // play actions
        final PlayerActionContext actionContext = new PlayerActionContext(prPlayer);
        INSTANCE.getCustomActionManager().runActionAsync(
                actionContext,
                kitConfig.getActions(),
                new HashMap<>(),
                false
        );
    }
}
