package jacob_vejvoda.infernal_mobs.commands;

import jacob_vejvoda.infernal_mobs.InfernalMob;
import jacob_vejvoda.infernal_mobs.InfernalMobs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class SpawnCommand extends BaseCommand {

    /** Matches a level argument: 5, lvl5, lvl:5, level5, level:5, l5 */
    private static final java.util.regex.Pattern LEVEL_PATTERN =
            java.util.regex.Pattern.compile("(?i)^(?:(?:lvl|level|l)[:=]?)?(\\d+)$");

    private final LocaleManager localeManager;

    public SpawnCommand(InfernalMobs plugin, LocaleManager localeManager) {
        super(plugin, localeManager);
        this.localeManager = localeManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage(localeManager.getMessage("commands.usage", getUsage()));
            return true;
        }

        if (Bukkit.getServer().getWorld(args[2]) == null) {
            sender.sendMessage(localeManager.getMessage("commands.spawn.world-not-exist", args[2]));
            return true;
        }

        World world = Bukkit.getServer().getWorld(args[2]);
        try {
            Location base = sender instanceof Player player ? player.getLocation() : null;
            Location spoint =
                    new Location(
                            world,
                            parseCoordinate(args[3], base == null ? null : base.getX()),
                            parseCoordinate(args[4], base == null ? null : base.getY()),
                            parseCoordinate(args[5], base == null ? null : base.getZ()));
            List<String> abList = Arrays.asList(args).subList(6, args.length);

            List<String> spawned = spawnInfernal(sender, args[1], spoint, abList);
            if (spawned != null) {
                sender.sendMessage(
                        localeManager.getMessage(
                                "commands.spawn.success",
                                args[1],
                                args[2],
                                args[3],
                                args[4],
                                args[5]));
                sender.sendMessage(spawned.toString());
            }
        } catch (NumberFormatException e) {
            sender.sendMessage(localeManager.getMessage("commands.spawn.invalid-coordinates"));
        }
        return true;
    }

    /**
     * Parses a coordinate. Supports plain numbers ("64", "64.5") and relative ones to the
     * sender's position ("~", "~5", "~-3"), which is what tab-complete suggests. Throws
     * NumberFormatException when it can't be parsed (including "~" without a player to be
     * relative to).
     */
    static double parseCoordinate(String arg, Double base) {
        if (arg.startsWith("~")) {
            if (base == null) {
                throw new NumberFormatException("relative coordinate needs a player");
            }
            String offset = arg.substring(1);
            return offset.isEmpty() ? base : base + Double.parseDouble(offset);
        }
        return Double.parseDouble(arg);
    }

    /**
     * Spawns an infernal mob. The mob name and ability names are matched forgivingly (any case,
     * unique prefixes). If no abilities are given, a random set is rolled using the normal
     * config rules, exactly like a naturally spawned infernal.
     *
     * @return the abilities the mob got, or null if it could not be spawned (the sender has
     *     already been told why)
     */
    List<String> spawnInfernal(
            CommandSender sender, String mob, Location l, List<String> rawAbilities) {
        EntityType entityType = CommandUtils.resolveEntityType(mob);
        if (entityType == null || !entityType.isSpawnable() || !entityType.isAlive()) {
            sender.sendMessage(localeManager.getMessage("commands.spawn.failed", mob));
            return null;
        }

        // Arguments can be abilities and/or a level ("5", "lvl5", "level:5"). The last level
        // given wins.
        LinkedHashSet<String> resolved = new LinkedHashSet<>();
        Integer level = null;
        for (String raw : rawAbilities) {
            java.util.regex.Matcher levelMatcher = LEVEL_PATTERN.matcher(raw);
            if (levelMatcher.matches()) {
                try {
                    level = plugin.clampLevel(Integer.parseInt(levelMatcher.group(1)));
                } catch (NumberFormatException e) {
                    level = plugin.getMaxLevel();
                }
                continue;
            }
            String ability = CommandUtils.resolveAbility(raw);
            if (ability == null) {
                sender.sendMessage(localeManager.getMessage("commands.spawn.unknown-ability", raw));
                return null;
            }
            resolved.add(ability);
        }

        Entity ent;
        try {
            ent = l.getWorld().spawnEntity(l, entityType);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(localeManager.getMessage("commands.spawn.failed", mob));
            return null;
        }

        ArrayList<String> abList = new ArrayList<>(resolved);
        if (level != null) {
            // level given: typed abilities are kept, the rest are rolled to match the level
            abList = new ArrayList<>(plugin.getAbilitiesForLevel(level, abList));
        } else if (abList.isEmpty()) {
            abList.addAll(plugin.getAbilitiesAmount(ent));
        }

        UUID id = ent.getUniqueId();
        InfernalMob newMob =
                new InfernalMob(
                        ent, id, true, abList, abList.contains("1up") ? 2 : 1, plugin.getEffect());
        if (abList.contains("flying")) {
            plugin.makeFly(ent);
        }
        plugin.getInfernalList().add(newMob);
        plugin.getGui().setName(ent);

        plugin.giveMobGear(ent, false);
        plugin.addHealth(ent, abList);
        if (level != null) {
            // scale health with the level (capped) instead of the flat config multiplier
            plugin.applyHealthMultiplier(ent, plugin.getLevelHealthMultiplier(level));
        }
        return abList;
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
        } else if (args.length == 3) {
            if (args[args.length - 1].isEmpty()) {
                newTab.addAll(CommandUtils.getWorldNames());
            } else {
                newTab.addAll(
                        CommandUtils.filterStartsWith(
                                CommandUtils.getWorldNames(), args[args.length - 1]));
            }
        } else if (args.length > 3 && args.length < 7) {
            newTab.add("~");
        } else if (args.length >= 7) {
            if (args[args.length - 1].isEmpty()) {
                newTab.addAll(Arrays.asList("1", "5", "10", "20"));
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
        return "spawn";
    }

    @Override
    public String getUsage() {
        return localeManager.getMessage("commands.spawn.usage");
    }
}
