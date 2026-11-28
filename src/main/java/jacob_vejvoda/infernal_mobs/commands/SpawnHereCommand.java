package jacob_vejvoda.infernal_mobs.commands;

import jacob_vejvoda.infernal_mobs.InfernalMob;
import jacob_vejvoda.infernal_mobs.InfernalMobs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class SpawnHereCommand extends BaseCommand {

    private final LocaleManager localeManager;

    public SpawnHereCommand(InfernalMobs plugin, LocaleManager localeManager) {
        super(plugin, localeManager);
        this.localeManager = localeManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(localeManager.getMessage("commands.player-only"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(localeManager.getMessage("commands.usage", getUsage()));
            return true;
        }

        Player player = (Player) sender;
        String mob = args[1];

        // Optional level argument directly after the mob, before the abilities.
        int level = -1;
        int abilityStart = 2;
        if (args.length > 2) {
            Integer typedLevel = parseLevel(args[2]);
            if (typedLevel != null) {
                level = typedLevel;
                abilityStart = 3;
            }
        }
        ArrayList<String> abList =
                new ArrayList<>(Arrays.asList(args).subList(abilityStart, args.length));

        if (spawn(player, mob, player.getLocation(), abList, level)) {
            int mobLevel = level > 0 ? level : plugin.deriveLevelFromAbilityCount(abList.size());
            sender.sendMessage(
                    localeManager.getMessage(
                            "commands.spawnhere.success", mob, String.valueOf(mobLevel)));
            sender.sendMessage(abList.toString());
        }
        return true;
    }

    private boolean spawn(
            Player player, String mob, Location l, ArrayList<String> abList, int level) {
        try {
            EntityType entityType = EntityType.valueOf(mob.toUpperCase());
            Entity ent = l.getWorld().spawnEntity(l, entityType);
            UUID id = ent.getUniqueId();
            // Use the typed level, or derive one from the number of abilities rolled.
            int mobLevel = level > 0 ? level : plugin.deriveLevelFromAbilityCount(abList.size());
            InfernalMob newMob;
            if (abList.contains("1up")) {
                newMob = new InfernalMob(ent, id, true, abList, 2, plugin.getEffect(), mobLevel);
            } else {
                newMob = new InfernalMob(ent, id, true, abList, 1, plugin.getEffect(), mobLevel);
            }
            if (abList.contains("flying")) {
                plugin.makeFly(ent);
            }
            plugin.getInfernalList().add(newMob);
            plugin.getGui().setName(ent);
            plugin.giveMobGear(ent, false);
            plugin.addHealth(ent, abList);
            return true;
        } catch (IllegalArgumentException e) {
            player.sendMessage(localeManager.getMessage("commands.spawnhere.failed", mob));
            return false;
        }
    }

    /** Returns the argument parsed as a level, or {@code null} when it is not a plain integer. */
    private Integer parseLevel(String arg) {
        try {
            return Integer.valueOf(arg);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        List<String> newTab = new ArrayList<>();

        if (args.length == 2) {
            if (args[1].isEmpty()) {
                newTab.addAll(CommandUtils.getSpawnableEntities());
            } else {
                newTab.addAll(
                        CommandUtils.filterStartsWith(
                                CommandUtils.getSpawnableEntities(), args[1]));
            }
        } else if (args.length >= 3) {
            if (args[args.length - 1].isEmpty()) {
                newTab.addAll(CommandUtils.ALL_ABILITIES);
            } else {
                newTab.addAll(
                        CommandUtils.filterStartsWith(
                                CommandUtils.ALL_ABILITIES, args[args.length - 1]));
            }
        }
        return newTab;
    }

    @Override
    public String getName() {
        return "spawnhere";
    }

    @Override
    public String getUsage() {
        return localeManager.getMessage("commands.spawnhere.usage");
    }
}
