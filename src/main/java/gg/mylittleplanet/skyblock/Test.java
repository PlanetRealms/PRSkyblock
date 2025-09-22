package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.toolkit.task.Tasks;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME remove (just for testing)
public class Test {

    public Test() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timerAsync(INSTANCE, 0, 20, ctx -> {
//            System.out.println("DB PLAYERS = " + INSTANCE.getPlayerManager().getAllDatabasePlayers());
//            System.out.println("ONLINE PLAYERS = " + INSTANCE.getPlayerManager().getOnlinePlayers(true));
//            System.out.println("REMOTE PLANETS = " + INSTANCE.getRemotePlanetManager().getMap());
//            System.out.println("PLANET DATA = " + INSTANCE.getPlanetDataManager().getMap());
        }));
    }
}
