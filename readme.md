# JoinLeaveWebhook

A tiny Paper plugin that sends **Discord Webhook** alerts when players **join**, **leave**, **die**, or **earn an advancement** on your Minecraft server — **no bot token required**.

- ✅ Pure **webhook** (safer + simpler than a bot)
- ✅ Built for **Paper 26.2** (Minecraft's new year-based versioning)
- ✅ Lightweight: one class, no external libs
- ✅ Optional **embeds** with titles/colors

---

## ✨ Features

- Posts a message (or embed) to your Discord channel when a player:
  - joins the server (`PlayerJoinEvent`)
  - leaves the server (`PlayerQuitEvent`)
  - dies (`PlayerDeathEvent`) — optionally PvP-only
  - completes an advancement (`PlayerAdvancementDoneEvent`)
- Every event can be toggled on/off in `config.yml`
- Customizable content, usernames, and avatar
- Minimal footprint, uses the JDK `HttpClient`
- Strips `@everyone` / `@here` out of server-generated messages

---


## ⚙️ Requirements

- **Java 25** (required by Paper 26.1+)
- **Maven**
- **Paper 26.2** — build against `paper-api:26.2.build.116-stable`

> Running an older server? Minecraft 1.21.11 and below use the previous versioning scheme.
> Check out the `1.0.0` tag and build it against `paper-api:1.21.x-R0.1-SNAPSHOT` with Java 21 instead.

### Building

```
mvn clean package
```

The jar lands in `target/JoinLeaveWebhook-1.1.0.jar`.

---

## 🔧 Configuration

After first run, a config file is generated at: plugins/JoinLeaveWebhook/config.yml


### `config.yml` options

| Key | Type | Default | Description |
|---|---|---:|---|
| `webhook_url` | string | `""` | Your Discord **webhook URL**. Required. |
| `join_message` | string | `✅ **{player}** joined the server.` | Plain text template. Vars: `{player}`, `{uuid}` |
| `leave_message` | string | `❌ **{player}** left the server.` | Plain text template. Vars: `{player}`, `{uuid}` |
| `webhook_username` | string | `Minecraft Alerts` | Display name for the webhook sender |
| `webhook_avatar_url` | string | `""` | Optional avatar URL for the webhook sender |
| `use_embed` | boolean | `false` | Send as a Discord **embed** instead of plain content |
| `embed_title_join` | string | `Player Joined` | Embed title for joins |
| `embed_title_leave` | string | `Player Left` | Embed title for leaves |
| `embed_color_join` | int | `65280` | Embed color (decimal RGB, e.g. `65280` = `0x00FF00`) |
| `embed_color_leave` | int | `16711680` | Embed color (decimal RGB, e.g. `16711680` = `0xFF0000`) |
| `events.on_join` | boolean | `true` | Send a message when a player joins |
| `events.on_leave` | boolean | `true` | Send a message when a player leaves |
| `events.on_death` | boolean | `true` | Send a message when a player dies |
| `events.on_advancement` | boolean | `true` | Send a message when a player earns an advancement |
| `events.pvp_only_death` | boolean | `false` | Only report deaths caused by another player |

> Treat `webhook_url` like a **password**. Do not commit it to git.

---

## 🧪 Quick Start

1. **Create a Discord Webhook**  
   Discord channel → *Edit Channel* → *Integrations* → *Webhooks* → *New Webhook* → copy the URL.

2. **Add the plugin**
   Copy JoinLeaveWebhook-1.1.0.jar to plugins folder

3. **Start Server**
   This will create a config file at: plugins/JoinLeaveWebhook/config.yml

4. **Update Webhook and other configuration accordingly**
   Paste your webhook URL after webhook_url and save it

5. **Restart the server**
   You are good to go!
