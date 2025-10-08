package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerCombatListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof Player defender)) return;

        final World world = attacker.getWorld();

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(world.getName());
        if (planet == null) return;

        final PlanetData planetData = planet.getPlanetData();
        final PlanetPVPMode pvpMode = ((PlanetPVPMode) planetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue());

        // never allow pvp if it's disabled
        if (pvpMode == PlanetPVPMode.DISABLED) {
            event.setCancelled(true);
            return;
        }

        // check if both players are members if pvp is set to MEMBERS_ONLY
        if (pvpMode == PlanetPVPMode.MEMBERS_ONLY) {
            final Set<UUID> members = planetData.getMembersUUIDs(true);
            final boolean attackerIsMember = members.contains(attacker.getUniqueId());
            final boolean defenderIsMember = members.contains(defender.getUniqueId());
            if (!attackerIsMember || !defenderIsMember) {
                event.setCancelled(true);
            }
        }

        // pvp is set to EVERYONE, so just let it happen
    }
}
