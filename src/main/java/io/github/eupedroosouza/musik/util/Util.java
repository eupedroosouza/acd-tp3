package io.github.eupedroosouza.musik.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class Util {

    public static List<Path> recursiveFileList(Path dir) throws IOException {
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return Collections.emptyList();
        }
        List<Path> files = new ArrayList<>();
        try (Stream<Path> paths = Files.list(dir)) {
            for (Path path : paths.toList()) {
                if (Files.isDirectory(path)) {
                    files.addAll(recursiveFileList(path));
                } else {
                    files.add(path);
                }
            }
        }
        return files;
    }

    public static String getFileExtension(Path path) {
        String fileName = path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex >= 0) {
            return fileName.substring(dotIndex + 1);
        }
        return null;
    }

    public static String formatSeconds(long seconds) {
        long minute = seconds / 60;
        long seconds2 = seconds % 60;
        return String.format("%02d:%02d", minute, seconds2);
    }

}
