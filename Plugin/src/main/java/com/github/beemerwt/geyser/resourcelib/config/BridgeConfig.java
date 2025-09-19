package com.github.beemerwt.geyser.resourcelib.config;

import com.github.beemerwt.geyser.resourcelib.ResourceLibPlugin;
import org.bukkit.configuration.file.FileConfiguration;

import java.net.InetSocketAddress;
import java.nio.file.Path;

/**
 * @param bindAddress             0.0.0.0 or 127.0.0.1
 * @param port                    8080 default
 * @param mountPath               /resourcepack.zip
 * @param dataFolder              plugins/PackBridge
 * @param geyserPacksDir          fallback folder for Geyser
 * @param javaPackFormat          e.g. 34 for MC 1.21.x
 * @param bedrockMinEngineVersion e.g. [1,21,0]
 * @param requirePack             true
 * @param prompt                  "A resource pack is required to join this server."
 */
public record BridgeConfig(String bindAddress, int port, String mountPath, Path dataFolder,
                           Path geyserPacksDir, int javaPackFormat, int[] bedrockMinEngineVersion,
                           boolean requirePack, String prompt) {

    public InetSocketAddress socket() {
        return new InetSocketAddress(bindAddress, port);
    }

    public String publicUrlFor(String fileName) {
        return "http://" + bindAddress + ":" + port + (mountPath.startsWith("/") ? mountPath : "/" + mountPath);
    }

    public static BridgeConfig fromConfig(ResourceLibPlugin plugin) {
        FileConfiguration cfg = plugin.getConfig();
        String bind = cfg.getString("bind", "0.0.0.0");
        int port = Math.max(1, Math.min(65535, cfg.getInt("port", 8080)));
        String mountPath = cfg.getString("path", "/resourcepack.zip");
        Path geyserPacksDir = Path.of(cfg.getString("geyserPacksDir", "../Geyser/packs"));
        int javaPackFormat = Math.max(1, cfg.getInt("javaPackFormat", 34));
        int[] bedrockMinEngineVersion = cfg.getIntegerList("bedrockMinEngineVersion")
                .stream().mapToInt(i -> i).toArray();
        boolean required = cfg.getBoolean("required", true);
        String prompt = cfg.getString("prompt", "A resource pack is required to join this server.");

        return new BridgeConfig(bind, port, mountPath, Path.of(plugin.getDataFolder().getAbsolutePath()),
                geyserPacksDir, javaPackFormat, bedrockMinEngineVersion, required, prompt);
    }
}
