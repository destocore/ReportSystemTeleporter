package me.AnursHUB.reportSystemTeleporter;

import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class UpdateChecker {

    private final JavaPlugin plugin;

    public UpdateChecker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String updateCheck(String url2vers, String url2Update) {
        if (!plugin.getConfig().getBoolean("settings.auto-check-update", true)) {
            return null;
        }

        String currentVersion = plugin.getDescription().getVersion();

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url2vers))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> get = client.send(req, HttpResponse.BodyHandlers.ofString());

            if (get.statusCode() == 200) {
                String latestVersion = get.body().trim();
                if (!currentVersion.equalsIgnoreCase(latestVersion)) {
                    return url2Update;
                }
            } else {
                plugin.getLogger().warning("Update check failed. HTTP " + get.statusCode());
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Update check failed: " + e.getMessage());
        }
        return null;
    }
}
