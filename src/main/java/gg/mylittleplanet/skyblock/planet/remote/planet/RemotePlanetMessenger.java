package gg.mylittleplanet.skyblock.planet.remote.planet;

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
public class RemotePlanetMessenger {
    private final @NotNull MLPSkyblock plugin;

    public RemotePlanetMessenger(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, "BungeeCord");
    }

    public void sendToServer(@NotNull Player player, @NotNull String serverName) {
        final ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Connect");
        out.writeUTF(serverName);
        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }

    public void sendMessageToPlayer(@NotNull Player player, @NotNull Component message) {
        final ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("MessageRaw");
        out.writeUTF(player.getName());
        out.writeUTF(GsonComponentSerializer.gson().serialize(message));
        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }
}
