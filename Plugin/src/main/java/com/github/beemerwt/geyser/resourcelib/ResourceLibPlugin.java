package com.github.beemerwt.geyser.resourcelib;

import com.github.beemerwt.geyser.resourcelib.config.BridgeConfig;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.event.subscribe.Subscribe;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineResourcePacksEvent;
import org.geysermc.geyser.api.pack.PackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;

public class ResourceLibPlugin extends JavaPlugin implements Listener, EventRegistrar {
    private ResourceImpl impl;
    private BridgeConfig cfg;

    @Override
    public void onLoad() {
        impl = new ResourceImpl(this);
        getServer().getServicesManager().register(ResourceApi.class, impl, this, ServicePriority.Normal);
        getLogger().info("ResourceApi service registered.");
    }

    @Override public void onEnable() {
        saveDefaultConfig();
        cfg = BridgeConfig.fromConfig(this); // build your config object
        Bukkit.getPluginManager().registerEvents(this, this);
        GeyserApi.api().eventBus().subscribe(this, GeyserDefineResourcePacksEvent.class, this::onDefinePacks);
        getLogger().info("ResourceLibPlugin enabled.");
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent e) {
        if (e.getType() != ServerLoadEvent.LoadType.STARTUP) return;

        // Run merges off the main thread; hop back for Paper API calls inside impl if needed.
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                impl.start(cfg, getDataFolder().toPath());
                getLogger().info("GeyserResourceLib started and merged packs.");
            } catch (Exception ex) {
                getLogger().severe("Failed to start GeyserResourceLib: " + ex.getMessage());
            }
        });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        if (GeyserApi.api().isBedrockPlayer(e.getPlayer().getUniqueId())) {
            // Geyser will serve the Bedrock pack we installed into its packs/ dir.
            getLogger().fine(() -> "[Packs] Bedrock player detected; Geyser will deliver Bedrock pack.");
            return;
        }

        impl.sendPack(e.getPlayer());
    }

    @Subscribe
    public void onDefinePacks(GeyserDefineResourcePacksEvent event) {
        var pack = ResourcePack.create(PackCodec.path(impl.getMergedBedrockMcpack()));
        event.register(pack); // now all sessions will receive it
        getLogger().info("Registered Bedrock resource pack with Geyser: " + pack);
    }

    @Override public void onDisable() {
        try { impl.stop(); }
        catch (Exception ignored) { }
        getServer().getServicesManager().unregister(ResourceApi.class, impl);
    }
}
