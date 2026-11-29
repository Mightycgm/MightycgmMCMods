# Mightycgm's Minecraft Mods

A collection of lightweight client-side utility mods for **Minecraft 1.20.1** and **1.21.1** across **Forge**, **Fabric**, and **NeoForge**.

---

## Mods Included

### 1. Simple Highlight (`simpehighlight`)
A lightweight client-side entity highlighter with an in-game GUI and customizable filter & range.

- **Supported Versions:** `1.20.1, 1.21.1 | Forge & Fabric & NeoForge`
- **Features:**
  - Toggle entity glowing highlight with a single keybind (`H` by default)
  - In-game configuration & entity whitelist GUI (`Y` by default)
  - Browse all registered mobs/entities across all installed mods with search
  - Supports exact entity IDs (`minecraft:cow`), mod wildcards (`cataclysm:*`), players, and custom-named entities
  - Configurable detection range (`1` – `256` blocks)
  - Multi-language support (`en_us`, `th_th`, `ru_ru`)

📁 Source: [`simple-highlight/`](./simple-highlight)

---

### 2. Baritone Mine GUI (`baritoneminegui`)
A client-side graphical interface for Baritone's `#mine` command supporting all vanilla and modded blocks.

- **Supported Versions:** `1.20.1, 1.21.1 | Forge & Fabric & NeoForge`
- **Requirement:** [Baritone](https://github.com/cabaletta/baritone) installed on the matching Minecraft version and mod loader
- **Features:**
  - Open the GUI anytime with `-` (`MINUS`, configurable in Keybinds)
  - Displays block icons, names, and full registry IDs (`modid:block_name`) across all installed mods
  - Search by block name or mod ID (e.g., `diamond`, `terramity`)
  - Multi-select blocks, **All Blocks** / **Selected** tabs, and **Add Targeted Block** (adds the block you are looking at)
  - Persists selected blocks in `config/baritoneminegui_selected.txt`
  - One-click **Start Mining** / **Stop Mining**

📁 Source: [`baritone-mine-gui/`](./baritone-mine-gui)

---

## Downloads

Download pre-built `.jar` files for your Minecraft version and mod loader from the [**Releases**](../../releases) page:
- Each Release is organized by **Mod & Minecraft Version** (`1.20.1` / `1.21.1`) and includes **Forge**, **Fabric**, and **NeoForge** builds.

## Building from Source

Each target has its own standalone Gradle project under `<mod>/<mc_version>/<loader>/`:
- **Minecraft 1.20.1** (Java 17):
  ```bash
  gradle build
  ```
- **Minecraft 1.21.1** (Java 21):
  ```bash
  gradle build
  ```
