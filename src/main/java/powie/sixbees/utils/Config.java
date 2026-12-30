/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.utils;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import powie.sixbees.modules.NsfwBlock;
import powie.sixbees.modules.TreeWaypoints;
import powie.sixbees.utils.BaseUtils.Base;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;

import static powie.sixbees.SixBees.LOG;

// Warning: slop
public class Config {
    private static final Gson GSON = new Gson();
    // @formatter:off
    private static final Type MAPS_TYPE = new TypeToken<HashSet<Integer>>() {}.getType();
    private static final Type BASES_TYPE = new TypeToken<HashMap<String, Base>>() {}.getType();
    private static final Type TREES_TYPE = new TypeToken<List<TreeWaypoints.Tree>>() {}.getType();
    // @formatter:on
    private static final Path CONFIG_FOLDER = FabricLoader.getInstance().getGameDir().resolve("6bees");
    private static final Path BASES_FILE = CONFIG_FOLDER.resolve("bases");
    private static final Path MAPS_FILE = CONFIG_FOLDER.resolve("maps");
    private static final Path TREES_FILE = CONFIG_FOLDER.resolve("trees");
    private static final Set<Path> CONFIG_FILES = Set.of(BASES_FILE, MAPS_FILE, TREES_FILE);

    private static final long MAX_TREES_BYTES = 256L * 1024;  // 256 KB
    private static final int MAX_TREES = 10_000;

    private static volatile Map<String, Base> cachedBases;
    public static boolean isFirstTimeUsing;

    public static void initializeConfig() {
        isFirstTimeUsing = !Files.exists(MAPS_FILE);
        try {
            Files.createDirectories(CONFIG_FOLDER);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create config folder", e);
        }
        for (Path file : CONFIG_FILES) {
            createIfAbsent(file);
        }
        fetchMaps();
//        fetchTrees();
    }

