package com.github.beemerwt.geyser.resourcelib.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class MoreFiles {
    public static void unzipOverlay(Path zip, Path destDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                Path out = destDir.resolve(e.getName()).normalize();
                Files.createDirectories(out.getParent());
                // last-wins overlay: just overwrite
                Files.copy(zis, out, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    public static void zipDirectory(Path dir, Path outZip) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(outZip))) {

            try (var files = Files.walk(dir)) {
                files.forEach(p -> {
                    if (Files.isDirectory(p)) return;
                    String rel = dir.relativize(p).toString().replace("\\", "/");
                    try (InputStream is = Files.newInputStream(p)) {
                        ZipEntry ze = new ZipEntry(rel);
                        zos.putNextEntry(ze);
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = is.read(buf)) != -1) zos.write(buf, 0, r);
                        zos.closeEntry();
                    } catch (IOException ex) {
                        throw new UncheckedIOException(ex);
                    }
                });
            }
        }
    }

    public static void deleteQuietly(Path p) {
        if (p == null) return;
        if (Files.notExists(p)) return;

        try (var files = Files.walk(p)) {
            files.sorted((a,b) -> b.getNameCount() - a.getNameCount())
                    .forEach(q -> { try { Files.deleteIfExists(q); } catch (IOException ignored) {} });
        } catch (IOException ignored) {}
    }
}
