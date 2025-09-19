package com.github.beemerwt.geyser.resourcelib.merge;

import com.github.beemerwt.geyser.resourcelib.util.MoreFiles;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class BedrockPackMerger {
    public static void merge(List<File> packs, Path outMcpack) throws IOException {
        Files.createDirectories(outMcpack.getParent());
        Path tempDir = Files.createTempDirectory(outMcpack.getParent(), "bedrock-merge-");
        try {
            for (File p : packs) {
                MoreFiles.unzipOverlay(p.toPath(), tempDir);
            }

            PackMeta.mergeBedrockManifest(tempDir, null, null); // last-wins or synthesize
            MoreFiles.zipDirectory(tempDir, outMcpack);
        } finally {
            MoreFiles.deleteQuietly(tempDir);
        }
    }
}
