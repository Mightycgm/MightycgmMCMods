# Mightycgm's Minecraft Mods

A collection of lightweight client-side utility mods for **Minecraft 1.20.1** and **1.21.1** across **Forge**, **Fabric**, and **NeoForge**.

---

## 1. Simple Highlight (`simpehighlight`)

A lightweight client-side entity highlighter with an in-game GUI, customizable detection range, and strict entity whitelist.

- **Supported Versions:** `1.20.1, 1.21.1 | Forge & Fabric & NeoForge`
- **Keybinds:** `H` (Toggle Highlight) · `Y` (Open Highlight GUI)
- **Features:**
  - Toggle entity glowing highlight with a single keybind (`H` by default)
  - In-game configuration & entity whitelist GUI (`Y` by default)
  - Browse and search all registered mobs/entities across all installed mods
  - Supports exact entity IDs (`minecraft:cow`), mod wildcards (`cataclysm:*`), players, and custom-named entities
  - Configurable detection range (`1` – `256` blocks)
  - Multi-language support (`en_us`, `th_th`)

**Quick download links:**

| Forge | Fabric | NeoForge |
| :--- | :--- | :--- |
| [1.20.1 Forge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.20.1/simplehighlight-1.20.1-forge-1.1.0.jar) | [1.20.1 Fabric](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.20.1/simplehighlight-1.20.1-fabric-1.1.0.jar) | [1.20.1 NeoForge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.20.1/simplehighlight-1.20.1-neoforge-1.1.0.jar) |
| [1.21.1 Forge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.21.1/simplehighlight-1.21.1-forge-1.1.0.jar) | [1.21.1 Fabric](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.21.1/simplehighlight-1.21.1-fabric-1.1.0.jar) | [1.21.1 NeoForge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/simple-highlight-1.21.1/simplehighlight-1.21.1-neoforge-1.1.0.jar) |

📁 Source: [`simple-highlight/`](./simple-highlight) · 📦 Releases: [1.20.1](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/tag/simple-highlight-1.20.1) · [1.21.1](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/tag/simple-highlight-1.21.1)

---

## 2. Baritone Mine GUI (`baritoneminegui`)

A client-side graphical interface for Baritone's `#mine` command supporting all vanilla and modded blocks.

- **Supported Versions:** `1.20.1, 1.21.1 | Forge & Fabric & NeoForge`
- **Keybind:** `-` (`MINUS`, Open Baritone Mine GUI)
- **Requirement:** [Baritone](https://github.com/cabaletta/baritone) installed on the matching Minecraft version and mod loader
- **Features:**
  - Displays block icons, names, and full registry IDs (`modid:block_name`) across all installed mods
  - Search by block name or mod ID (e.g., `diamond`, `terramity`)
  - Multi-select blocks, **All Blocks** / **Selected** tabs, and **Add Targeted Block**
  - Persists selected blocks in `config/baritoneminegui_selected.txt`
  - One-click **Start Mining** / **Stop Mining**

**Quick download links:**

| Forge | Fabric | NeoForge |
| :--- | :--- | :--- |
| [1.20.1 Forge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-forge-1.0.0.jar) | [1.20.1 Fabric](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-fabric-1.0.0.jar) | [1.20.1 NeoForge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-neoforge-1.0.0.jar) |
| [1.21.1 Forge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-forge-1.0.0.jar) | [1.21.1 Fabric](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-fabric-1.0.0.jar) | [1.21.1 NeoForge](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-neoforge-1.0.0.jar) |

📁 Source: [`baritone-mine-gui/`](./baritone-mine-gui) · 📦 Releases: [1.20.1](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/tag/baritone-mine-gui-1.20.1) · [1.21.1](https://github.com/Mightycgm/Mightycgm-s-Minecraft-Mods/releases/tag/baritone-mine-gui-1.21.1)

---

## Building from Source

Each target has its own standalone Gradle project under `<mod>/<mc_version>/<loader>/`:
- **Minecraft 1.20.1** (Java 17): `gradle build`
- **Minecraft 1.21.1** (Java 21): `gradle build`
