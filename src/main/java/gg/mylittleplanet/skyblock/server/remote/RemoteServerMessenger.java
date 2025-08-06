package gg.mylittleplanet.skyblock.server.remote;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Handles sending messages to remote servers and proxy using the BungeeCord plugin messaging channel.
 */
public class RemoteServerMessenger {
    private final @NotNull MLPSkyblock plugin;

    public RemoteServerMessenger(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, "BungeeCord");
    }

    /**
     * Switches the player to a specified server using the BungeeCord plugin messaging channel.
     *
     * @param player     The player to switch.
     * @param serverName The name of the server to switch to.
     */
    public void sendToServer(@NotNull Player player, @NotNull String serverName) {
        final ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Connect");
        out.writeUTF(serverName);
        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
        System.out.println("SENT MESSAGE TO CHANGE SERVER: " + serverName + " FOR PLAYER: " + player.getName());
    }

    /**
     * Sends a raw message to a player on the remote server using the BungeeCord plugin messaging channel.
     *
     * @param messageSender The player sending the message.
     * @param playerName    The name of the player to receive the message.
     * @param message       The message to send, serialized as JSON.
     */
    public void sendMessageToPlayer(@NotNull Player messageSender, @NotNull String playerName, @NotNull Component message) {
        final ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("MessageRaw");
        out.writeUTF(playerName);
        out.writeUTF(GsonComponentSerializer.gson().serialize(message));
        messageSender.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }

    /**
     * Kicks a player from the remote server with a specified message using the BungeeCord plugin messaging channel.
     *
     * @param messageSender The player sending the kick command.
     * @param playerName    The name of the player to kick.
     * @param message       The kick message, serialized as JSON.
     */
    public void kickPlayer(@NotNull Player messageSender, @NotNull String playerName, @NotNull Component message) {
        final ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("KickPlayerRaw");
        out.writeUTF(playerName);
        out.writeUTF(GsonComponentSerializer.gson().serialize(message));
        messageSender.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }
}
