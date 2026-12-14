<p align="center">
  <img src="docs/banner.png" alt="TryCap" width="100%">
</p>

<p align="center">
  <img alt="Minecraft 1.21.11" src="https://img.shields.io/badge/Minecraft-1.21.11-3fb950?style=flat-square">
  <img alt="Fabric" src="https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square">
  <img alt="Client side" src="https://img.shields.io/badge/Side-client-3fe0d0?style=flat-square">
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square">
</p>

TryCap counts the dropped item stacks in every chunk around you and warns you before a farm reaches the per-chunk item cap. Once a chunk is full, new items are removed, so a farm that fills its chunk quietly loses output. TryCap shows you where that happens.

It runs on the client only. Nothing has to be installed on the server.

## Features

- **Live HUD** with the total stacks, the stacks in your chunk and the fullest chunk nearby, including its distance.
- **Chunk outlines** drawn in the world: orange when a chunk nears the cap, red when it is full. Three modes: off, near the limit, all chunks with items.
- **Alerts** in chat and as a sound when a chunk hits the cap, at most once a minute while it stays full.
- **Top list** of the five fullest chunks with their coordinates.
- Limit, warning threshold and HUD position are adjustable in game.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16 or newer for Minecraft 1.21.11.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11 and put it in your `mods` folder.
3. Download `trycap-1.0.0.jar` from the [latest release](../../releases/latest) and put it in the same `mods` folder.
4. Start the game.

## Usage

The command is `/stacks` (or `/trycap`).

| Command | What it does |
| --- | --- |
| `/stacks` | Shows the totals and the command list |
| `/stacks hud` | Turns the HUD on or off |
| `/stacks outline` | Cycles the chunk outlines: off, near limit, all chunks |
| `/stacks sound` | Turns the alert sound on or off |
| `/stacks chat` | Turns the chat alert on or off |
| `/stacks limit <n>` | Sets the item limit per chunk (default 108) |
| `/stacks warn <percent>` | Sets where the warning starts (default 85%) |
| `/stacks top` | Lists the five fullest chunks |
| `/stacks pos <x> <y>` | Moves the HUD |

Two key binds are available under Options > Controls > TryCap. Both are unbound by default: toggle the HUD and cycle the chunk outlines.

## Configuration

Settings are saved to `config/trycap.properties` whenever you change them with a command.

| Key | Default | Meaning |
| --- | --- | --- |
| `limit` | `108` | Item stacks per chunk that count as full |
| `warnPercent` | `85` | Share of the limit where the warning starts |
| `hud` | `true` | Show the HUD |
| `outline` | `1` | `0` off, `1` near limit, `2` all chunks |
| `sound` | `true` | Play the alert sound |
| `chat` | `true` | Send the chat alert |
| `hudX`, `hudY` | `4`, `16` | HUD position in pixels |

## Good to know

- TryCap counts the item entities your client has loaded, so it only sees chunks inside your render distance.
- A stack is one dropped item entity, not one item. Ten dropped items in one stack count once.
- The mod cannot read the real limit from a server. The default of 108 matches TrySMP. If your server uses another value, set it with `/stacks limit`.
- TryCap is not affiliated with TrySMP.

## Building

You need JDK 25.

```
git clone https://github.com/optimusl77/TryCap.git
cd TryCap
./gradlew build
```

The jar ends up in `build/libs`. To copy it into a mods folder after every build, create a `local.properties` next to `build.gradle`:

```
installDir=/path/to/.minecraft/mods
```

`buildDir=<path>` in the same file moves the build output, for example out of a synced folder. The file is not committed.

## License

[MIT](LICENSE)
