package gg.mylittleplanet.skyblock.planet.ore_generator.cmd;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.ore_generator.cmd.arg.PlanetOreGeneratorTypeArgument;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypeManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent.ModifyOperation;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminGeneratorCommand extends PaperUsageCommandTree {
    private final PlanetOreGeneratorTypeManager oreGeneratorTypeManager = INSTANCE.getPlanetOreGeneratorTypeManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public AdminGeneratorCommand() {
        super("admingenerator");
        this.withPermission("mlp.admin.command.admingenerator")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new PlanetOreGeneratorTypeArgument(),
                        new PlayerArgument("target").setOptional(true),
                        new IntegerArgument("amount", 1, 64).setOptional(true)
                                .executes(this::onGive)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("slots"),
                        new LiteralArgument("add"),
                        new KnownPlayerNameArgument("player", false),
                        new IntegerArgument("amount")
                                .executes(this::addSlots)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("slots"),
                        new LiteralArgument("set"),
                        new KnownPlayerNameArgument("player", false),
                        new IntegerArgument("amount")
                                .executes(this::setSlots)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("slots"),
                        new LiteralArgument("remove"),
                        new KnownPlayerNameArgument("player", false),
                        new IntegerArgument("amount")
                                .executes(this::removeSlots)
                );
    }

    private void addSlots(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        final int slots = args.getUnchecked(1);
        if (uuid == null) return;

        sender.sendMessage(ColorUtils.color(
                "<green>Adding <slots> slots for <target>",
                Placeholder.parsed("slots", slots + ""),
                Placeholder.parsed("target", targetName)
        ));

        this.setSlotsInternal(uuid, slots, ModifyOperation.ADD);
    }

    private void setSlots(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        final int slots = args.getUnchecked(1);
        if (uuid == null) return;

        sender.sendMessage(ColorUtils.color(
                "<green>Setting <slots> slots for <target>",
                Placeholder.parsed("slots", slots + ""),
                Placeholder.parsed("target", targetName)
        ));

        this.setSlotsInternal(uuid, slots, ModifyOperation.SET);
    }


    private void removeSlots(CommandSender sender, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        final int slots = args.getUnchecked(1);
        if (uuid == null) return;

        sender.sendMessage(ColorUtils.color(
                "<green>Adding <slots> slots for <target>",
                Placeholder.parsed("slots", slots + ""),
                Placeholder.parsed("target", targetName)
        ));

        this.setSlotsInternal(uuid, slots, ModifyOperation.REMOVE);
    }


    private void setSlotsInternal(UUID uuid, int slots, ModifyOperation operation) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(uuid);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemotePlanetGeneratorSlotModifyEvent(planetId, operation, slots),
                        targetServer
                );
                return;
            }

            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null) return;

            planetData.modifySlots(operation, slots);
            this.planetDataManager.saveValue(planetData);
        }));
    }

    private void onGive(CommandSender sender, CommandArguments args) {
        final PlanetOreGeneratorType type = args.getUnchecked(0);
        assert type != null;

        final CommandSender targetSender = (CommandSender) args.getOptionalUnchecked(1).orElse(sender);
        if (!(targetSender instanceof Player player)) {
            sender.sendMessage(ColorUtils.color("<red>Only players can receive ore generators!"));
            return;
        }
        final int amount = (int) args.getOptionalUnchecked(2).orElse(1);

        final ItemStack item = type.toItemStack();
        item.setAmount(amount);

        if (!InvUtils.canFit(player.getInventory(), item)) {
            sender.sendMessage(ColorUtils.color("<red>The target's inventory is full!"));
            return;
        }

        player.getInventory().addItem(item);
        player.sendMessage(ColorUtils.color(
                "<green>Received generator type: <amount>x <type>",
                Placeholder.parsed("amount", amount + ""),
                Placeholder.parsed("type", type.id())
        ));
    }
}
