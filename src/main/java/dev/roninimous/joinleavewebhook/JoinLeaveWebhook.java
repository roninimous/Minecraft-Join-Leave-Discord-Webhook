package dev.roninimous.joinleavewebhook;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class JoinLeaveWebhook extends JavaPlugin implements Listener {

	private HttpClient http;
	private String webhookUrl;
	private String joinTemplate;
	private String leaveTemplate;
	private String deathMessagePrefix;
	private String deathMessagePlayer;
	private String advancementTemplate;
	private String webhookUsername;
	private String webhookAvatar;
	private boolean useEmbed;
	private String embedTitleJoin;
	private String embedTitleLeave;
	private String embedTitleDeath;
	private String embedTitleAdvancement;
	private int embedColorJoin;
	private int embedColorLeave;
	private int embedColorDeath;
	private int embedColorAdvancement;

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

		webhookUrl = cfg.getString("webhook_url", "");
		joinTemplate = cfg.getString("join_message", "✅ **{player}** joined the server.");
		leaveTemplate = cfg.getString("leave_message", "❌ **{player}** left the server.");
		deathMessagePrefix = cfg.getString("leave_message", "💀 ");
		deathMessagePlayer = cfg.getString("death_message_player_bold", "**{player}**");
		advancementTemplate = cfg.getString("advancement_message", "🎉 **{player}** made the advancement **{content}**");
		webhookUsername = cfg.getString("webhook_username", "Minecraft Alerts");
		webhookAvatar = cfg.getString("webhook_avatar_url", "");
		
		// Embed toggles
		useEmbed = cfg.getBoolean("use_embed", true);
		embedTitleJoin = cfg.getString("embed_title_join", "Player Joined");
		embedTitleLeave = cfg.getString("embed_title_leave", "Player Left");
		embedTitleDeath = cfg.getString("embed_color_death", "Player Died");
		embedTitleAdvancement = cfg.getString("embed_title_advancement", "Player Advancement");
		embedColorJoin = cfg.getInt("embed_color_join", 0x00FF00);
		embedColorLeave = cfg.getInt("embed_color_leave", 0xFF0000);
		embedColorDeath = cfg.getInt("embed_color_death", 0x000000);
		embedColorAdvancement = cfg.getInt("embed_color_advancement", 0x0000FF);

		// Event toggles
		evJoin = cfg.getBoolean("events.on_join", true);
		evLeave = cfg.getBoolean("events.on_leave", true);
		evDeath = cfg.getBoolean("events.on_death", true);
		evAdvancement = cfg.getBoolean("events.on_advancement", true);
		pvpOnlyDeath = cfg.getBoolean("events.pvp_only_death", false);

		if (webhookUrl == null || webhookUrl.isBlank()) {
			getLogger().severe("No webhook_url set in config.yml. Disabling plugin.");
			Bukkit.getPluginManager().disablePlugin(this);
			return;
		}

		http = HttpClient.newHttpClient();
		Bukkit.getPluginManager().registerEvents(this, this);
		getLogger().info("JoinLeaveWebhook enabled with toggles: join=%s, leave=%s, death=%s, adv=%s, pvpOnlyDeath=%s".formatted(evJoin, evLeave, evDeath,
				evAdvancement, pvpOnlyDeath));
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent e) {
		if (!evJoin)
			return;
		String name = e.getPlayer().getName();
		String uuid = e.getPlayer().getUniqueId().toString();
		String content = format(joinTemplate, name, uuid);
		post(buildPayload(embedTitleJoin, content, embedColorJoin, name, uuid));
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		if (!evLeave)
			return;
		String name = e.getPlayer().getName();
		String uuid = e.getPlayer().getUniqueId().toString();
		String content = format(leaveTemplate, name, uuid);
		post(buildPayload(embedTitleLeave, content, embedColorLeave, name, uuid));
	}

	@EventHandler
	public void onDeath(PlayerDeathEvent e) {
		if (!evDeath)
			return;

		// If pvpOnlyDeath==true, only send when killer is a player
		if (pvpOnlyDeath && e.getEntity().getKiller() == null) {
			return;
		}

		String name = e.getPlayer().getName();
		String uuid = e.getPlayer().getUniqueId().toString();

		@SuppressWarnings("deprecation")
		String msg = e.getDeathMessage(); // already nicely formatted by the server
		msg = msg.replace(name, format(deathMessagePlayer, name, uuid));
		msg = escapeDiscordMentions(deathMessagePrefix + msg);
		if (msg != null && !msg.isBlank()) {
			post(buildPayload(embedTitleDeath, msg, embedColorDeath, name, uuid));
		}
	}

	@EventHandler
	public void onAdvancement(PlayerAdvancementDoneEvent e) {
		if (!evAdvancement)
			return;

		// Filter out recipe advancements (no display component)
		if (e.getAdvancement().getDisplay() == null) {
			return;
		}

		// Human-readable title from the Advancement display (Adventure component)
		String title = PlainTextComponentSerializer.plainText().serialize(e.getAdvancement().getDisplay().title());
		String name = e.getPlayer().getName();
		String uuid = e.getPlayer().getUniqueId().toString();
		String content = format(advancementTemplate, name, uuid, title);
		post(buildPayload(embedTitleAdvancement, content, embedColorAdvancement, name, uuid));
	}

	private String format(String template, String name, String uuid, String content) {
		return template.replace("{player}", name).replace("{uuid}", uuid).replace("{content}", content);
	}

	private String format(String template, String name, String uuid) {
		return template.replace("{player}", name).replace("{uuid}", uuid);
	}
	
	private String buildPayload(String title, String content, int color, String name, String uuid) {
		String username = escapeJson(nullToEmpty(webhookUsername));
		String avatar = escapeJson(nullToEmpty(webhookAvatar));
		content = escapeJson(content);

		username = format(username, name, uuid);
		avatar = format(avatar, name, uuid);
		if (!useEmbed) {
			StringBuilder sb = new StringBuilder();
			sb.append("{\"content\":\"").append(content).append("\"");
			if (!username.isBlank())
				sb.append(",\"username\":\"").append(username).append("\"");
			if (!avatar.isBlank())
				sb.append(",\"avatar_url\":\"").append(avatar).append("\"");
			sb.append("}");
			return sb.toString();
		}

		StringBuilder sb = new StringBuilder();
		sb.append("{");
		if (!username.isBlank())
			sb.append("\"username\":\"").append(username).append("\",");
		if (!avatar.isBlank())
			sb.append("\"avatar_url\":\"").append(avatar).append("\",");
		sb.append("\"embeds\":[{").append("\"title\":\"").append(title).append("\",").append("\"description\":\"").append(content).append("\",")
				.append("\"color\":").append(color).append("}]").append("}");
		return sb.toString();
	}

	private String escapeJson(String s) {
		return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
	}

	private String nullToEmpty(String s) {
		return (s == null) ? "" : s;
	}

	private void post(String json) {
		try {
			HttpRequest req = HttpRequest.newBuilder(URI.create(webhookUrl)).header("Content-Type", "application/json; charset=utf-8")
					.POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
			http.sendAsync(req, HttpResponse.BodyHandlers.discarding()).exceptionally(ex -> {
				getLogger().warning("Webhook error: " + ex.getMessage());
				return null;
			});
		} catch (Exception ex) {
			getLogger().warning("Failed to send webhook: " + ex.getMessage());
		}
	}

	// Prevent @everyone/@here leaks from server-provided messages
	private String escapeDiscordMentions(String s) {
		return s.replace("@everyone", "@\u200Beveryone").replace("@here", "@\u200Bhere");
	}
}
