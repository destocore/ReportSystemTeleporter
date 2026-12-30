# 👁️ ReportSystemTeleporter
[![GPLv3](https://img.shields.io/badge/License-GPL-yellow.svg)](https://github.com/destocore/ReportSystemTeleporter/blob/master/LICENSE)

# 📖 Язык
**RU-RU** (Текущий)

[EN-UK](https://github.com/destocore/ReportSystemTeleporter/blob/master/README.md)
---

>[!IMPORTANT]
>**ReportSystemTeleporter** — это лёгкий вспомогательный плагин для игровых серверов, работающий в связке с **[ReportSystem (Velocity)](https://github.com/destocore/ReportSystem)**.
>
>Модуль отвечает за перевод модератора в режим наблюдателя (`GameMode.SPECTATOR`) и мгновенную телепортацию к нарушителю после перехода на нужный сервер с прокси Velocity.

---

## ⚙️ Принцип работы
1. Модератор нажимает кнопку **[Телепортироваться]** в меню `/reports <игрок>` на прокси Velocity.
2. Velocity автоматически переводит модератора на сервер нарушителя (если он находится на другом сервере сети).
3. **ReportSystemTeleporter** переключает модератора в режим **Spectator** и телепортирует прямо к игроку.

---

## 📋 Команды и права

| Команда | Аргументы | Описание | Право |
| :--- | :--- | :--- | :--- |
| `/stp` | `<игрок>` | Включить режим наблюдателя и телепортироваться к игроку. | `reportsystem.admin` |

---

## ⚙️ Спецификация конфигурации

Файл конфигурации создаётся по пути: `plugins/ReportSystemTeleporter/config.yml`

| Параметр | Тип данных | Описание | По умолчанию |
| :--- | :---: | :--- | :--- |
| `messages.no-permission` | `String` | Сообщение при отсутствии права `reportsystem.admin`. | `"&cYou do not have permission to do that!"` |
| `messages.specify-player` | `String` | Ошибка при вводе `/stp` без указания ника игрока. | `"&cPlease specify a player!"` |
| `messages.player-not-found` | `String` | Уведомление, если игрок `%player%` не найден на текущем сервере. | `"&cPlayer %player% was not found on this server!"` |
| `messages.teleported` | `String` | Сообщение об успешной телепортации в режиме наблюдателя. | `"&aYou have been switched to Spectator mode and teleported to &e%player%"` |
| `settings.auto-check-update` | `boolean` | Включает автоматическую фоновую проверку обновлений при запуске прокси. | `true` |

---

## ⚡ Быстрый старт и установка
1. Убедитесь, что на прокси **Velocity** установлен основной плагин **[ReportSystem](https://github.com/destocore/ReportSystem)** и в его `config.yml` включено `settings.teleport-enabled: true`.
2. Скачайте `ReportSystemTeleporter.jar` из раздела [Releases](https://github.com/destocore/ReportSystemTeleporter/releases).
3. Поместите JAR-файл в папку `plugins/` всех игровых серверов (Lobby, Survival и др.).
4. Перезапустите игровые серверы и выдайте модераторам право `reportsystem.admin`.
