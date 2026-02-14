package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME remove (just for testing)
@MLPCommand
public class TestCommand extends CommandAPICommand {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
            final var msg = new DeferredMessage(
                    new ObjectId(),
                    sender.getUniqueId(),
                    "This is a test message " + System.currentTimeMillis(),
                    null,
                    new Date(System.currentTimeMillis() + 15_000),
                    "test",
                    Map.of("key1", "value1", "key2", "value2")
            );
            INSTANCE.getPlayerDeferredMessagesManager().addValue(sender.getUniqueId(), msg);
            sender.sendMessage("Added deferred message with ID: " + msg.getObjectId() + " that expires at: " + msg.getExpiresAt());
        });
    }
}
