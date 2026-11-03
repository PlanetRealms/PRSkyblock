package com.planetrealms.skyblock.booster.cmd;

import com.planetrealms.commandapi.arguments.*;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.BoosterType;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.remote.RemoteBoosterTarget;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.command.arg.EnumArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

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
        final BoosterType boosterType = args.getUnchecked(0);
        final float multiplier = args.getUnchecked(1);
        final int ticks = args.getUnchecked(2);
        final long duration = ticks == -1
                ? -1
                : System.currentTimeMillis() + (ticks * 50L * 20L);

        final Booster booster = new Booster(UUID.randomUUID(), boosterType, multiplier, System.currentTimeMillis(), duration);
        this.boosterManager.addGlobalBooster(booster);

        sender.sendMessage(ColorUtils.color("<green>Booster " + boosterType.name() + " added globally with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks)) + "."));
    }

    private void addPlayer(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        final BoosterType boosterType = args.getUnchecked(1);
        final float multiplier = args.getUnchecked(2);
        final int ticks = args.getUnchecked(3);
        final long durationTicks = ticks == -1
                ? -1
                : System.currentTimeMillis() + (ticks * 50L);
        final boolean physical = args.getUnchecked(4);

        final BoosterItem boosterItem = new BoosterItem(
                boosterType,
                RemoteBoosterTarget.PLAYER,
                multiplier,
                durationTicks
        );
        if (physical) {
            final Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
                return;
            }

            final ItemStack itemStack = INSTANCE.getBoosterItemManager().getBoosterItem(boosterItem);
            if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                sender.sendMessage(ColorUtils.color("<red>Player's inventory is full."));
                return;
            }

            player.getInventory().addItem(itemStack);
            sender.sendMessage(ColorUtils.color("<green>Personal physical booster " + boosterType.name() + " added for player " + targetName + " with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."));
        } else {
            taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
                final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(uuid, true);
                this.boosterManager.addBooster(remotePlayer, boosterItem)
                        .thenAccept(success -> {
                            if (success)
                                sender.sendMessage(ColorUtils.color("<green>Personal virtual booster " + boosterType.name() + " added for player " + targetName + " with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."));
                            else
                                sender.sendMessage(ColorUtils.color("<red>Failed to add personal booster for player " + targetName + "."));
                        });
            }));
        }
    }

    private void addPlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        final BoosterType boosterType = args.getUnchecked(1);
        final float multiplier = args.getUnchecked(2);
        final int ticks = args.getUnchecked(3);
        final long durationTicks = ticks == -1
                ? -1
                : (ticks * 50L);
        final boolean physical = args.getUnchecked(4);


        final BoosterItem boosterItem = new BoosterItem(
                boosterType,
                RemoteBoosterTarget.PLANET,
                multiplier,
                durationTicks
        );

        if (physical) {
            final Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
                return;
            }


            final ItemStack itemStack = INSTANCE.getBoosterItemManager().getBoosterItem(boosterItem);
            player.getInventory().addItem(itemStack);
        } else
            this.boosterManager.addPlanetBooster(uuid, boosterItem);

        sender.sendMessage(ColorUtils.color("<green>Planet booster " + boosterType.name() + " added for player " + targetName + " with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."));
    }

    private void removeGlobal(CommandSender sender, CommandArguments args) {
        final UUID uuid = args.getUnchecked(0);
        final boolean success = this.boosterManager.removeGlobalBooster(uuid);
        if (!success) {
            sender.sendMessage(ColorUtils.color("<red>Booster not found"));
            return;
        }

        sender.sendMessage(ColorUtils.color("<green>Booster removed"));
    }

    private void removePlayer(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID playerId = this.playerManager.getPlayerIdByName(targetName);
        if (playerId == null) return;

        final UUID boosterId = args.getUnchecked(1);
        this.boosterManager.removePlayerBooster(playerId, boosterId);

        sender.sendMessage(ColorUtils.color("<green>Booster removed"));
    }

    private void removePlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        final UUID boosterId = args.getUnchecked(1);
        this.boosterManager.removePlanetBooster(uuid, boosterId);

        sender.sendMessage(ColorUtils.color("<green>Booster removed"));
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
            this.boosterManager.removeExpiredBoosters(prPlayer.getBoosters());

            sender.sendMessage(ColorUtils.color("<green>----------- Player boosters -----------"));
            prPlayer.getBoosters().forEach(booster -> this.listBooster(sender, booster));
            sender.sendMessage(ColorUtils.color("<green>-------------------------------------"));
        }));
    }

    private void listPlanet(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        this.boosterManager.getPlanetBoosters(uuid, boosters -> {
            sender.sendMessage(ColorUtils.color("<green>----------- Planet boosters -----------"));
            boosters.forEach(booster -> this.listBooster(sender, booster));
            sender.sendMessage(ColorUtils.color("<green>-------------------------------------"));
        });
    }

    private void listBooster(CommandSender sender, Booster booster) {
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
