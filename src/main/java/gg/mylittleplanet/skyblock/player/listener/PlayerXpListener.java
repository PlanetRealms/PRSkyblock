package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ExperienceUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * All XP gain is cancelled in skyblock and given as virtual currency.
 */
@MLPListener
public class PlayerXpListener implements Listener {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    static {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE,
                2L, 2L,
                ctx -> Bukkit.getOnlinePlayers().forEach(player -> {
                    final MLPPlayer mlpPlayer = PLAYER_MANAGER.get(player);
                    if (mlpPlayer == null) return; // Player can be null when he's about to be moved to another server.mlpem

                    final double levelAndExp = ExperienceUtils.getLevelFromExp(mlpPlayer.getCurrency(MLPEconomyType.EXP));
                    final int level = (int) levelAndExp;
                    player.setLevel(level);
                    player.setExp((float) (levelAndExp - level));
                })
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(PlayerExpChangeEvent event) {
        final Player player = event.getPlayer();

        MLPEconomyType.EXP.deposit(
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
