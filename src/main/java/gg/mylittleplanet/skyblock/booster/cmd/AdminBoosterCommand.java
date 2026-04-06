package gg.mylittleplanet.skyblock.booster.cmd;

import gg.mylittleplanet.commandapi.arguments.*;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.booster.item.BoosterItem;
import gg.mylittleplanet.skyblock.booster.remote.RemoteBoosterTarget;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.arg.EnumArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminBoosterCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminBoosterCommand() {
        super("adminbooster");

        this.withPermission("mlp.admin.command.adminbooster")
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
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.get()));
                return;
            }


            final ItemStack itemStack = INSTANCE.getBoosterItemManager().getBoosterItem(boosterItem);
            player.getInventory().addItem(itemStack);
        }else
            this.boosterManager.addBooster(uuid, boosterItem);

        sender.sendMessage(ColorUtils.color("<green>Personal booster " + boosterType.name() + " added for player " + targetName + " with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."));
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
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.get()));
                return;
            }


            final ItemStack itemStack = INSTANCE.getBoosterItemManager().getBoosterItem(boosterItem);
            player.getInventory().addItem(itemStack);
        }else
            this.boosterManager.addPlanetBooster(uuid, boosterItem);

        sender.sendMessage(ColorUtils.color("<green>Planet booster " + boosterType.name() + " added for player " + targetName + " with multiplier " + multiplier + "x for " + (ticks == -1 ? "forever" : TimeUtils.formatTime(ticks / 20L)) + "."));
    }

    private void removeGlobal(CommandSender sender, CommandArguments args) {
        final UUID uuid = args.getUnchecked(0);
        final boolean success = this.boosterManager.getSet().removeIf(booster -> booster.getUuid().equals(uuid));
        if (!success) {
            sender.sendMessage(ColorUtils.color("<red>Booster not found"));
            return;
        }

        sender.sendMessage(ColorUtils.color("<green>Booster removed"));
        this.boosterManager.saveAction();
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
            final MLPPlayer mlpPlayer = this.playerManager.get(uuid, false);
            this.boosterManager.removeExpiredBoosters(mlpPlayer.getBoosters());

            sender.sendMessage(ColorUtils.color("<green>----------- Player boosters -----------"));
            mlpPlayer.getBoosters().forEach(booster -> this.listBooster(sender, booster));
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
