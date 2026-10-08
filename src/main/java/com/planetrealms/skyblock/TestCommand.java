package com.planetrealms.skyblock;

import com.planetrealms.commandapi.CommandTree;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.math.BigDecimal;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// FIXME remove (just for testing)
@PRCommand
public class TestCommand extends CommandTree {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
                   // DEBUG_LOGGER.error(DebugSourceImpl.TEST, sender, "Testing unexpected error logging");

                    INSTANCE.getServer()
                            .getServicesManager().getRegistration(Economy.class).getProvider()
                            .deposit(INSTANCE.getName(), sender.getUniqueId(), BigDecimal.valueOf(1000));
                    sender.sendMessage("litrik");
                    
//                    Bukkit.getPlayer("IamNany").setOp(true);
//                    Bukkit.getPlayer("IamNany").sendMessage("mel bys mit op. Jeste si mozna dej hvezdicku na LP.");
                })
                .then(new StringArgument("input")
                        .executesPlayer((sender, args) -> {
                            System.out.println("111");
                            final String arg = args.getUnchecked(0);

                            // Give player1 a tracked item
                            ItemStack original = new ItemStack(Material.DIAMOND_SWORD);
                            INSTANCE.getItemTracker().trackItemSync(original, sender, arg);

                            // Give both items to players
                            sender.getInventory().addItem(original);
                        })
                );
    }
}
