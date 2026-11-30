# JoinLeaveWebhook

A tiny Paper/Spigot plugin that sends **Discord Webhook** alerts when players **join** or **leave** your Minecraft server — **no bot token required**.

- ✅ Pure **webhook** (safer + simpler than a bot)
- ✅ Works on **Paper/Spigot 1.21.x** (can be compiled for 1.20.6+)
- ✅ Lightweight: one class, no external libs
- ✅ Optional **embeds** with titles/colors

---

## ✨ Features

- Posts a message (or embed) to your Discord channel when a player:
  - joins the server (`PlayerJoinEvent`)
  - leaves the server (`PlayerQuitEvent`)
- Customizable content, usernames, and avatar
- Minimal footprint, uses Java 17 `HttpClient`

---


## ⚙️ Requirements

- **Java 17+**
- **Maven**
- **Paper/Spigot 1.21.x** (or compile against **1.20.6** for wider support)

---

## 🔧 Configuration

After first run, a config file is generated at: plugins/JoinLeaveWebhook/config.yml


### `config.yml` options

| Key | Type | Default | Description |
|---|---|---:|---|
| `webhook_url` | string | `""` | Your Discord **webhook URL**. Required. |
| `join_message` | string | `✅ **{player}** joined the server.` | Player join template. Vars: `{player}`, `{uuid}` |
| `leave_message` | string | `❌ **{player}** left the server.` | Player leave template. Vars: `{player}`, `{uuid}` |
| `death_message_prefix` | string | `💀 ` | Player death prefix. |
| `death_message_player` | string | `**{player}**` | Player death name template. Vars: `{player}`, `{uuid}` |
| `advancement_message` | string | `🎉 **{player}** made the advancement **{content}**.` | Player advancement template. Vars: `{player}`, `{uuid}` |
| `webhook_username` | string | `Minecraft Alerts` | Display name for the webhook sender. Vars: `{player}`, `{uuid}` |
| `webhook_avatar_url` | string | `""` | Optional avatar URL for the webhook sender. Vars: `{player}`, `{uuid}` |
| `use_embed` | boolean | `false` | Send as a Discord **embed** instead of plain content |
| `embed_title_join` | string | `Player Joined` | Embed title for joins |
| `embed_title_leave` | string | `Player Left` | Embed title for leaves |
| `embed_title_death` | string | `Player Died` | Embed title for deaths |
| `embed_title_advancement` | string | `Player Advancement` | Embed title for advancements |
| `embed_color_join` | int | `65280` | Embed color (decimal RGB, e.g. `65280` = `0x00FF00`) |
| `embed_color_leave` | int | `16711680` | Embed color (decimal RGB, e.g. `16711680` = `0xFF0000`) |
| `embed_color_death` | int | `0` | Embed color (decimal RGB, e.g. `0` = `0x000000`) |
| `embed_color_leave` | int | `255` | Embed color (decimal RGB, e.g. `16711680` = `0x0000FF`) |
| `suppress_notifications_join` | boolean | `false` | Send join messages silently (no push/desktop notification) |
| `suppress_notifications_leave` | boolean | `false` | Send leave messages silently (no push/desktop notification) |
| `suppress_notifications_death` | boolean | `false` | Send death messages silently (no push/desktop notification) |
| `suppress_notifications_advancement` | boolean | `false` | Send advancement messages silently (no push/desktop notification) |
| `events.on_join` | boolean | `true` | Toggle join events |
| `events.on_leave` | boolean | `true` | Toggle leave events |
| `events.on_death` | boolean | `true` | Toggle death events |
| `events.on_advancement` | boolean | `true` | Toggle advancement events |
| `events.pvp_only_death` | boolean | `true` | Send only pvp death messages |

> Treat `webhook_url` like a **password**. Do not commit it to git.

---

## 🧪 Quick Start

1. **Create a Discord Webhook**  
   Discord channel → *Edit Channel* → *Integrations* → *Webhooks* → *New Webhook* → copy the URL.

2. **Add the plugin**
   Copy JoinLeaveWebhook-1.0.0.jar to plugins folder

3. **Start Server**
   This will create a config file at: plugins/JoinLeaveWebhook/config.yml

4. **Update Webhook and other configuration accordingly**
   Paste your webhook URL after webhook_url and save it

5. **Restart the server**
   You are good to go!
