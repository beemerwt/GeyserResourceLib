package com.github.beemerwt.geyser.resourcelib;

import com.github.beemerwt.geyser.resourcelib.config.BridgeConfig;
import com.github.beemerwt.geyser.resourcelib.http.EmbeddedHttpServer;
import com.github.beemerwt.geyser.resourcelib.io.LoadOrderManager;
import com.github.beemerwt.geyser.resourcelib.merge.BedrockPackMerger;
import com.github.beemerwt.geyser.resourcelib.merge.JavaPackMerger;
import com.github.beemerwt.geyser.resourcelib.util.Hashes;
import com.github.beemerwt.geyser.resourcelib.util.MoreFiles;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ResourceImpl implements ResourceApi {
    private final ResourceLibPlugin plugin;
    private final List<File> bedrockPacks = new CopyOnWriteArrayList<>();
    private final List<File> javaPacks = new CopyOnWriteArrayList<>();

    private BridgeConfig config;
    private EmbeddedHttpServer http;
    private Path workDir;                 // plugins/PackBridge/tmp
    private Path mergedJavaZip;           // .../java-merged.zip
    private Path mergedBedrockMcpack;     // .../bedrock-merged.mcpack

    private String currentUrl;
    private String currentSha1;

    public ResourceImpl(ResourceLibPlugin plugin) {
        this.plugin = plugin;
    }

    // Developers call these before you start()
    public void addBedrockPack(File file) { bedrockPacks.add(file); }
    public void addJavaPack(File file) { javaPacks.add(file); }

    // Plugin calls onEnable -> start(); onDisable -> stop();
    public synchronized void start(BridgeConfig cfg, Path dataFolder) throws Exception {
        this.config = cfg;
        this.workDir = dataFolder.resolve("tmp");
        java.nio.file.Files.createDirectories(workDir);

        // Load order (creates file if missing, default alphabetical)
        LoadOrderManager loadOrder = new LoadOrderManager(dataFolder.resolve("load-order.yml"));
        List<File> bedrockOrdered = loadOrder.resolveOrder("bedrock", bedrockPacks);
        List<File> javaOrdered = loadOrder.resolveOrder("java", javaPacks);

        // Merge
        mergedBedrockMcpack = workDir.resolve("bedrock-merged.mcpack");
        BedrockPackMerger.merge(bedrockOrdered, mergedBedrockMcpack);

        mergedJavaZip = workDir.resolve("java-merged.zip");
        JavaPackMerger.merge(javaOrdered, mergedJavaZip);

        // HTTP server for Java zip
        http = new EmbeddedHttpServer(config);
        http.start(mergedJavaZip);

        // Register to players via Paper resource pack URL + SHA-1
        currentUrl = http.publicUrlFor("resourcepack.zip");
        currentSha1 = Hashes.sha1Hex(mergedJavaZip);
    }

    public void sendPack(Player p) {
        try {
            var id = UUID.nameUUIDFromBytes(currentSha1.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            var info = ResourcePackInfo.resourcePackInfo()
                    .id(id)
                    .uri(URI.create(currentUrl))
                    .hash(currentSha1) // SHA-1 hex
                    .build();

            var req = ResourcePackRequest.resourcePackRequest()
                    .packs(info)             // you can stack multiples here
                    .required(config.requirePack())
                    .prompt(Component.text(config.prompt()))
                    .replace(true)           // replace any previous server packs
                    .build();

            p.sendResourcePacks(req);
        } catch (Throwable t) {
            // Fallback to Bukkit methods if needed
            try {
                p.setResourcePack(currentUrl, currentSha1, config.requirePack(), Component.text(config.prompt()));
            } catch (Throwable ignored) {
                p.setResourcePack(currentUrl, currentSha1);
            }
        }
    }

    public synchronized void reload() throws Exception {
        stopServersOnly();
        start(config, config.dataFolder());
    }

    public synchronized void stop() {
        stopServersOnly();
        // Optional: clean temp dir on shutdown
        MoreFiles.deleteQuietly(workDir);
    }

    private void stopServersOnly() {
        if (http != null) {
            http.stop();
            http = null;
        }
    }

    public Path getMergedJavaZip() { return mergedJavaZip; }
    public Path getMergedBedrockMcpack() { return mergedBedrockMcpack; }
}
