# Universal Enchants — Unlock All Incompatible Enchantments

A one-click autorun utility for the **Universal Enchants** mod (`config/universalenchants/`).  
It automatically scans all enchantment `.json` files across every mod namespace and clears `"incompatible": []`, allowing all previously incompatible enchantments to be combined together.

## Usage

1. Download **`unlock_all_enchants.bat`** (Windows — no Python required) or **`unlock_all_enchants.py`** (cross-platform).
2. Place it inside your modpack's `config/universalenchants/` folder (or in the modpack root / `config/` folder).
3. Run it (double-click `unlock_all_enchants.bat` on Windows, or `python unlock_all_enchants.py`).
4. Run `/reload` in-game or restart Minecraft.

## What It Does
- Recursively scans every `*.json` file in `config/universalenchants/<namespace>/<enchantment>.json`.
- Preserves `schemaVersion`, `items`, and all other fields.
- Empties `"incompatible": []` on every enchantment config that has incompatibilities.
