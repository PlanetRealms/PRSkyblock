package gg.mylittleplanet.skyblock.planet.spawners.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawner;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawnerInstance;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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

                    this.player.getInventory().addItem(itemStack);
                    this.instance.getLocation().getBlock().setType(Material.AIR);
                    this.instance.remove();
                    this.player.sendMessage(ColorUtils.color(MLPMessages.SPAWNER_PICKED_UP.get()));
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
