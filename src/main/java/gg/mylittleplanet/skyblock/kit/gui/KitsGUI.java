package gg.mylittleplanet.skyblock.kit.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class KitsGUI extends ConfigChestGUI {
    private final OutlinePane outlinePane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final KitConfigManager kitConfigManager = INSTANCE.getKitConfigManager();

    private final @NotNull MLPPlayer player;

    public KitsGUI(@NotNull MLPPlayer player) {
        super("kits");

        this.outlinePane = new OutlinePane(0, 0, 9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.player = player;

        this.initialize();
    }

    @Override
    protected void fill() {
        final Player bPlayer = player.getOnlinePlayer();
        kitConfigManager.getMap().forEach((kitId, kitConfig) -> {
            // kit is unlocked
            if (bPlayer.hasPermission("mlp.player.kit." + kitId)) {
                if (player.getLastKitUsage().getOrDefault(kitId, 0L) + kitConfig.cooldownMillis() > System.currentTimeMillis()) {
                    // on cooldown
                    outlinePane.addItem(this.getCooldownButton(kitConfig));
                } else {
                    // ready to use
                    outlinePane.addItem(this.getUnlockedButton(kitConfig));
                }
            } // kit is locked
            else {
                outlinePane.addItem(this.getLockedButton(kitConfig));
            }
        });

        this.addPane(outlinePane);
    }

    private GuiItem getLockedButton(@NotNull KitConfig kit) {
        return new GuiItem(this.config.getItems().get("locked").itemBuilder().clone()
                .setMaterial(kit.icon().getMaterial())
                .setTagResolvers(
                        Placeholder.component("kit_display", ColorUtils.color(kit.displayName()))
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    // FIXME finish
                }
        );
    }

    private GuiItem getUnlockedButton(@NotNull KitConfig kit) {
        return new GuiItem(this.config.getItems().get("unlocked").itemBuilder().clone()
                .setMaterial(kit.icon().getMaterial())
                .setTagResolvers(
                        Placeholder.component("kit_display", ColorUtils.color(kit.displayName()))
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    // FIXME finish
                }
        );
    }

    private GuiItem getCooldownButton(@NotNull KitConfig kit) {
        return new GuiItem(this.config.getItems().get("on_cooldown").itemBuilder().clone()
                .setMaterial(kit.icon().getMaterial())
                .setTagResolvers(
                        Placeholder.component("kit_display", ColorUtils.color(kit.displayName())),
                        // FIXME FINISH AND ADD UPDATING
                        Placeholder.parsed("cooldown_time", "TODO")
                )
                .builder()
                .hideFlags()
                .build(),
                event -> event.setCancelled(true)
        );
    }
}
