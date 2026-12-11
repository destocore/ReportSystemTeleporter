package me.AnursHUB.reportSystemTeleporter;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class ReportSystemTeleporter extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, Command command, @NonNull String label, String @NonNull [] args) {
        if (!command.getName().equalsIgnoreCase("stp")) return false;
        if (!(sender instanceof Player admin)) return true;

        if (!admin.hasPermission("reportsystem.admin")) {
            admin.sendMessage(getMsg("messages.no-permission", "&cYou do not have permission to do that!"));
            return true;
        }

        if (args.length < 1) {
            admin.sendMessage(getMsg("messages.specify-player", "&cPlease specify a player!"));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            String msg = getMsg("messages.player-not-found", "&cPlayer %player% was not found on this server!")
                    .replace("%player%", args[0]);
            admin.sendMessage(msg);
            return true;
        }

        admin.setGameMode(GameMode.SPECTATOR);
        admin.teleport(target);

        String successMsg = getMsg("messages.teleported", "&aYou have been switched to Spectator mode and teleported to &e%player%")
                .replace("%player%", target.getName());
        admin.sendMessage(successMsg);
        return true;
    }

    private String getMsg(String path, String def) {
        String raw = getConfig().getString(path, def);
        return ChatColor.translateAlternateColorCodes('&', raw);
    }
}
