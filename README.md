![Akropolis banner](https://i.postimg.cc/tCstD5Zy/Akropolis-banner-V2.png)

<div align="center">

**A lobby core plugin for modern Paper servers, forked from DeluxeHub.**

[![Build](https://img.shields.io/github/actions/workflow/status/devblook/akropolis/build.yml?style=for-the-badge&logo=github&color=1e2f45)](https://github.com/devblook/akropolis/actions/workflows/build.yml)
[![Modrinth downloads](https://img.shields.io/modrinth/dt/akropolis?style=for-the-badge&logo=modrinth&color=f2c811)](https://modrinth.com/plugin/akropolis)
[![GitHub downloads](https://img.shields.io/github/downloads/devblook/akropolis/total?style=for-the-badge&logo=github&color=1e2f45)](https://github.com/devblook/akropolis/releases)
[![Discord](https://img.shields.io/discord/1004083586326077512?style=for-the-badge&logo=discord&logoColor=white&label=discord&color=5865F2)](https://discord.gg/w438z8TKej)

[Modrinth](https://modrinth.com/plugin/akropolis) | [Releases](https://github.com/devblook/akropolis/releases) | [Discord](https://discord.gg/w438z8TKej) | [Report a bug](https://github.com/devblook/akropolis/issues/new?template=bug_report.yml) | [Request a feature](https://github.com/devblook/akropolis/issues/new?template=feature_request.yml)

</div>

Akropolis runs the lobby of a Minecraft network: what players see when they join, how they move around and how they get to your other servers. It keeps the proven features of its predecessor DeluxeHub and focuses on modernization and performance:

- [MiniMessage](https://docs.advntr.dev/minimessage/format.html) for every text, with gradients and any color
- The Paper API for speed and stability
- Current Java versions

| Scoreboard and tab list | Server selector |
|---|---|
| ![Lobby with scoreboard and tab list](https://cdn.modrinth.com/data/TSZZyvNu/images/a1f1504c2db14f43e1ebf00d2be7ec691b6d898c.png) | ![Server selector menu](https://cdn.modrinth.com/data/TSZZyvNu/images/a31c38dbd916780e294fea28c68483f1acd8ddaf.png) |

## Features

| Part of the lobby | Modules |
|---|---|
| Display | Scoreboard, tab list, name tags, holograms, chat and boss bar announcements |
| Movement | Double jump, launch pads, fly, riding other players |
| Joining | Join and quit messages, join events, lobby spawn, hotbar items, server selector menu |
| Chat | Group formats with cooldowns and emojis, chat lock, anti swear, command blocking |
| Protection | World protection, anti world downloader, disabled worlds |
| Extras | Vanish, fight mode, song player, your own commands |

Each module has its own section in `config.yml` and most can be switched off there. This is the launch pad:

```yaml
launchpad:
  enabled: true
  launch_power: 3.0
  launch_power_y: 1.0
  top_block: STONE_PRESSURE_PLATE
  bottom_block: REDSTONE_BLOCK
  actions:
    - "[SOUND] ENTITY_BAT_TAKEOFF"
```

Items, menus, join events and custom commands all share the same actions, such as `[MESSAGE]`, `[TITLE]`, `[ACTIONBAR]`, `[SOUND]`, `[EFFECT]`, `[GAMEMODE]` and `[CONSOLE]`.

![Chat formatted with MiniMessage](https://cdn.modrinth.com/data/TSZZyvNu/images/67243a15fe5b164830bfff51d53910c2e4cf6e44.png)

## Install

1. Download Akropolis from [Modrinth](https://modrinth.com/plugin/akropolis) or the [releases](https://github.com/devblook/akropolis/releases).
2. Put the jar in `plugins/` and restart the server.
3. Stand where players should arrive and run `/setlobby`.

> [!IMPORTANT]
> Akropolis needs [Paper](https://papermc.io/downloads/paper) 1.21 or newer, or a fork of it. For older versions, DeluxeHub may be the better fit.

[PlaceholderAPI](https://modrinth.com/plugin/placeholderapi), [MiniPlaceholders](https://modrinth.com/plugin/miniplaceholders), HeadDatabase and NoteBlockAPI are supported and optional. NoteBlockAPI is needed for the song player.

## Commands

| Command | What it does |
|---|---|
| `/akropolis`, `/akro` | Plugin help, reload and tools |
| `/lobby` | Teleport to the lobby |
| `/setlobby` | Set the lobby spawn |
| `/gamemode`, `/gm` | Change the game mode, also as `/gms`, `/gmc`, `/gma` and `/gmsp` |
| `/fly` | Toggle flying |
| `/vanish`, `/v` | Hide from other players |
| `/clearchat` | Clear the chat |
| `/lockchat`, `/lc` | Stop players from chatting |

The permissions start with `akropolis.command.`.

## Compile

```bash
./gradlew shadowJar
```

On Windows, use `gradlew.bat shadowJar`. The jar ends up in `build/libs/`.

## Contribute

Pull requests are welcome. Describe the feature or fix, and try to follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

## License

GNU General Public License v3.0, see [LICENSE](LICENSE).
