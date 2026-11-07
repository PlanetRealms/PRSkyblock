package com.planetrealms.skyblock.player.pet.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.pet.PlayerPetFactory;
import com.planetrealms.skyblock.player.pet.cmd.arg.*;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.skyblock.player.pet.skin.PetSkin;
import com.planetrealms.skyblock.player.pet.skin.item.PetSkinItem;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardConfig;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardItem;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocket;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketConfig;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketItem;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.identity.Identity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminPetCommand extends PaperUsageCommandTree {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminPetCommand() {
        super("adminpet");

        this.withPermission("pr.admin.command.adminpet")
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new PetImplArgument(),
                        new PetImplTypeArgument(),
                        new EntitySelectorArgument.OnePlayer("player")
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
                                                DEBUG_LOGGER.error(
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
                        new PetEggTierArgument(),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new IntegerArgument("amount", 1, 64)
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final PetEggTier tier = args.getUnchecked(0);
                                    final Player player = args.getUnchecked(1);
                                    final int amount = args.getOptionalByClass(2, int.class).orElse(1);
                                    final ItemStack itemStack = tier.item().getItemStack(amount);

                                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                                        sender.sendMessage(ColorUtils.color("<red>" + player.getName() + "'s inventory is full."));
                                        return;
                                    }

                                    player.getInventory().addItem(itemStack);
                                    sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + tier.id() + " Pet Egg(s) to " + player.getName() + "."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("skin"),
                        new LiteralArgument("give"),
                        new PetSkinArgument(),
                        new PetSkinItemArgument(),
                        new EntitySelectorArgument.OnePlayer("player"),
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
                        new EntitySelectorArgument.OnePlayer("player"),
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
                        new EntitySelectorArgument.OnePlayer("player")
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
                                                DEBUG_LOGGER.error(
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
