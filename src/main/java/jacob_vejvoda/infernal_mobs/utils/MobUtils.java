package jacob_vejvoda.infernal_mobs.utils;

import jacob_vejvoda.infernal_mobs.InfernalMob;
import jacob_vejvoda.infernal_mobs.InfernalMobs;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class MobUtils {

    private final InfernalMobs plugin;

    public MobUtils(InfernalMobs instance) {
        plugin = instance;
    }

    public static Entity getNearbyBoss(Player p, InfernalMobs plugin) {
        double dis = 26.0D;
        Entity nearest = null;
        for (InfernalMob m : plugin.infernalList) {
            if (m.entity.getWorld().equals(p.getWorld())) {
                Entity boss = m.entity;
                double d = p.getLocation().distance(boss.getLocation());
                if (d < dis) {
                    // keep scanning so the divining rod points at the closest mob,
                    // not just the first one found within range
                    dis = d;
                    nearest = boss;
                }
            }
        }
        return nearest;
    }
}
