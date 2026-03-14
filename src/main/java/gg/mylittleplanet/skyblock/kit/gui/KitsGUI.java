package gg.mylittleplanet.skyblock.kit.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class KitsGUI extends ConfigChestGUI {
    private final OutlinePane outlinePane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final KitConfigManager kitConfigManager = INSTANCE.getKitConfigManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final @NotNull MLPPlayer player;

    public KitsGUI(@NotNull MLPPlayer player) {
        super("kits");

        this.outlinePane = new OutlinePane(9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.player = player;

        this.initialize();
        this.runUpdateTask();
    }

    private void runUpdateTask() {
        taskScheduler.schedule(Tasks.timerAsync(INSTANCE, 20L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> this.reloadGUI()));
        }));
    }

    private void reloadGUI() {
        this.outlinePane.clear();
        this.updateDefaults();
    }

    @Override
    protected void fill() {
        final PlayerRequirementContext requirementContext = new PlayerRequirementContext(player);

        kitConfigManager.getMap().forEach((kitId, kitConfig) -> {
            final List<ActionRequirement> failedRequirements = kitConfig.getRequirements().stream()
                    .filter(requirement -> !requirement.isMet(requirementContext))
                    .toList();

            // kit is locked
            if (!failedRequirements.isEmpty())
                outlinePane.addItem(this.getLockedButton(kitConfig, requirementContext, failedRequirements));
            else {
                // kit is unlocked
                if (player.getLastKitUsage().getOrDefault(kitId, 0L) + kitConfig.getCooldownMillis() > System.currentTimeMillis()) {
                    // on cooldown
                    outlinePane.addItem(this.getCooldownButton(kitId, kitConfig));
                } else {
                    // ready to use
                    outlinePane.addItem(this.getUnlockedButton(kitId, kitConfig));
                }
            }
        });

        this.addPane(Slot.fromIndex(0), outlinePane);
    }

    private GuiButton getLockedButton(KitConfig kit, PlayerRequirementContext requirementContext, List<ActionRequirement> failedRequirements) {
        return new GuiButton(this.items.get("locked").itemBuilder().clone()
                .setMaterial(kit.getIcon().getMaterial())
                .setTagResolvers(
                        Stream.concat(
                                Stream.of(Placeholder.component("kit_display", ColorUtils.color(kit.getDisplayName()))),
                                Arrays.stream(
                                        RequirementUtils.parseRequirementPlaceholders(
                                                kit.getRequirements().stream().map(r -> (Requirement) r).toList(),
                                                requirementContext
                                        ).toArray(TagResolver[]::new)
                                )
                        ).toArray(TagResolver[]::new)
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);

                    if (!event.getClick().isRightClick()) {
                        final PlayerActionContext actionContext = new PlayerActionContext(player);
                        failedRequirements.forEach(actionRequirement ->
                                actionManager.runAction(
                                        actionContext,
                                        actionRequirement.getParsedNotMetActions(),
                                        new HashMap<>()
                                )
                        );
                        return;
                    }

                    this.openKitContents(kit, event.getWhoClicked());
                }
        );
    }

    private GuiButton getUnlockedButton(String kitId, KitConfig kit) {
        return new GuiButton(this.items.get("unlocked").itemBuilder().clone()
                .setMaterial(kit.getIcon().getMaterial())
                .setTagResolvers(
                        Placeholder.component("kit_display", ColorUtils.color(kit.getDisplayName()))
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);

                    if (event.getClick().isRightClick()) {
                        this.openKitContents(kit, event.getWhoClicked());
                        return;
                    }

                    handleTakeOutKit(player, kitId, kit);
                }
        );
    }

    public static void handleTakeOutKit(@NotNull MLPPlayer player, @NotNull String kitId, @NotNull KitConfig kit) {
        final MLPSounds sounds = INSTANCE.getSounds();
        final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        final Player bPlayer = player.getOnlinePlayer();

        if (!InvUtils.canFit(bPlayer.getInventory(), kit.getItems())) {
            bPlayer.sendMessage(ColorUtils.color(MLPMessages.KIT_TAKE_NOT_ENOUGH_SPACE.get()));
            sounds.get("kit-take-not-enough-space").play(bPlayer);
            return;
        }

        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            bPlayer.closeInventory();
            Arrays.stream(kit.getItems())
                    .filter(Objects::nonNull)
                    .forEach(itemStack -> bPlayer.getInventory().addItem(itemStack.clone()));

            // play actions
            player.getLastKitUsage().put(kitId, System.currentTimeMillis());
            final PlayerActionContext actionContext = new PlayerActionContext(player);
            actionManager.runAction(
                    actionContext,
                    kit.getActions(),
                    new HashMap<>()
            );
        }));
    }

    private GuiButton getCooldownButton(String kitId, KitConfig kit) {
        final long lastUsed = player.getLastKitUsage().getOrDefault(kitId, 0L);
        final long timeLeft = (lastUsed + kit.getCooldownMillis() - System.currentTimeMillis());

        return new GuiButton(this.items.get("on_cooldown").itemBuilder().clone()
                .setMaterial(kit.getIcon().getMaterial())
                .setTagResolvers(
                        Placeholder.component("kit_display", ColorUtils.color(kit.getDisplayName())),
                        Placeholder.parsed("cooldown_time", TimeUtils.formatTime(timeLeft / 1000))
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();

                    if (event.getClick().isRightClick()) {
                        this.openKitContents(kit, clicker);
                        return;
                    }

                    final long lastUsed2 = player.getLastKitUsage().getOrDefault(kitId, 0L);
                    final long timeLeft2 = (lastUsed2 + kit.getCooldownMillis() - System.currentTimeMillis());
                    clicker.sendMessage(ColorUtils.color(
                            MLPMessages.KIT_ON_COOLDOWN.get(),
                            Placeholder.parsed("time", TimeUtils.formatTime(timeLeft2 / 1000))
                    ));
                    sounds.get("kit-on-cooldown").play(clicker);
                }
        );
    }

    private void openKitContents(KitConfig kit, HumanEntity clicker) {
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            sounds.get("kit-contents-gui").play(clicker);
            new KitContentsGUI(kit).show(clicker);
        }));
    }
}
