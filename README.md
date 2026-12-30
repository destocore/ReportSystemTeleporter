# 👁️ ReportSystemTeleporter
[![GPLv3](https://img.shields.io/badge/License-GPL-yellow.svg)](https://github.com/destocore/ReportSystemTeleporter/blob/master/LICENSE)

# 📖 Language
**EN-UK** (Current)

[RU-RU](https://github.com/destocore/ReportSystemTeleporter/blob/master/lang/ru-ru.md)

---

>[!IMPORTANT]
>**ReportSystemTeleporter** is a lightweight backend companion plugin for **[ReportSystem (Velocity)](https://github.com/destocore/ReportSystem)**.
>
>It acts as a server-side execution handler that switches staff members into `GameMode.SPECTATOR` and teleports them directly to reported players upon cross-server transfer from the Velocity proxy.

---

## ⚙️ Workflow Architecture
1. A moderator clicks **[Teleport]** in the `/reports <player>` menu on the Velocity proxy.
2. Velocity transfers the moderator to the target player's backend server (if they are on a different node).
3. **ReportSystemTeleporter** intercepts the teleport request, switches the moderator to **Spectator mode**, and teleports them to the target player.

---

## 📋 Commands & Permissions

| Command | Arguments | Description | Permission Node |
| :--- | :--- | :--- | :--- |
| `/stp` | `<player>` | Switch to Spectator mode and teleport to an online player. | `reportsystem.admin` |

---

## ⚙️ Configuration Specification

The configuration file generates automatically at: `plugins/ReportSystemTeleporter/config.yml`

| Parameter | Data Type | Description | Default |
| :--- | :---: | :--- | :--- |
| `messages.no-permission` | `String` | Message sent when a player lacks `reportsystem.admin`. | `"&cYou do not have permission to do that!"` |
| `messages.specify-player` | `String` | Error message when `/stp` is executed without arguments. | `"&cPlease specify a player!"` |
| `messages.player-not-found` | `String` | Notification when `%player%` is offline on the current server. | `"&cPlayer %player% was not found on this server!"` |
| `messages.teleported` | `String` | Confirmation message sent upon successful Spectator teleportation. | `"&aYou have been switched to Spectator mode and teleported to &e%player%"` |
| `settings.auto-check-update` | `boolean` | Enables automatic asynchronous update checks on proxy startup. | `true` |

---

## ⚡ Quick Start & Deployment
1. Ensure **[ReportSystem](https://github.com/destocore/ReportSystem)** is installed on your **Velocity** proxy with `settings.teleport-enabled: true` in `config.yml`.
2. Download `ReportSystemTeleporter.jar` from the [Releases](https://github.com/destocore/ReportSystemTeleporter/releases) page.
3. Place the JAR file into the `plugins/` folder of all backend servers (Lobby, Survival, Minigames, etc.).
4. Restart your backend servers and grant `reportsystem.admin` to your staff members.