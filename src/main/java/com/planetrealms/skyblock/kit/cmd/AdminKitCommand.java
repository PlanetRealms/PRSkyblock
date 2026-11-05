package com.planetrealms.skyblock.kit.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.kit.cmd.arg.KitArgument;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.kit.config.KitConfigManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;

@PRCommand
@NotNullByDefault
public class AdminKitCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();
    private final KitConfigManager kitConfigManager = PRSkyblock.INSTANCE.getKitConfigManager();

    public AdminKitCommand() {
        super("adminkit");

        this.withPermission("pr.admin.command.adminkit")
                .thenNested(
                        new LiteralArgument("setcontents"),
                        new KitArgument()
                                .executesPlayer((sender, args) -> {
                                    final KitConfig kit = args.getUnchecked(0);
                                    
                                    final @NotNull ItemStack[] newContents = Arrays.stream(sender.getInventory().getContents())
                                            .filter(itemStack -> itemStack != null && !itemStack.isEmpty())
                                            .toArray(ItemStack[]::new);
                                    kitConfigManager.setKitContents(kit.getId(), newContents);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("resetcooldownall"),
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        new EntitySelectorArgument.OnePlayer("player")
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final var prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    prPlayer.getLastKitUsage().clear();

                                    sender.sendMessage("Cleared all kit cooldowns for " + target.getName());
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("resetcooldown"),
                        // won't work cross server and for offline players
                        // would need to be implemented and so far I thought it wasn't worth it
                        new EntitySelectorArgument.OnePlayer("player"),
                        new KitArgument()
                                .executes((sender, args) -> {
                                    final Player target = args.getUnchecked(0);
                                    final String kitId = args.getRaw(1);
                                    assert kitId != null;
                                    
                                    final var prPlayer = playerManager.getFromCache(target.getUniqueId());
                                    prPlayer.getLastKitUsage().remove(kitId);

                                    sender.sendMessage("Cleared kit cooldown for kit " + kitId + " for " + target.getName());
                                })
                );
    }
}
