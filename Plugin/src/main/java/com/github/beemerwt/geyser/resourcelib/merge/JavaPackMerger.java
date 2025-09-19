package com.github.beemerwt.geyser.resourcelib.merge;

import com.github.beemerwt.geyser.resourcelib.util.MoreFiles;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class JavaPackMerger {
    public static void merge(List<File> zips, Path outZip) throws IOException {
        Files.createDirectories(outZip.getParent());
        Path tempDir = Files.createTempDirectory(outZip.getParent(), "java-merge-");
        try {
            // Expand and overlay into tempDir in order, last wins
            for (File z : zips) {
                MoreFiles.unzipOverlay(z.toPath(), tempDir);
            }

            // Optional: normalize pack.mcmeta (choose highest pack_format)
            PackMeta.mergeJavaPackMcmeta(tempDir, 34, null);

            // Re-zip
            MoreFiles.zipDirectory(tempDir, outZip);
        } finally {
            MoreFiles.deleteQuietly(tempDir);
        }
    }
}
