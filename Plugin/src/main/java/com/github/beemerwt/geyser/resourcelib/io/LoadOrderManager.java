package com.github.beemerwt.geyser.resourcelib.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public record LoadOrderManager(Path path) {

    public List<File> resolveOrder(String key, List<File> registered) throws IOException {
        Map<String, List<String>> data = read();
        List<String> names = registered.stream()
                .map(File::getName)
                .toList();

        List<String> order;
        if (!data.containsKey(key)) {
            order = new ArrayList<>(names);
            order.sort(String.CASE_INSENSITIVE_ORDER);
            data.put(key, order);
            write(data);
        } else {
            order = new ArrayList<>(data.get(key));
            // keep only existing, then append new
            Set<String> set = new HashSet<>(names);
            order.removeIf(n -> !set.contains(n));
            for (String n : names) {
                if (!order.contains(n)) order.add(n);
            }
            data.put(key, order);
            write(data);
        }

        // Map back to File (keep original File objects by name)
        Map<String, File> byName = registered.stream()
                .collect(Collectors.toMap(File::getName, f -> f, (a, b) -> b));
        List<File> result = new ArrayList<>();
        for (String n : order) {
            File f = byName.get(n);
            if (f != null) result.add(f);
        }
        return result;
    }

    private Map<String, List<String>> read() throws IOException {
        if (!Files.exists(path)) return new LinkedHashMap<>();
        try (BufferedReader br = Files.newBufferedReader(path)) {
            // minimal YAML reader: key: [list]
            Map<String, List<String>> out = new LinkedHashMap<>();
            String current = null;
            List<String> list = null;
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.endsWith(":")) {
                    if (current != null) out.put(current, list);
                    current = line.substring(0, line.length() - 1);
                    list = new ArrayList<>();
                } else if (line.startsWith("- ")) {
                    if (list != null) list.add(line.substring(2).trim());
                }
            }

            if (current != null) out.put(current, list);
            return out;
        }
    }

    private void write(Map<String, List<String>> data) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            for (Map.Entry<String, List<String>> e : data.entrySet()) {
                bw.write(e.getKey() + ":\n");
                for (String v : e.getValue()) {
                    bw.write("  - " + v + "\n");
                }
            }
        }
    }
}
