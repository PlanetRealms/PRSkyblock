package gg.mylittleplanet.skyblock.player.fishing;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@RequiredArgsConstructor
public class FishHookInstance {
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull ItemStack rodItem;
    private final @NotNull FishHook fishHook;
    private final @NotNull MLPPlayer owner;
    private final @NotNull ArmorStand carrier;

    public boolean isValid() {
        return fishHook.isValid() && carrier.isValid() && owner.getOnlinePlayer() != null;
    }

    public void killHook() {
        System.out.println("Kill Hook");
        taskScheduler.cancelAllTasks();
        if (fishHook.isValid()) fishHook.remove();
        if (carrier.isValid()) carrier.remove();
    }
}
