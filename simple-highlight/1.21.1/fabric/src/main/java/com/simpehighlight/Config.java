package com.simpehighlight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("simpehighlight.json");

    public static double highlightRange = 64.0;
    public static List<String> entityWhitelist = new ArrayList<>();
    public static boolean highlightNamedEntities = false;
    public static boolean highlightPlayers = false;

    private static class Data {
        double highlightRange = 64.0;
        List<String> entityWhitelist = new ArrayList<>();
        boolean highlightNamedEntities = false;
        boolean highlightPlayers = false;
    }

    public static void reloadConfig() {
        if (!Files.exists(CONFIG_PATH)) {
            saveConfig();
            return;
        }
        try {
            String json = Files.readString(CONFIG_PATH);
            Data d = GSON.fromJson(json, Data.class);
            if (d != null) {
                highlightRange = Math.max(1.0, Math.min(256.0, d.highlightRange));
                entityWhitelist = d.entityWhitelist != null ? new ArrayList<>(d.entityWhitelist) : new ArrayList<>();
                highlightNamedEntities = d.highlightNamedEntities;
                highlightPlayers = d.highlightPlayers;
            }
        } catch (IOException ignored) {
        }
    }

    public static void saveConfig() {
        Data d = new Data();
        d.highlightRange = highlightRange;
        d.entityWhitelist = new ArrayList<>(entityWhitelist);
        d.highlightNamedEntities = highlightNamedEntities;
        d.highlightPlayers = highlightPlayers;
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(d));
        } catch (IOException ignored) {
        }
    }

    public static void toggleWhitelist(String id) {
        if (entityWhitelist.contains(id)) {
            entityWhitelist.remove(id);
        } else {
            entityWhitelist.add(id);
        }
        saveConfig();
    }
}
