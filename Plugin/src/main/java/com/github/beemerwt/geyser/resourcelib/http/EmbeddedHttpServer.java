package com.github.beemerwt.geyser.resourcelib.http;

import com.github.beemerwt.geyser.resourcelib.config.BridgeConfig;
import com.github.beemerwt.geyser.resourcelib.util.Hashes;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EmbeddedHttpServer {
    private final BridgeConfig cfg;
    private HttpServer server;

    public EmbeddedHttpServer(BridgeConfig cfg) { this.cfg = cfg; }

    public void start(Path resourceZip) throws IOException {
        server = HttpServer.create(cfg.socket(), 0);
        server.createContext(cfg.mountPath(), exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            String etag = "\"" + Hashes.sha1Hex(resourceZip) + "\"";
            String inm = exchange.getRequestHeaders().getFirst("If-None-Match");
            if (etag.equals(inm)) {
                exchange.getResponseHeaders().add("ETag", etag);
                exchange.sendResponseHeaders(304, -1);
                exchange.close();
                return;
            }
            byte[] bytes = Files.readAllBytes(resourceZip);
            Headers h = exchange.getResponseHeaders();
            h.add("Content-Type", "application/zip");
            h.add("Content-Length", String.valueOf(bytes.length));
            h.add("ETag", etag);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
    }

    public String publicUrlFor(String ignored) {
        return "http://" + cfg.bindAddress() + ":" + cfg.port() + cfg.mountPath();
    }

    public void stop() {
        if (server != null) {
            server.stop(1);
            server = null;
        }
    }
}
