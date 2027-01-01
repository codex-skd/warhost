package com.skd.warhost.structure.loader;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.load.TemplateParser;
import com.skd.warhost.structure.util.LegacyItemStacks;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class TemplateLoader {
    public static StructureTemplate load(File file) throws Exception {
        List<String> lines = Files.readAllLines(file.toPath());
        return TemplateParser.INSTANCE.parse(file.getName(), lines);
    }

    public static List<StructureTemplate> loadDirectory(File dir) {
        List<StructureTemplate> templates = new ArrayList<>();
        try (var paths = Files.walk(dir.toPath())) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".aws"))
                    .forEach(path -> {
                        try {
                            StructureTemplate template = load(path.toFile());
                            if (template != null) {
                                templates.add(template);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return templates;
    }

    public static StructureTemplate load(InputStream in, String name) throws Exception {
        List<String> lines = new ArrayList<>();
        try (java.io.BufferedReader r = new java.io.BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) lines.add(line);
        }
        StructureTemplate template = TemplateParser.INSTANCE.parse(name, lines);
        LegacyItemStacks.logCompactSummary("load " + name);
        return template;
    }

    private TemplateLoader() {
    }
}
