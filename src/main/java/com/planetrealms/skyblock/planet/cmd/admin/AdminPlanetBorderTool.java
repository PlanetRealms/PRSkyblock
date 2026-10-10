
package com.planetrealms.skyblock.planet.cmd.admin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.PastesDevUtil;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AdminPlanetBorderTool implements Listener {
    private static final String PERMISSION = "pr.admin.command.adminplanet";
    private static final int TARGET_DISTANCE = 10;
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Map<UUID, Session> sessions = new HashMap<>();
    private final Set<UUID> enabledPlayers = new HashSet<>();

    public void toggle(@NotNull Player player) {
        final UUID playerId = player.getUniqueId();

        if (this.enabledPlayers.remove(playerId)) {
            this.message(player, "<yellow>Border tool disabled. Your selections were preserved.");
            return;
        }

        final Session session = this.sessions.get(playerId);

        if (session != null && !session.world.getUID().equals(player.getWorld().getUID())) {
            if (!session.blocks.isEmpty()) {
                this.message(player, "<red>You have selected blocks in another world. Use clearall first.");
                return;
            }

            this.sessions.remove(playerId);
        }

        this.sessions.computeIfAbsent(
                playerId,
                _ -> new Session(player.getWorld())
        );

        this.enabledPlayers.add(playerId);
        this.message(player, "<green>Border tool enabled! Left or right-click blocks to mark them.");
    }

    public void clear(@NotNull Player player) {
        final Session session = this.getSession(player);
        if (session == null) return;

        final Block target = player.getTargetBlockExact(TARGET_DISTANCE);
        if (target == null) {
            this.message(player, "<red>Look at a marked block first.");
            return;
        }

        final BlockPosition position = new BlockPosition(target.getX(), target.getZ());
        final BlockState original = session.blocks.remove(position);

        if (original == null) {
            this.message(player, "<red>This column is not marked.");
            return;
        }

        original.update(true, false);
        this.message(player, "<green>Border block removed. <gray>Remaining: <white>" + session.blocks.size());
    }

    public void clearAll(@NotNull Player player) {
        final Session session = this.sessions.get(player.getUniqueId());

        if (session == null || session.blocks.isEmpty()) {
            this.message(player, "<red>You have no selected border blocks.");
            return;
        }

        final int count = session.blocks.size();
        this.restoreAll(session);

        this.message(player, "<green>Restored all <white>" + count + " <green>border blocks.");
    }

    public void verify(@NotNull Player player) {
        final Session session = this.getSession(player);
        if (session == null) return;

        if (session.blocks.isEmpty()) {
            this.message(player, "<red>You have no border blocks to verify.");
            return;
        }

        final List<PlanetBorder.BlockPosition> positions = session.blocks.keySet().stream()
                .map(position -> new PlanetBorder.BlockPosition(position.x(), position.z()))
                .toList();

        try {
            PlanetBorder.verify(positions);

            this.message(
                    player,
                    "<green>Border verification successful!"
                            + " <gray>All <white>" + positions.size()
                            + " <gray>blocks form a complete, enclosed border with no escape."
            );
        } catch (IllegalArgumentException e) {
            this.message(
                    player,
                    "<red>Border verification failed! <gray>" + e.getMessage()
            );
        }
    }

    public void export(@NotNull Player player) {
        final Session session = this.getSession(player);
        if (session == null) return;

        if (session.blocks.isEmpty()) {
            this.message(player, "<red>You have no border blocks to export.");
            return;
        }

        final JsonArray blocks = new JsonArray();

        for (final BlockPosition position : session.blocks.keySet()) {
            final JsonArray pair = new JsonArray();
            pair.add(position.x());
            pair.add(position.z());
            blocks.add(pair);
        }

        final JsonObject border = new JsonObject();
        border.add("blocks", blocks);

        final String json = GSON.toJson(border);
        final int count = session.blocks.size();

        this.message(player, "<yellow>Uploading <white>" + count + " <yellow>border positions...");

        PastesDevUtil.uploadAsync(json, "application/json")
                .whenComplete((url, error) ->
                        Bukkit.getScheduler().runTask(INSTANCE, () -> {
                            if (error != null) {
                                INSTANCE.getLogger().log(
                                        Level.WARNING,
                                        "Failed to export planet border",
                                        error
                                );

                                if (player.isOnline())
                                    this.message(player, "<red>Failed to upload border to pastes.dev.");
                                return;
                            }

                            if (!player.isOnline()) return;

                            player.sendMessage(
                                    ColorUtils.color("<green>Border exported! <gray>(" + count + " blocks)")
                            );

                            player.sendMessage(
                                    ColorUtils.color("<gray>Paste: ")
                                            .append(Component.text(url)
                                                    .clickEvent(ClickEvent.openUrl(url)))
                            );
                        })
                );
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onInteract(@NotNull PlayerInteractEvent event) {
        final Player player = event.getPlayer();

        if (!this.enabledPlayers.contains(player.getUniqueId()))
            return;

        if (!player.hasPermission(PERMISSION))
            return;

        if (event.getHand() == EquipmentSlot.OFF_HAND)
            return;

        if (event.getAction() != Action.LEFT_CLICK_BLOCK
                && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        event.setCancelled(true);

        final Block block = event.getClickedBlock();
        if (block == null) return;

        final Session session = this.sessions.get(player.getUniqueId());
        if (session == null || !session.world.getUID().equals(block.getWorld().getUID()))
            return;

        final BlockPosition position = new BlockPosition(block.getX(), block.getZ());

        if (session.blocks.containsKey(position)) {
            session.blocks.remove(position).update(true, false);
            this.message(
                    player,
                    "<green>Border removed: <white>" + position.x() + ", " + position.z()
                            + " <gray>(" + session.blocks.size() + " total)"
            );
            return;
        }

        session.blocks.put(position, block.getState());
        block.setType(Material.REDSTONE_BLOCK, false);

        this.message(
                player,
                "<green>Border added: <white>" + position.x() + ", " + position.z()
                        + " <gray>(" + session.blocks.size() + " total)"
        );
    }

    @EventHandler
    private void onQuit(@NotNull PlayerQuitEvent event) {
        final UUID playerId = event.getPlayer().getUniqueId();
        this.enabledPlayers.remove(playerId);

        final Session session = this.sessions.remove(playerId);
        if (session != null)
            this.restoreAll(session);
    }

    @EventHandler
    private void onDisable(@NotNull PluginDisableEvent event) {
        if (event.getPlugin() != INSTANCE)
            return;

        this.sessions.values().forEach(this::restoreAll);
        this.sessions.clear();
        this.enabledPlayers.clear();
    }

    private Session getSession(@NotNull Player player) {
        final Session session = this.sessions.get(player.getUniqueId());

        if (session == null) {
            this.message(player, "<red>Enable the border tool first.");
            return null;
        }

        if (!session.world.getUID().equals(player.getWorld().getUID())) {
            this.message(player, "<red>You must be in the world where you started the border tool.");
            return null;
        }

        return session;
    }

    private void restoreAll(@NotNull Session session) {
        for (final BlockState state : session.blocks.values())
            state.update(true, false);

        session.blocks.clear();
    }

    private void message(@NotNull Player player, @NotNull String text) {
        player.sendMessage(ColorUtils.color(text));
    }

    private record BlockPosition(int x, int z) {
    }

    @RequiredArgsConstructor
    private static final class Session {
        private final World world;
        private final Map<BlockPosition, BlockState> blocks = new LinkedHashMap<>();
    }
}