    private static void createIfAbsent(Path file) {
        if (Files.exists(file)) return;
        try {
            Files.createFile(file);
            LOG.info("Created config file: {}", file.getFileName());
        } catch (FileAlreadyExistsException e) {
            LOG.info("Config file already exists: {}", file.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to create config file: " + file.toAbsolutePath(), e);
        }
    }

    // Maps

    public static Set<Integer> readMaps() {
        if (!Files.exists(MAPS_FILE)) return new HashSet<>();

        try {
            String content = Files.readString(MAPS_FILE).trim();
            if (content.isEmpty()) return new HashSet<>();

            Set<Integer> result = GSON.fromJson(content, MAPS_TYPE);
            return result != null ? result : new HashSet<>();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read maps config", e);
        } catch (JsonParseException e) {
            LOG.error("Failed to parse maps config", e);
            return new HashSet<>();
        }
    }

    private static void fetchMaps() {
        HttpClient.newHttpClient().sendAsync(
                HttpRequest.newBuilder()
                    .uri(URI.create("https://powie69.github.io/6bees-data/0.1.0/maps.json"))
                    .timeout(Duration.ofSeconds(60))
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofString()
            )
            .thenAccept(res -> {
                if (res.statusCode() >= 400) {
                    LOG.warn("Maps request failed: HTTP {}", res.statusCode());
                    return;
                }

                String data = res.body().trim();
                if (data.isEmpty()) {
                    LOG.error("Response body is empty");
                    return;
                }

                Set<Integer> result = GSON.fromJson(data, MAPS_TYPE);
                if (result == null || result.isEmpty()) {
                    LOG.error("Failed to parse maps config");
                    return;
                }

                try {
                    Files.writeString(MAPS_FILE, data);
                    NsfwBlock.NSFW_MAPS.set(result);
                    LOG.info("Maps config updated");
                } catch (IOException e) {
                    LOG.warn("Failed to write maps file", e);
                }
            })
            .exceptionally(e -> {
                Throwable cause = e.getCause();

                switch (cause) {
                    case HttpTimeoutException _ -> LOG.warn("Maps request timed out");
                    case JsonParseException _ -> LOG.error("Invalid JSON in maps config", cause);
                    case IOException _ -> LOG.warn("Failed to fetch maps config (no internet or IO issue)", cause);
                    case null, default -> LOG.warn("Unexpected error fetching maps config", cause);
                }

                return null;
            });
    }

    // Bases

    public static Map<String, Base> readBases() {
        if (cachedBases != null) return cachedBases;

        if (!Files.exists(BASES_FILE)) return new HashMap<>();

        try {
            String content = Files.readString(BASES_FILE).trim();
            if (content.isEmpty()) return new HashMap<>();

            Map<String, Base> result = GSON.fromJson(content, BASES_TYPE);

            cachedBases = result;
            return result != null ? result : new HashMap<>();
        } catch (IOException e) {
            cachedBases = null;
            throw new RuntimeException("Failed to read bases config", e);
        } catch (JsonParseException e) {
            LOG.error("Failed to parse bases config", e);
            cachedBases = null;
            return new HashMap<>();
        }
    }

    public static void writeBases(Map<String, Base> bases) {
        try {
            String json = GSON.toJson(bases);
            Files.writeString(BASES_FILE, json);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save bases config", e);
        } finally {
            cachedBases = null;
        }
    }

    // Trees

    public static List<TreeWaypoints.Tree> readTrees() {
        if (!Files.exists(TREES_FILE)) return List.of();

        try {
            String content = Files.readString(TREES_FILE).trim();
            if (content.isEmpty()) return List.of();

            List<TreeWaypoints.Tree> result = GSON.fromJson(content, TREES_TYPE);
            return result != null ? result : List.of();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read trees config", e);
        } catch (JsonParseException e) {
            LOG.error("Failed to parse trees config", e);
            return List.of();
        }
    }

    private static void fetchTrees() {
        HttpClient.newHttpClient().sendAsync(
                HttpRequest.newBuilder()
                    .uri(URI.create("https://map.argus.tools/data/xmas-trees.json"))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofInputStream()
            )
            .thenAccept(res -> {
                if (res.statusCode() >= 400) {
                    LOG.warn("Trees request failed: HTTP {}", res.statusCode());
                    return;
                }

                String data;
                try (InputStream in = res.body()) {
                    byte[] bytes = in.readNBytes((int) MAX_TREES_BYTES + 1);
                    if (bytes.length > MAX_TREES_BYTES) {
                        LOG.warn("Trees response exceeds {} bytes, ignoring", MAX_TREES_BYTES);
                        return;
                    }
                    data = new String(bytes, StandardCharsets.UTF_8).trim();
                } catch (IOException e) {
                    LOG.warn("Failed to read trees response", e);
                    return;
                }

                if (data.isEmpty()) {
                    LOG.error("Response body is empty");
                    return;
                }

                List<TreeWaypoints.Tree> result = parseTrees(data);
                if (result.isEmpty()) {
                    LOG.error("Failed to parse trees");
                    return;
                }

                try {
                    Files.writeString(TREES_FILE, GSON.toJson(result, TREES_TYPE));
//                    TreeWaypoints.TREES.set(result);
                    LOG.info("Trees config updated");
                } catch (IOException e) {
                    LOG.warn("Failed to write trees file", e);
                }
            })
            .exceptionally(e -> {
                Throwable cause = e.getCause();

                switch (cause) {
                    case HttpTimeoutException _ -> LOG.warn("Trees request timed out");
                    case JsonParseException _ -> LOG.error("Invalid JSON in trees data", cause);
                    case IOException _ -> LOG.warn("Failed to fetch trees (no internet or IO issue)", cause);
                    case null, default -> LOG.warn("Unexpected error fetching trees", cause);
                }

                return null;
            });
    }

    private static List<TreeWaypoints.Tree> parseTrees(String json) {
        JsonArray trees = JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("trees");
        if (trees == null) return List.of();

        List<TreeWaypoints.Tree> result = new ArrayList<>(Math.min(trees.size(), MAX_TREES));
        for (int i = 0; i < trees.size(); i++) {
            if (result.size() >= MAX_TREES) {
                LOG.warn("Trees data exceeds {} entries, truncating", MAX_TREES);
                break;
            }
            JsonElement element = trees.get(i);
            if (!element.isJsonObject()) continue;
            JsonObject o = element.getAsJsonObject();

            int n = getInt(o, "n", i);
            BlockPos pos = new BlockPos(
                getInt(o, "x", 0),
                getInt(o, "y", 63), //63 = sea level
                getInt(o, "z", 0));
            result.add(new TreeWaypoints.Tree(n, pos));
        }

        return result;
    }

    private static int getInt(JsonObject o, String key, int fallback) {
        JsonElement el = o.get(key);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()
                ? el.getAsInt()
                : fallback;
    }
}
