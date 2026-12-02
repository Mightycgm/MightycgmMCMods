# Mightycgm's Minecraft Mods

A collection of lightweight client-side utility mods for **Minecraft 1.20.1** and **1.21.1** across **Forge**, **Fabric**, and **NeoForge**.

---

## 1. Mob Highlight (`mobhighlight`)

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
| [1.20.1 Forge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.20.1/mobhighlight-1.20.1-forge-1.1.0.jar) | [1.20.1 Fabric](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.20.1/mobhighlight-1.20.1-fabric-1.1.0.jar) | [1.20.1 NeoForge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.20.1/mobhighlight-1.20.1-neoforge-1.1.0.jar) |
| [1.21.1 Forge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.21.1/mobhighlight-1.21.1-forge-1.1.0.jar) | [1.21.1 Fabric](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.21.1/mobhighlight-1.21.1-fabric-1.1.0.jar) | [1.21.1 NeoForge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/mob-highlight-1.21.1/mobhighlight-1.21.1-neoforge-1.1.0.jar) |

📁 Source: [`mob-highlight/`](./mob-highlight) · 📦 Releases: [1.20.1](https://github.com/Mightycgm/MightycgmMCMods/releases/tag/mob-highlight-1.20.1) · [1.21.1](https://github.com/Mightycgm/MightycgmMCMods/releases/tag/mob-highlight-1.21.1)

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
| [1.20.1 Forge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-forge-1.0.0.jar) | [1.20.1 Fabric](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-fabric-1.0.0.jar) | [1.20.1 NeoForge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.20.1/baritoneminegui-1.20.1-neoforge-1.0.0.jar) |
| [1.21.1 Forge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-forge-1.0.0.jar) | [1.21.1 Fabric](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-fabric-1.0.0.jar) | [1.21.1 NeoForge](https://github.com/Mightycgm/MightycgmMCMods/releases/download/baritone-mine-gui-1.21.1/baritoneminegui-1.21.1-neoforge-1.0.0.jar) |

📁 Source: [`baritone-mine-gui/`](./baritone-mine-gui) · 📦 Releases: [1.20.1](https://github.com/Mightycgm/MightycgmMCMods/releases/tag/baritone-mine-gui-1.20.1) · [1.21.1](https://github.com/Mightycgm/MightycgmMCMods/releases/tag/baritone-mine-gui-1.21.1)

---

## 3. Universal Enchants Unlocker (`tools/universal-enchants-unlocker`)

A one-click autorun utility for **Universal Enchants** that clears `"incompatible": []` across all enchantment `.json` configs in `config/universalenchants/`.

- **Quick Download:** [unlock_all_enchants.bat](https://raw.githubusercontent.com/Mightycgm/MightycgmMCMods/main/tools/universal-enchants-unlocker/unlock_all_enchants.bat) (Windows) · [unlock_all_enchants.py](https://raw.githubusercontent.com/Mightycgm/MightycgmMCMods/main/tools/universal-enchants-unlocker/unlock_all_enchants.py) (Python)
- **Usage:** Drop into `config/universalenchants/` and run! See [`tools/universal-enchants-unlocker/`](./tools/universal-enchants-unlocker)

---

## Building from Source

Each target has its own standalone Gradle project under `<mod>/<mc_version>/<loader>/`:
- **Minecraft 1.20.1** (Java 17): `gradle build`
- **Minecraft 1.21.1** (Java 21): `gradle build`
