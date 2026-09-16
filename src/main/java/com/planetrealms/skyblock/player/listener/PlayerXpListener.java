package com.planetrealms.skyblock.player.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.ExperienceUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// FIXME do we really want that though?? I think it would be better for exp to just be exp. And lose it when you die. No virtual currency at all
/**
 * All XP gain is cancelled in skyblock and given as virtual currency.
 */
@PRListener
public class PlayerXpListener implements Listener {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    static {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE,
                2L, 2L,
                ctx -> Bukkit.getOnlinePlayers().forEach(player -> {
                    final PRPlayer prPlayer = PLAYER_MANAGER.get(player);
                    if (prPlayer == null) return; // Player can be null when he's about to be moved to another server

                    final double levelAndExp = ExperienceUtils.getLevelFromExp(prPlayer.getCurrency(PREconomyType.EXP));
                    final int level = (int) levelAndExp;
                    player.setLevel(level);
                    player.setExp((float) (levelAndExp - level));
                })
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(PlayerExpChangeEvent event) {
        final Player player = event.getPlayer();

        PREconomyType.EXP.deposit(
                player.getUniqueId(),
                new EconomyContext(EconomyAction.EXPERIENCE_GAIN),
                event.getAmount()
        );

        /*
         we completely disable any XP gain in skyblock.
         We handle it all using out own virtual currency, not XP bar
        */
        event.setAmount(0);
    }
}
