package com.planetrealms.skyblock.planet.spawner.gui;

import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.planet.spawner.PlanetSpawner;
import com.planetrealms.skyblock.planet.spawner.PlanetSpawnerInstance;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public class ConfirmSpawnerPickupGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull Player player;
    private final @NotNull PlanetSpawnerInstance instance;
    private final StaticPane staticPane;
    public ConfirmSpawnerPickupGUI(@NotNull Player player, @NotNull PlanetSpawnerInstance instance) {
        super("confirm_spawner_pickup");
        this.player = player;
        this.instance = instance;
        this.staticPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("amount", this.instance.getPlanetSpawner().getStack() + ""));

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setButton(
                this.staticPane,
                "confirm",
                new TagResolver[0],
                event -> {
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> this.player.closeInventory()));
                    if (!this.instance.getPlanetInstance().getActiveSpawners().contains(this.instance)) return; // failsafe when it already got removced

                    final PlanetSpawner planetSpawner = this.instance.getPlanetSpawner();
                    final ItemStack itemStack = this.instance.getPlanetSpawnerType().toItemStack();
                    itemStack.setAmount(planetSpawner.getStack());

                    final PRPlayer recipient = INSTANCE.getPlayerManager().get(this.player);
                    if (recipient == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                this.player,
                                "Player data unavailable while picking up spawner"
                        );
                        return;
                    }

                    PlayerItemDelivery.deliver(recipient, List.of(itemStack));
                    this.instance.getLocation().getBlock().setType(Material.AIR);
                    this.instance.remove();
                    this.player.sendMessage(ColorUtils.color(PRMessages.SPAWNER_PICKED_UP.get()));
                }
        );

        this.setButton(
                this.staticPane,
                "cancel",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> this.player.closeInventory()))
        );

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
