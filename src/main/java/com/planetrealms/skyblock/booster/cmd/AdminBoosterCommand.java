package com.planetrealms.skyblock.booster.cmd;

import com.planetrealms.commandapi.arguments.*;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.remote.BoosterTarget;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.command.arg.EnumArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminBoosterCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminBoosterCommand() {
        super("adminbooster");

        this.withPermission("pr.admin.command.adminbooster")
                .thenNestedWithUsage(
                        new LiteralArgument("list"),
                        new LiteralArgument("player"),
                        new KnownPlayerNameArgument("player", false)
                                .executes(this::listPlayer)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("list"),
                        new LiteralArgument("global")
                                .executes(this::list)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("list"),
                        new LiteralArgument("planet"),
                        new KnownPlayerNameArgument("player", false)
                                .executes(this::listPlanet)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("add"),
                        new LiteralArgument("global"),
                        new EnumArgument<>(BoosterType.class),
                        new FloatArgument("multiplier"),
                        new TimeArgument("duration")
                                .executes(this::addGlobal)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("add"),
                        new LiteralArgument("player"),
                        new KnownPlayerNameArgument("player", false),
                        new EnumArgument<>(BoosterType.class),
                        new FloatArgument("multiplier"),
                        new TimeArgument("duration"),
                        new BooleanArgument("physical")
                                .executes(this::addPlayer)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("add"),
                        new LiteralArgument("planet"),
                        new KnownPlayerNameArgument("player", false),
                        new EnumArgument<>(BoosterType.class),
                        new FloatArgument("multiplier"),
                        new TimeArgument("duration"),
                        new BooleanArgument("physical")
                                .executes(this::addPlanet)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new LiteralArgument("global"),
                        new UUIDArgument("uuid")
                                .executes(this::removeGlobal)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new LiteralArgument("player"),
                        new KnownPlayerNameArgument("player", false),
                        new UUIDArgument("uuid")
                                .executes(this::removePlayer)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new LiteralArgument("planet"),
                        new KnownPlayerNameArgument("player", false),
                        new UUIDArgument("uuid")
                                .executes(this::removePlanet)
                );
    }

    private void addGlobal(CommandSender sender, CommandArguments args) {
        final BoosterType type = args.getUnchecked(0);
        final float multiplier = args.getUnchecked(1);
        final int ticks = args.getUnchecked(2);
        final long start = System.currentTimeMillis();
        final long expiry = ticks == -1 ? -1 : start + ticks * 50L;

        final ProtocolBooster booster = new ProtocolBooster(UUID.randomUUID(), type, multiplier, start, expiry);
        this.boosterManager.addGlobalBooster(booster).thenAccept(success -> {
            if (success)
                sender.sendMessage(ColorUtils.color(
                        "<green>Booster " + type.name() +
                                " added globally with multiplier " + multiplier + "x for " +
                                (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."
                ));
            else
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Failed to add global booster " + booster.getUuid()
                );
        });
    }

    private void addPlayer(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(targetName);
        if (playerId == null) return;

        final BoosterType type = args.getUnchecked(1);
        final float multiplier = args.getUnchecked(2);
        final int ticks = args.getUnchecked(3);
        final boolean physical = args.getUnchecked(4);
        final BoosterItem item = new BoosterItem(
                type, BoosterTarget.PLAYER, multiplier, ticks == -1 ? -1 : ticks * 50L
        );

        if (physical) {
            final Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
                return;
            }

            final ItemStack stack = INSTANCE.getBoosterItemManager().getBoosterItem(item);
            final PRPlayer recipient = this.playerManager.get(player);
            if (recipient == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_DATA,
                        player,
                        "Player data unavailable during physical booster delivery"
                );
                return;
            }

            PlayerItemDelivery.deliver(recipient, List.of(stack));
            sender.sendMessage(ColorUtils.color(
                    "<green>Physical " + type.name() + " booster given to " + targetName + "."
            ));
            return;
        }

        this.taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(playerId, true);
            if (remotePlayer == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Unable to load player " + playerId + " for booster creation"
                );
                return;
            }

            this.boosterManager.addBooster(remotePlayer, item).thenAccept(success -> {
                if (success)
                    sender.sendMessage(ColorUtils.color(
                            "<green>Virtual " + type.name() + " booster added to " + targetName + "."
                    ));
                else
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.BOOSTER,
                            sender,
                            "Failed to add booster to player " + playerId
                    );
            });
        }));
    }

    private void addPlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(targetName);
        if (playerId == null) return;

        final BoosterType type = args.getUnchecked(1);
        final float multiplier = args.getUnchecked(2);
        final int ticks = args.getUnchecked(3);
        final boolean physical = args.getUnchecked(4);
        final BoosterItem item = new BoosterItem(
                type, BoosterTarget.PLANET, multiplier, ticks == -1 ? -1 : ticks * 50L
        );

        if (physical) {
            final Player player = Bukkit.getPlayer(playerId);
            if (player == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
                return;
            }
            final ItemStack stack = INSTANCE.getBoosterItemManager().getBoosterItem(item);
            final PRPlayer recipient = this.playerManager.get(player);
            if (recipient == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_DATA,
                        player,
                        "Player data unavailable during physical booster delivery"
                );
                return;
            }
            PlayerItemDelivery.deliver(recipient, List.of(stack));
            sender.sendMessage(ColorUtils.color(
                    "<green>Physical planet " + type.name() +
                            " booster given to " + targetName + "."
            ));
            return;
        }

        this.boosterManager.addPlanetBooster(playerId, item).thenAccept(success -> {
            if (success)
                sender.sendMessage(ColorUtils.color(
                        "<green>Planet " + type.name() +
                                " booster added for " + targetName + "."
                ));
            else
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Failed to add planet booster for player " + playerId
                );
        });
    }

    private void removeGlobal(CommandSender sender, CommandArguments args) {
        final UUID boosterId = args.getUnchecked(0);
        this.boosterManager.removeGlobalBooster(boosterId).thenAccept(success -> {
            if (success)
                sender.sendMessage(ColorUtils.color("<green>Global booster removed."));
            else
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Could not remove global booster " + boosterId
                );
        });
    }

    private void removePlayer(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(targetName);
        if (playerId == null) return;

        final UUID boosterId = args.getUnchecked(1);
        this.boosterManager.removePlayerBooster(playerId, boosterId).thenAccept(success -> {
            if (success)
                sender.sendMessage(ColorUtils.color("<green>Player booster removed."));
            else
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Could not remove booster " + boosterId + " from player " + playerId
                );
        });
    }

    private void removePlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(targetName);
        if (playerId == null) return;

        final UUID boosterId = args.getUnchecked(1);
        this.boosterManager.removePlanetBooster(playerId, boosterId).thenAccept(success -> {
            if (success)
                sender.sendMessage(ColorUtils.color("<green>Planet booster removed."));
            else
                DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        sender,
                        "Could not remove planet booster " + boosterId + " for player " + playerId
                );
        });
    }

    private void list(CommandSender sender, CommandArguments args) {
        this.boosterManager.removeExpiredGlobalBoosters();

        sender.sendMessage(ColorUtils.color("<green>----------- Global boosters -----------"));
        this.boosterManager.getSet().forEach(booster -> this.listBooster(sender, booster));
        sender.sendMessage(ColorUtils.color("<green>-------------------------------------"));
    }

    private void listPlayer(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final PRPlayer prPlayer = this.playerManager.get(uuid, false);
            if (prPlayer == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_DATA, sender,
                        "Unable to load player " + uuid + " for booster listing"
                );
                return;
            }
            if (this.boosterManager.removeExpiredBoosters(prPlayer.getBoosters()))
                this.playerManager.saveValue(prPlayer);

            sender.sendMessage(ColorUtils.color("<green>----------- Player boosters -----------"));
            prPlayer.getBoosters().forEach(booster -> this.listBooster(sender, booster));
            sender.sendMessage(ColorUtils.color("<green>-------------------------------------"));
        }));
    }

    private void listPlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        this.boosterManager.getPlanetBoosters(uuid).thenAccept(boosters -> {
            sender.sendMessage(ColorUtils.color("<green>----------- Planet boosters -----------"));
            boosters.forEach(booster -> this.listBooster(sender, booster));
            sender.sendMessage(ColorUtils.color("<green>-------------------------------------"));
        });
    }

    private void listBooster(CommandSender sender, ProtocolBooster booster) {
        sender.sendMessage(ColorUtils.color("<blue>UUID: " + booster.getUuid()));
        sender.sendMessage(ColorUtils.color("  <aqua>Type: " + booster.getType().name()));
        sender.sendMessage(ColorUtils.color("  <aqua>Multiplier: " + booster.getMultiplier()));
        final String timeString = booster.isPermanent()
                ? "Never"
                : DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm")
                .format(Instant.ofEpochMilli(booster.getExpireTime())
                        .atZone(ZoneId.systemDefault())
                );
        sender.sendMessage(ColorUtils.color("  <aqua>Expire time: " + timeString));
        sender.sendMessage("");
    }
}
