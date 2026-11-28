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

        SpawnResult result =
                spawn(player, mob, player.getLocation(), abList, level, args.length > abilityStart);
        if (result != null) {
            sender.sendMessage(
                    localeManager.getMessage(
                            "commands.spawnhere.success", mob, String.valueOf(result.level())));
            sender.sendMessage(result.abilities().toString());
        }
        return true;
    }

    private SpawnResult spawn(
            Player player,
            String mob,
            Location l,
            ArrayList<String> requestedAbilities,
            int level,
            boolean typedAbilities) {
        try {
            EntityType entityType = EntityType.valueOf(mob.toUpperCase());
            Entity ent = l.getWorld().spawnEntity(l, entityType);
            UUID id = ent.getUniqueId();
            List<String> abList =
                    typedAbilities
                            ? requestedAbilities
                            : level > 0
                                    ? plugin.getAbilitiesForLevel(level)
                                    : plugin.getAbilitiesAmount(ent);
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
            return new SpawnResult(mobLevel, abList);
        } catch (IllegalArgumentException e) {
            player.sendMessage(localeManager.getMessage("commands.spawnhere.failed", mob));
            return null;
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
            newTab.addAll(
                    CommandUtils.filterSpawnHereAbilities(
                            CommandUtils.ALL_ABILITIES, args[args.length - 1]));
        }
        return newTab;
    }

    private record SpawnResult(int level, List<String> abilities) {}

    @Override
    public String getName() {
        return "spawnhere";
    }

    @Override
    public String getUsage() {
        return localeManager.getMessage("commands.spawnhere.usage");
    }
}
