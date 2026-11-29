package com.baritoneminegui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class MineConfig {
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("baritoneminegui_selected.txt");
    public static final Set<String> selectedBlocks = new LinkedHashSet<>();

    private MineConfig() {}

    public static void load() {
        selectedBlocks.clear();
        if (!Files.exists(CONFIG_FILE)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(CONFIG_FILE, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    selectedBlocks.add(trimmed);
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.write(CONFIG_FILE, new ArrayList<>(selectedBlocks), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
