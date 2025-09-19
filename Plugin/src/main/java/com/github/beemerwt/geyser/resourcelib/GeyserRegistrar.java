package com.github.beemerwt.geyser.resourcelib;

import com.github.beemerwt.geyser.resourcelib.config.BridgeConfig;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class GeyserRegistrar {
    private final ResourceLibPlugin plugin;

    public GeyserRegistrar(ResourceLibPlugin plugin) {
        this.plugin = plugin;
    }

    public void registerOrCopy(Path mergedMcpack, BridgeConfig cfg) {
        Plugin geyser = Bukkit.getPluginManager().getPlugin("Geyser-Spigot");
        if (geyser == null || !geyser.isEnabled()) {
            plugin.getLogger().warning("Geyser not found. Copying pack to " + cfg.geyserPacksDir());
            safeCopy(mergedMcpack, cfg.geyserPacksDir().resolve("packbridge-merged.mcpack"));
            return;
        }

        try {
            // TODO: If Geyser API exposes dynamic registration, call it here.
            // Fallback:
            safeCopy(mergedMcpack, cfg.geyserPacksDir().resolve("packbridge-merged.mcpack"));
        } catch (Exception e) {
            plugin.getLogger().warning("Could not register with Geyser API. Copied to packs dir. " + e.getMessage());
            safeCopy(mergedMcpack, cfg.geyserPacksDir().resolve("packbridge-merged.mcpack"));
        }
    }

    private static void safeCopy(Path src, Path dst) {
        try {
            Files.createDirectories(dst.getParent());
            Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {}
    }
}
