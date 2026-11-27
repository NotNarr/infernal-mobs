package jacob_vejvoda.infernal_mobs.commands;

import jacob_vejvoda.infernal_mobs.InfernalMobs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /im spawnhere <mob> [abilities...]
 *
 * <p>Spawns an infernal mob at the player's position. No world or coordinates needed, mob and
 * ability names are case-insensitive, and leaving the abilities out rolls random ones.
 */
public class SpawnHereCommand extends BaseCommand {

    private final SpawnCommand spawnCommand;

    public SpawnHereCommand(
            InfernalMobs plugin, LocaleManager localeManager, SpawnCommand spawnCommand) {
        super(plugin, localeManager);
        this.spawnCommand = spawnCommand;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(localeManager.getMessage("commands.player-only"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(localeManager.getMessage("commands.usage", getUsage()));
            return true;
        }

        List<String> abilities = Arrays.asList(args).subList(2, args.length);
        List<String> spawned =
                spawnCommand.spawnInfernal(sender, args[1], player.getLocation(), abilities);
        if (spawned != null) {
            sender.sendMessage(localeManager.getMessage("commands.spawnhere.success", args[1]));
            sender.sendMessage(spawned.toString());
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        List<String> newTab = new ArrayList<>();
        if (args.length == 2) {
            newTab.addAll(
                    CommandUtils.filterStartsWith(CommandUtils.getSpawnableEntities(), args[1]));
        } else if (args.length > 2) {
            List<String> remaining = new ArrayList<>(CommandUtils.ALL_ABILITIES);
            // don't suggest abilities that were already typed
            for (int i = 2; i < args.length - 1; i++) {
                remaining.remove(args[i].toLowerCase());
            }
            if (args[args.length - 1].isEmpty()) {
                newTab.addAll(Arrays.asList("1", "5", "10", "20"));
            }
            newTab.addAll(CommandUtils.filterStartsWith(remaining, args[args.length - 1]));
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
