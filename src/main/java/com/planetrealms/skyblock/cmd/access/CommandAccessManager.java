package com.planetrealms.skyblock.cmd.access;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.PRSkyblock;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@NotNullByDefault
public class CommandAccessManager extends SavingDataMapManager<String, Map<ProtocolServerType, CommandServerAccess>> {

    private final PRSkyblock plugin;

    public CommandAccessManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "cmd/command_access.json"),
                new TypeToken<Map<String, Map<ProtocolServerType, CommandServerAccess>>>() {}.getType(),
                true
        );
        this.plugin = plugin;
    }

    public boolean check(Player player, String command) {
        final Map<ProtocolServerType, CommandServerAccess> serverRules = this.getOrThrow(command,
                () -> new IllegalArgumentException("Missing command access configuration: " + command));

        final ProtocolServerType serverType = this.plugin.getServerType();
        final CommandServerAccess access = serverRules.get(serverType);
        if (access == null)
            throw new IllegalStateException("Missing command access rule for " + command + " on " + serverType);

        if (access.allowed() && (access.permission() == null || access.permission().isBlank()
                || player.hasPermission(access.permission())))
            return true;

        if (access.message() != null && !access.message().isBlank()) {
            final String allowedTypes = Arrays.stream(ProtocolServerType.values())
                    .filter(type -> serverRules.containsKey(type) && serverRules.get(type).allowed())
                    .map(ProtocolServerType::name)
                    .collect(Collectors.joining(", "));

            player.sendMessage(ColorUtils.color(
                    access.message(),
                    Placeholder.unparsed("allowed_server_types", allowedTypes),
                    Placeholder.unparsed("server_type", serverType.name()),
                    Placeholder.unparsed("command", command)
            ));
        }

        if (access.sound() != null)
            access.sound().play(player);

        return false;
    }
}
