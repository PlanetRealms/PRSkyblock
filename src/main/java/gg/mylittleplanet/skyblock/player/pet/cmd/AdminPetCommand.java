package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetFactory;
import gg.mylittleplanet.skyblock.player.pet.cmd.arg.*;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.shard.PetSkinShardConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.shard.PetSkinShardItem;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocket;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocketConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocketItem;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.identity.Identity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminPetCommand extends PaperUsageCommandTree {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminPetCommand() {
        super("adminpet");

        this.withPermission("mlp.admin.command.adminpet")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new PetImplArgument(),
                        new PetImplTypeArgument(),
                        new PlayerArgument("player")
                                .executes((sender, args) -> {
                                    final PetImplTypeConfig typeConfig = args.getUnchecked(1);
                                    final Player player = args.getUnchecked(2);

                                    PlayerPetFactory.getNewPet(typeConfig, sender.get(Identity.UUID).orElse(null))
                                            .thenAccept(pet -> taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                                                final ItemStack itemStack = pet.getItem();

                                                if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                                    sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                                    return;
                                                }

                                                player.getInventory().addItem(itemStack);
                                                sender.sendMessage(ColorUtils.color("<green>Gave " + typeConfig.getDisplayName() + " to " + player.getName() + "."));
                                            })))
                                            .exceptionally(throwable -> {
                                                ErrorLog.unexpectedError(
                                                        DebugSourceImpl.PET,
                                                        sender,
                                                        "Failed to create pet " + typeConfig.implConfig().id() + "of type " + typeConfig.typeId() + " for player " + player.getName(),
                                                        throwable
                                                );
                                                return null;
                                            });
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("egg"),
                        new LiteralArgument("give"),
                        new PlayerArgument("player"),
                        new IntegerArgument("amount", 1, 64)
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final Player player = args.getUnchecked(0);
                                    final int amount = args.getOptionalByClass(1, int.class).orElse(1);
                                    final ItemStack itemStack = PetConfig.Egg.ITEM.get().getItemStack(amount);

                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }

                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave 1 Pet Egg to " + player.getName() + "."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("skin"),
                        new LiteralArgument("give"),
                        new PetSkinArgument(),
                        new PetSkinItemArgument(),
                        new PlayerArgument("player"),
                        new IntegerArgument("amount", 1, 64)
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final PetSkin petSkin = args.getUnchecked(0);
                                    final PetSkinItem skinItem = args.getUnchecked(1);
                                    final Player player = args.getUnchecked(2);
                                    final int amount = args.getOptionalByClass(3, int.class).orElse(1);

                                    final ItemStack itemStack = skinItem.getItemStack(petSkin, amount);
                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }
                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + skinItem.getDisplayName() + " to " + player.getName() + "."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("shard"),
                        new LiteralArgument("give"),
                        new PetSkinShardArgument(),
                        new PlayerArgument("player"),
                        new IntegerArgument("amount", 1, 64)
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final PetSkinShardConfig skinShardConfig = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);
                                    final int amount = args.getOptionalByClass(2, int.class).orElse(1);

                                    final ItemStack itemStack = PetSkinShardItem.getItem(skinShardConfig);
                                    itemStack.setAmount(amount);

                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }
                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + skinShardConfig.id() + " to " + player.getName() + "."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("socket"),
                        new LiteralArgument("give"),
                        new PetSkinSocketArgument(),
                        new PlayerArgument("player")
                                .executes((sender, args) -> {
                                    final PetSkinSocketConfig socketConfig = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);
                                    assert socketConfig != null && player != null;

                                    PetSkinSocket.createNew(player.getUniqueId(), socketConfig)
                                            .thenAccept(socket -> {
                                                final ItemStack itemStack = PetSkinSocketItem.getItem(socket);
                                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                                        return;
                                                    }
                                                    player.getInventory().addItem(itemStack);
                                                    sender.sendMessage(ColorUtils.color("<green>Gave " + socketConfig.id() + " to " + player.getName() + "."));
                                                }));
                                            })
                                            .exceptionally(throwable -> {
                                                ErrorLog.unexpectedError(
                                                        DebugSourceImpl.PET_SOCKET,
                                                        sender,
                                                        "Failed to create pet skin socket with id " + socketConfig.id() + " for player " + player.getName(),
                                                        throwable
                                                );
                                                return null;
                                            });
                                })
                );
    }
}
