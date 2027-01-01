package com.skd.warhost.structure.template.load;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.template.StructurePluginManager;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.TemplateRuleEntity;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TemplateParser {
    public static final TemplateParser INSTANCE = new TemplateParser();
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String ENTITY_PLUGIN = "entity";
    private static final Set<String> UNKNOWN_PLUGINS_LOGGED = ConcurrentHashMap.newKeySet();
    private static final Pattern BLOCK_NAME = Pattern.compile("blockName\\s*:\\s*\"([^\"]*)\"");

    private TemplateParser() {
    }

    public StructureTemplate parse(String fileName, List<String> lines) {
        Iterator<String> it = lines.iterator();
        String line;
        String name = "";
        int sizeX = 0, sizeY = 0, sizeZ = 0;
        int offsetX = 0, offsetY = 0, offsetZ = 0;
        boolean[] initData = new boolean[4];
        short[] templateData = null;
        List<String> layerLines = new ArrayList<>();
        List<String> blockLines = new ArrayList<>();
        Map<String, String> validationData = new HashMap<>();
        Map<Integer, String> blockRules = new HashMap<>();
        Map<Integer, String> blockRuleData = new HashMap<>();
        List<TemplateRuleEntityBase> entityRules = new ArrayList<>();
        while (it.hasNext()) {
            line = it.next();
            if (line.startsWith("#") || line.isEmpty()) continue;
            if (line.startsWith("header:")) {
                while (it.hasNext()) {
                    line = it.next();
                    if (line.startsWith(":endheader")) break;
                    if (line.startsWith("name=")) { name = val(line); initData[1] = true; }
                    if (line.startsWith("size=")) {
                        String[] s = val(line).split(",");
                        sizeX = Integer.parseInt(s[0].trim());
                        sizeY = Integer.parseInt(s[1].trim());
                        sizeZ = Integer.parseInt(s[2].trim());
                        initData[2] = true;
                    }
                    if (line.startsWith("offset=")) {
                        String[] s = val(line).split(",");
                        offsetX = Integer.parseInt(s[0].trim());
                        offsetY = Integer.parseInt(s[1].trim());
                        offsetZ = Integer.parseInt(s[2].trim());
                        initData[3] = true;
                    }
                    if (line.startsWith("version=")) { initData[0] = true; }
                }
                if (!initData[1] || !initData[2] || !initData[3]) {
                    throw new IllegalArgumentException("Missing header data in " + fileName);
                }
                templateData = new short[sizeX * sizeY * sizeZ];
            }
            if (line.startsWith("layer:")) {
                layerLines.clear();
                layerLines.add(line);
                while (it.hasNext()) {
                    line = it.next();
                    layerLines.add(line);
                    if (line.startsWith(":endlayer")) break;
                }
                parseLayer(sizeX, sizeY, sizeZ, templateData, layerLines);
                layerLines.clear();
            }
            if (line.startsWith("validation:")) {
                while (it.hasNext()) {
                    line = it.next();
                    if (line.startsWith(":endvalidation")) break;
                    if (line.startsWith("#") || line.isEmpty()) continue;
                    int idx = line.indexOf('=');
                    if (idx > 0) {
                        validationData.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
                    }
                }
            }
            if (line.startsWith("rule:")) {
                blockLines.clear();
                blockLines.add(line);
                while (it.hasNext()) {
                    line = it.next();
                    blockLines.add(line);
                    if (line.startsWith(":endrule")) break;
                }
                parseRuleBlock(blockLines, blockRules, blockRuleData, entityRules);
                blockLines.clear();
            }
            if (line.startsWith("entity:")) {
                blockLines.clear();
                blockLines.add(line);
                while (it.hasNext()) {
                    line = it.next();
                    blockLines.add(line);
                    if (line.startsWith(":endentity")) break;
                }
                parseRuleBlock(blockLines, blockRules, blockRuleData, entityRules);
                blockLines.clear();
            }
        }
        StructureTemplate t = new StructureTemplate(name, sizeX, sizeY, sizeZ, offsetX, offsetY, offsetZ);
        t.setTemplateData(templateData);
        t.setValidationData(validationData);
        t.setBlockRules(blockRules);
        t.setBlockRuleData(blockRuleData);
        t.setEntityRules(entityRules);
        return t;
    }

    private void parseRuleBlock(List<String> blockLines, Map<Integer, String> blockRules,
                                Map<Integer, String> blockRuleData, List<TemplateRuleEntityBase> entityRules) {
        String pluginName = null;
        int number = -1;
        boolean inData = false;
        StringBuilder data = new StringBuilder();
        for (String blockLine : blockLines) {
            if (blockLine.startsWith("plugin=")) {
                pluginName = val(blockLine);
            } else if (blockLine.startsWith("number=")) {
                try {
                    number = Integer.parseInt(val(blockLine));
                } catch (NumberFormatException ignored) {
                    number = -1;
                }
            } else if (blockLine.startsWith("data:")) {
                inData = true;
            } else if (blockLine.startsWith(":enddata")) {
                inData = false;
            } else if (inData) {
                if (data.length() > 0) data.append('\n');
                data.append(blockLine);
            }
        }
        if (number < 0) return;
        String ruleData = data.toString();
        if (ENTITY_PLUGIN.equals(pluginName)) {
            TemplateRuleEntity rule = new TemplateRuleEntity();
            rule.setRuleNumber(number);
            rule.parseFromText(ruleData);
            entityRules.add(rule);
            return;
        }
        java.util.Optional<TemplateRuleEntityBase> registered =
                StructurePluginManager.INSTANCE.createEntityRule(pluginName, number, ruleData);
        if (registered.isPresent()) {
            entityRules.add(registered.get());
            return;
        }
        if (pluginName != null && UNKNOWN_PLUGINS_LOGGED.add(pluginName)) {
            LOGGER.debug("No rule plugin registered for '{}' (rule {}); leaving it to the block converter", pluginName, number);
        }
        // Every block-shaped plugin (vanillaBlocks, blockTile, inventory, doors, bed, sign, banner,
        // skull, fluid, flower pot, flag, ... ) ends up here; the converter decides what it becomes.
        // Rules without a blockName are tile/entity payloads only and stay out of the block map.
        Matcher matcher = BLOCK_NAME.matcher(ruleData);
        if (matcher.find()) {
            blockRules.put(number, matcher.group(1));
            blockRuleData.put(number, ruleData);
        }
    }

    private void parseLayer(int sx, int sy, int sz, short[] data, List<String> lines) {
        int minLayer = 0, maxLayer = 0;
        List<String> rowLines = new ArrayList<>();
        for (String st : lines) {
            if (st.startsWith(":endlayer")) continue;
            if (st.startsWith("layer:")) {
                String[] parts = st.split(":")[1].split("-");
                minLayer = Integer.parseInt(parts[0].trim());
                maxLayer = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : minLayer;
            } else {
                rowLines.add(st);
            }
        }
        List<short[]> rows = parseRows(rowLines);
        for (int layerId = minLayer; layerId <= maxLayer; layerId++) {
            int z = 0;
            for (short[] row : rows) {
                for (int x = 0; x < sx && x < row.length; x++) {
                    int idx = (layerId * sx * sz) + (z * sx) + x;
                    if (idx < data.length) data[idx] = row[x];
                }
                z++;
            }
        }
    }

    private List<short[]> parseRows(List<String> rowLines) {
        List<short[]> rows = new ArrayList<>();
        for (String rowLine : rowLines) {
            String[] parts = rowLine.split("x");
            int repeat = 1;
            short[] blocks;
            if (parts.length > 1) {
                repeat = Integer.parseInt(parts[0].trim());
                blocks = parseBlocks(parts[1]);
            } else {
                blocks = parseBlocks(parts[0]);
            }
            for (int i = 0; i < repeat; i++) rows.add(blocks);
        }
        return rows;
    }

    private short[] parseBlocks(String row) {
        List<Short> blocks = new ArrayList<>();
        for (String part : row.split(",")) {
            String[] def = part.split("\\|");
            int repeat = def.length > 1 ? Integer.parseInt(def[1].trim()) : 1;
            short id = Short.parseShort(def[0].trim());
            for (int i = 0; i < repeat; i++) blocks.add(id);
        }
        short[] ret = new short[blocks.size()];
        for (int i = 0; i < blocks.size(); i++) ret[i] = blocks.get(i);
        return ret;
    }

    private static String val(String line) {
        int idx = line.indexOf('=');
        return idx >= 0 ? line.substring(idx + 1).trim() : "";
    }
}
