package com.gmail.bobason01;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GPSCommand implements CommandExecutor, TabCompleter {

    private final GPSManager plugin;
    private final List<String> subs = Arrays.asList("start", "stop", "add", "remove", "list", "reload");

    public GPSCommand(GPSManager plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) return true;
        String sub = args[0].toLowerCase();

        if (sub.equals("reload")) {
            plugin.getConfigManager().loadConfig();
            plugin.getLangManager().loadLang();
            sender.sendMessage(plugin.getLangManager().getMessage("reload_success"));
            return true;
        }

        switch (sub) {
            case "add":
                if (!(sender instanceof Player)) return true;
                if (args.length < 2) return true;
                plugin.getConfigManager().saveLocation(args[1], ((Player) sender).getLocation());
                sender.sendMessage(plugin.getLangManager().getMessage("loc_added").replace("%name%", args[1]));
                break;
            case "start":
                if (args.length < 2) return true;
                Location loc = plugin.getConfigManager().getLocation(args[1]);
                if (loc == null) { sender.sendMessage(plugin.getLangManager().getMessage("loc_not_found")); return true; }
                Player target = (args.length >= 3) ? Bukkit.getPlayer(args[2]) : (sender instanceof Player ? (Player) sender : null);
                if (target == null) { sender.sendMessage(plugin.getLangManager().getMessage("player_not_found")); return true; }
                plugin.getGpsController().startGPS(target, loc);
                sender.sendMessage(plugin.getLangManager().getMessage("gps_started_other").replace("%name%", args[1]).replace("%player%", target.getName()));
                break;
            case "stop":
                Player sTarget = (args.length >= 2) ? Bukkit.getPlayer(args[1]) : (sender instanceof Player ? (Player) sender : null);
                if (sTarget == null) return true;
                plugin.getGpsController().stopGPS(sTarget);
                sender.sendMessage(plugin.getLangManager().getMessage("gps_stopped_other").replace("%player%", sTarget.getName()));
                break;
            case "remove":
                if (args.length < 2) return true;
                plugin.getConfigManager().removeLocation(args[1]);
                sender.sendMessage(plugin.getLangManager().getMessage("loc_removed").replace("%name%", args[1]));
                break;
            case "list":
                sender.sendMessage(plugin.getLangManager().getMessage("loc_list") + String.join(", ", plugin.getConfigManager().getLocationNames()));
                break;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return StringUtil.copyPartialMatches(args[0], subs, new ArrayList<>());
        if (args.length == 2 && (args[0].equalsIgnoreCase("start") || args[0].equalsIgnoreCase("remove")))
            return StringUtil.copyPartialMatches(args[1], plugin.getConfigManager().getLocationNames(), new ArrayList<>());
        if ((args.length == 2 && args[0].equalsIgnoreCase("stop")) || (args.length == 3 && args[0].equalsIgnoreCase("start"))) return null;
        return Collections.emptyList();
    }
}