package dev.roninimous.joinleavewebhook;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class JoinLeaveWebhook extends JavaPlugin implements Listener {
    private HttpClient http;
    private String webhookUrl;
    private String joinTemplate;
    private String leaveTemplate;
    private String webhookUsername;
    private String webhookAvatar;
    private boolean useEmbed;
    private String embedTitleJoin;
    private String embedTitleLeave;
    private int embedColorJoin;
    private int embedColorLeave;

    // Event toggles
    private boolean evJoin;
    private boolean evLeave;
    private boolean evDeath;
    private boolean evAdvancement;
    private boolean pvpOnlyDeath;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        FileConfiguration cfg = getConfig();

        webhookUrl       = cfg.getString("webhook_url", "");
        joinTemplate     = cfg.getString("join_message",  "✅ **{player}** joined the server.");
        leaveTemplate    = cfg.getString("leave_message", "❌ **{player}** left the server.");
        webhookUsername  = cfg.getString("webhook_username", "Minecraft Alerts");
        webhookAvatar    = cfg.getString("webhook_avatar_url", "");
        useEmbed         = cfg.getBoolean("use_embed", false);
        embedTitleJoin   = cfg.getString("embed_title_join", "Player Joined");
        embedTitleLeave  = cfg.getString("embed_title_leave", "Player Left");
        embedColorJoin   = cfg.getInt("embed_color_join", 0x00FF00);
        embedColorLeave  = cfg.getInt("embed_color_leave", 0xFF0000);

        // Event toggles
        evJoin        = cfg.getBoolean("events.on_join", true);
        evLeave       = cfg.getBoolean("events.on_leave", true);
        evDeath       = cfg.getBoolean("events.on_death", true);
        evAdvancement = cfg.getBoolean("events.on_advancement", true);
        pvpOnlyDeath  = cfg.getBoolean("events.pvp_only_death", false);

        if (webhookUrl == null || webhookUrl.isBlank()) {
            getLogger().severe("No webhook_url set in config.yml. Disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        http = HttpClient.newHttpClient();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("JoinLeaveWebhook enabled with toggles: " +
                "join=" + evJoin + ", leave=" + evLeave + ", death=" + evDeath +
                ", adv=" + evAdvancement + ", pvpOnlyDeath=" + pvpOnlyDeath);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!evJoin) return;
        String content = format(joinTemplate, e.getPlayer().getName(), e.getPlayer().getUniqueId().toString());
        post(buildPayload(content, true));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        if (!evLeave) return;
        String content = format(leaveTemplate, e.getPlayer().getName(), e.getPlayer().getUniqueId().toString());
        post(buildPayload(content, false));
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!evDeath) return;

        // If pvpOnlyDeath==true, only send when killer is a player
        if (pvpOnlyDeath && e.getEntity().getKiller() == null) return;

        String msg = e.getDeathMessage(); // already nicely formatted by the server
        if (msg != null && !msg.isBlank()) {
            post(buildPayload("☠️ " + escapeDiscordMentions(msg), false));
        }
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent e) {
        if (!evAdvancement) return;

        // Filter out recipe advancements (no display component)
        if (e.getAdvancement().getDisplay() == null) return;

        // Human-readable title from the Advancement display (Adventure component)
        String title = PlainTextComponentSerializer.plainText().serialize(
                e.getAdvancement().getDisplay().title()
        );
        String player = e.getPlayer().getName();
        String msg = "🎉 " + player + " has made the advancement **" + title + "**!";
        post(buildPayload(msg, true));
    }

    private String format(String template, String name, String uuid) {
        return template.replace("{player}", name).replace("{uuid}", uuid);
    }

    private String buildPayload(String content, boolean isJoinLike) {
        String username = escapeJson(nullToEmpty(webhookUsername));
        String avatar   = escapeJson(nullToEmpty(webhookAvatar));
        content         = escapeJson(content);

        if (!useEmbed) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"content\":\"").append(content).append("\"");
            if (!username.isBlank()) sb.append(",\"username\":\"").append(username).append("\"");
            if (!avatar.isBlank())   sb.append(",\"avatar_url\":\"").append(avatar).append("\"");
            sb.append("}");
            return sb.toString();
        }

        String title = escapeJson(isJoinLike ? embedTitleJoin : embedTitleLeave);
        int color    = isJoinLike ? embedColorJoin : embedColorLeave;

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        if (!username.isBlank()) sb.append("\"username\":\"").append(username).append("\",");
        if (!avatar.isBlank())   sb.append("\"avatar_url\":\"").append(avatar).append("\",");
        sb.append("\"embeds\":[{")
          .append("\"title\":\"").append(title).append("\",")
          .append("\"description\":\"").append(content).append("\",")
          .append("\"color\":").append(color)
          .append("}]")
          .append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String nullToEmpty(String s) { return (s == null) ? "" : s; }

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

    // Prevent @everyone/@here leaks from server-provided messages
    private String escapeDiscordMentions(String s) {
        return s.replace("@everyone", "@\u200Beveryone")
                .replace("@here", "@\u200Bhere");
    }
}
