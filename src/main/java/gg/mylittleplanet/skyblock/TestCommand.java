package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.commandapi.CommandTree;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME remove (just for testing)
@MLPCommand
public class TestCommand extends CommandTree {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
                    ErrorLog.unexpectedError(DebugSourceImpl.TEST, sender, "Testing unexpected error logging");
                })
                .then(new StringArgument("input")
                        .executesPlayer((sender, args) -> {
                            System.out.println("111");
                            final String arg = args.getUnchecked(0);

                            // Give player1 a tracked item
                            ItemStack original = new ItemStack(Material.DIAMOND_SWORD);
                            INSTANCE.getItemTracker().trackItem(original, sender, arg);

                            // Give both items to players
                            sender.getInventory().addItem(original);
                        })
                );
    }
}
