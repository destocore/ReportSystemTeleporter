package me.AnursHUB.reportSystemTeleporter;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ReportSystemTeleporter extends JavaPlugin implements Listener, PluginMessageListener {

    private final Map<String, String> pendingTeleports = new HashMap<>();

    private static final String CHANNEL = "reportsystem:teleport";
    private static final Pattern HEX_PATTERN = Pattern.compile("(?:&#|<color:\\s*#|<#)([A-Fa-f0-9]{6})>?");

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            UpdateChecker checker = new UpdateChecker(this);
            String updateUrl = checker.updateCheck(
                    "https://raw.githubusercontent.com/destocore/ReportSystemTeleporter/refs/heads/master/.data/LastVersion.txt",
                    "https://github.com/destocore/ReportSystemTeleporter/releases/latest"
            );
            if (updateUrl != null) {
                getLogger().info("New version available! Download: " + updateUrl);
            }
        });
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public void onPluginMessageReceived(@NonNull String channel, @NonNull Player player, byte @NonNull [] message) {
        if (!channel.equals(CHANNEL)) return;

        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String adminName = in.readUTF();
        String targetName = in.readUTF();

        Player onlineAdmin = Bukkit.getPlayerExact(adminName);
        if (onlineAdmin != null && onlineAdmin.isOnline()) {
            setVanished(onlineAdmin, true);
            teleportToTarget(onlineAdmin, targetName);
            return;
        }

        pendingTeleports.put(adminName.toLowerCase(), targetName);
        Bukkit.getScheduler().runTaskLater(this, () -> pendingTeleports.remove(adminName.toLowerCase()), 200L);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        String targetName = pendingTeleports.remove(player.getName().toLowerCase());
        if (targetName != null) {
            event.setJoinMessage(null);
            setVanished(player, true);
            teleportToTarget(player, targetName);
            return;
        }

        if (!player.hasPermission("reportsystem.admin")) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.hasMetadata("vanished")) {
                    player.hidePlayer(this, online);
                }
            }
        }
    }

    private void setVanished(Player admin, boolean vanish) {
        if (vanish) {
            admin.setMetadata("vanished", new FixedMetadataValue(this, true));
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.hasPermission("reportsystem.admin")) {
                    online.hidePlayer(this, admin);
                }
            }
        } else {
            admin.removeMetadata("vanished", this);
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(this, admin);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("vanished")) {
            event.setQuitMessage(null);
            player.removeMetadata("vanished", this);
        }
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("vanished") && event.getNewGameMode() != GameMode.SPECTATOR) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (player.isOnline() && player.hasMetadata("vanished")) {
                    setVanished(player, false);

                    String rawJoin = getConfig().getString("messages.join", "&e%player% joined the game")
                            .replace("%player%", player.getName());


                    rawJoin = applyPlaceholders(player, rawJoin);

                    String finalJoinMsg = colorize(rawJoin).replaceAll("\\s{2,}", " ").trim();

                    Bukkit.broadcastMessage(finalJoinMsg);
                }
            }, 1L);
        }
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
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

        setVanished(admin, true);
        teleportToTarget(admin, args[0]);
        return true;
    }

    private void teleportToTarget(Player admin, String targetName) {
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            String msg = getMsg("messages.player-not-found", "&cPlayer %player% was not found on this server!")
                    .replace("%player%", targetName);
            admin.sendMessage(msg);
            return;
        }

        admin.setGameMode(GameMode.SPECTATOR);
        admin.teleport(target);

        String successMsg = getMsg("messages.teleported", "&aYou have been switched to Spectator mode and teleported to &e%player%")
                .replace("%player%", target.getName());
        admin.sendMessage(successMsg);
    }

    private String applyPlaceholders(Player player, String text) {
        if (player != null && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                Class<?> papiClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                Method setPlaceholders = papiClass.getMethod("setPlaceholders", Player.class, String.class);
                return (String) setPlaceholders.invoke(null, player, text);
            } catch (Exception ignored) {
            }
        }
        return text;
    }

    private String getMsg(String path, String def) {
        return colorize(getConfig().getString(path, def));
    }

    private String colorize(String raw) {
        if (raw == null || raw.isEmpty()) return "";

        Matcher matcher = HEX_PATTERN.matcher(raw);
        StringBuilder buffer = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder spigotHex = new StringBuilder("&x");
            for (char c : hex.toCharArray()) {
                spigotHex.append('&').append(c);
            }
            matcher.appendReplacement(buffer, spigotHex.toString());
        }
        matcher.appendTail(buffer);

        String parsed = buffer.toString()
                .replace("<black>", "&0").replace("<dark_blue>", "&1")
                .replace("<dark_green>", "&2").replace("<dark_aqua>", "&3")
                .replace("<dark_red>", "&4").replace("<dark_purple>", "&5")
                .replace("<gold>", "&6").replace("<gray>", "&7")
                .replace("<dark_gray>", "&8").replace("<blue>", "&9")
                .replace("<green>", "&a").replace("<aqua>", "&b")
                .replace("<red>", "&c").replace("<light_purple>", "&d")
                .replace("<yellow>", "&e").replace("<white>", "&f")
                .replace("<bold>", "&l").replace("<b>", "&l")
                .replace("<italic>", "&o").replace("<i>", "&o")
                .replace("<underlined>", "&n").replace("<u>", "&n")
                .replace("<strikethrough>", "&m").replace("<st>", "&m")
                .replace("<reset>", "&r").replace("<r>", "&r")
                .replaceAll("</[^>]+>", "&r");

        return ChatColor.translateAlternateColorCodes('&', parsed);
    }
}
