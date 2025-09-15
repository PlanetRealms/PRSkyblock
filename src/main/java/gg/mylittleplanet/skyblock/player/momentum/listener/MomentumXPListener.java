package gg.mylittleplanet.skyblock.player.momentum.listener;

import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBooster;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class MomentumXPListener implements Listener {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMomentumXPGain(PlayerPickupExperienceEvent event) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getPlayer().getUniqueId());
        final MomentumData momentumData = mlpPlayer.getMomentumData();
        final MomentumBooster booster = momentumData.getMomentumBooster();

        if (booster == null) return;

        final ExperienceOrb orb = event.getExperienceOrb();
        final int xpBoosted = (int) (orb.getExperience() * booster.multiplier());

        orb.setExperience(xpBoosted);
    }
}
