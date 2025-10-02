package dev.roninimous.joinleavewebhook;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class JoinLeaveWebhook extends JavaPlugin implements Listener {
    private HttpClient http;
    private String webhookUrl;
    private String joinTemplate;
    private String leaveTemplate;
    private String webhookUsername;
    private String webhookAvatar;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        FileConfiguration cfg = getConfig();
        webhookUrl = cfg.getString("webhook_url", "");
        joinTemplate = cfg.getString("join_message", "✅ **{player}** joined the server.");
        leaveTemplate = cfg.getString("leave_message", "❌ **{player}** left the server.");
        webhookUsername = cfg.getString("webhook_username", "Minecraft Alerts");
        webhookAvatar = cfg.getString("webhook_avatar_url", "");

        if (webhookUrl == null || webhookUrl.isBlank()) {
            getLogger().severe("No webhook_url set in config.yml. Disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        http = HttpClient.newHttpClient();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("JoinLeaveWebhook enabled.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        String body = payload(format(joinTemplate, e.getPlayer().getName(), e.getPlayer().getUniqueId().toString()));
        post(body);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        String body = payload(format(leaveTemplate, e.getPlayer().getName(), e.getPlayer().getUniqueId().toString()));
        post(body);
    }

    private String format(String template, String name, String uuid) {
        return template.replace("{player}", name).replace("{uuid}", uuid);
    }

    private String payload(String content) {
        // Minimal JSON payload for Discord webhook
        String username = escapeJson(webhookUsername);
        String avatar = escapeJson(webhookAvatar);
        content = escapeJson(content);
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"content\":\"").append(content).append("\"");
        if (!username.isBlank()) sb.append(",\"username\":\"").append(username).append("\"");
        if (!avatar.isBlank()) sb.append(",\"avatar_url\":\"").append(avatar).append("\"");
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private void post(String json) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(webhookUrl))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();
            http.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                .exceptionally(ex -> { getLogger().warning("Webhook error: " + ex.getMessage()); return null; });
        } catch (Exception ex) {
            getLogger().warning("Failed to send webhook: " + ex.getMessage());
        }
    }
}
