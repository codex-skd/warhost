package com.skd.warhost.structure.scanner;

import com.skd.warhost.structure.template.StructureTemplate;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;

public final class StructureExporter {
    public static void export(StructureTemplate template, File file) throws Exception {
        try (PrintWriter w = new PrintWriter(new FileWriter(file))) {
            w.println("# Ancient Warfare Structure Template File");
            w.println("header:");
            w.println("version=2.11");
            w.println("name=" + template.name);
            w.println("size=" + template.sizeX + "," + template.sizeY + "," + template.sizeZ);
            w.println("offset=" + template.offsetX + "," + template.offsetY + "," + template.offsetZ);
            w.println(":endheader");
            w.println();
            w.println("#### RULES ####");
            for (java.util.Map.Entry<Integer, String> e : template.getBlockRules().entrySet()) {
                w.println("rule:");
                w.println("plugin=vanillaBlocks");
                w.println("number=" + e.getKey());
                w.println("data:");
                w.println("JSON:{blockState:{blockName:\"" + e.getValue() + "\",properties:{}}}");
                w.println(":enddata");
                w.println(":endrule");
                w.println();
            }
            w.println("#### LAYERS ####");
            short[] data = template.getTemplateData();
            int sx = template.sizeX, sy = template.sizeY, sz = template.sizeZ;
            for (int y = 0; y < sy; y++) {
                w.println("layer: " + y);
                for (int z = 0; z < sz; z++) {
                    StringBuilder row = new StringBuilder();
                    for (int x = 0; x < sx; x++) {
                        int idx = (y * sx * sz) + (z * sx) + x;
                        int ruleId = (data != null && idx < data.length) ? data[idx] : 0;
                        if (x > 0) row.append(",");
                        row.append(ruleId);
                    }
                    w.println(row.toString());
                }
                w.println(":endlayer");
            }
        }
    }

    private StructureExporter() {
    }
}
