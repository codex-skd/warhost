package com.skd.warhost.core.util;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class FileUtils {
    private static final Logger LOG = LogUtils.getLogger();

    private FileUtils() {
    }

    public static void findFiles(File source, String base, BiConsumer<Path, Path> processor) {
        findFiles(source, base, null, processor);
    }

    public static void findFiles(File source, String base, Function<Path, Boolean> preprocessor, BiConsumer<Path, Path> processor) {
        FileSystem fs = null;
        try {
            Path root = null;
            if (source.isFile()) {
                try {
                    fs = FileSystems.newFileSystem(source.toPath(), (ClassLoader) null);
                    root = fs.getPath("/" + base);
                } catch (IOException e) {
                    LOG.error("Error loading FileSystem from jar: ", e);
                    return;
                }
            } else if (source.isDirectory()) {
                root = source.toPath().resolve(base);
            }

            if (root == null || !Files.exists(root)) {
                return;
            }

            if (preprocessor != null) {
                Boolean cont = preprocessor.apply(root);
                if (cont == null || !cont) {
                    return;
                }
            }

            if (processor != null) {
                Iterator<Path> itr;
                try {
                    itr = Files.walk(root).iterator();
                } catch (IOException e) {
                    LOG.error("Error iterating filesystem for: {}", root, e);
                    return;
                }

                while (itr.hasNext()) {
                    processor.accept(root, itr.next());
                }
            }
        } finally {
            if (fs != null) {
                try {
                    fs.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public static void exportToFile(File exportFile, List<String> rows) {
        if (!exportFile.exists()) {
            if (createFile(exportFile)) {
                return;
            }
        }
        try (FileWriter fileWriter = new FileWriter(exportFile); BufferedWriter writer = new BufferedWriter(fileWriter)) {
            for (String row : rows) {
                writer.write(row);
                writer.newLine();
            }
        } catch (IOException e) {
            LOG.error("Error exporting file: {}", exportFile.getAbsolutePath(), e);
        }
    }

    private static boolean createFile(File exportFile) {
        try {
            File parent = exportFile.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                LOG.error("Unable to create folders for file : {}", exportFile.getAbsolutePath());
                return true;
            }
            if (!exportFile.createNewFile()) {
                LOG.error("Unable to open new file : {}", exportFile.getAbsolutePath());
                return true;
            }
        } catch (IOException e) {
            LOG.error("Error opening file : {}", exportFile.getAbsolutePath(), e);
            return true;
        }
        return false;
    }
}
