package com.skd.warhost.gametest;

import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Read-only measurement for the future chair port. It only logs the offsets between the hidden
 * (visible=false) chair cells and the nearest visible chair cell, so it never fails on pack data.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class ChairOffsetMeasurementGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-chair-measurement");
    private static final String CHAIR_ID = "ancientwarfarestructure:chair";
    private static final Pattern RULE_BLOCK_NAME = Pattern.compile("blockName\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern RULE_PROPERTIES = Pattern.compile("properties\\s*:\\s*\\{([^}]*)\\}");
    private static final Pattern PROPERTY_ENTRY = Pattern.compile("([A-Za-z0-9_]+)\\s*:\\s*\"?([A-Za-z0-9_.-]+)\"?");

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void measuresChairOffsets(GameTestHelper helper) {
        long startNanos = System.nanoTime();
        List<String> resources = new ArrayList<>();
        try {
            resources.addAll(FullPackConversionGameTest.listTemplates("/assets/warhost/template"));
            resources.addAll(FullPackConversionGameTest.listTemplates("/assets/warhost/template"));
        } catch (Exception e) {
            LOGGER.warn("Could not enumerate templates for chair measurement", e);
            helper.succeed();
            return;
        }
        resources.sort(Comparator.naturalOrder());

        Map<String, Long> offsetHistogram = new TreeMap<>();
        Map<String, Map<String, Long>> facingByOffset = new HashMap<>();
        int scannedTemplates = 0;
        int chairTemplates = 0;
        int visibleCells = 0;
        int hiddenCells = 0;
        int hiddenWithoutVisible = 0;
        int visibleUnmatched = 0;
        int visibleOnlyTemplates = 0;
        int hiddenOnlyTemplates = 0;
        int duplicateNearestMatches = 0;
        int ambiguousNearest = 0;

        for (String resource : resources) {
            try (InputStream in = ChairOffsetMeasurementGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                // Parsing is the expensive part, so only parse the templates that actually mention chairs.
                if (!text.contains(CHAIR_ID)) continue;
                scannedTemplates++;
                StructureTemplate template = TemplateLoader.load(
                        new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), resource);
                if (template == null || template.getTemplateData() == null) continue;
                ChairScan scan = scanChairs(template);
                if (scan.visible.isEmpty() && scan.hidden.isEmpty()) continue;
                chairTemplates++;
                visibleCells += scan.visible.size();
                hiddenCells += scan.hidden.size();
                if (scan.visible.isEmpty()) {
                    hiddenOnlyTemplates++;
                    hiddenWithoutVisible += scan.hidden.size();
                }
                if (scan.hidden.isEmpty()) {
                    visibleOnlyTemplates++;
                }

                boolean[] matched = new boolean[scan.visible.size()];
                for (ChairCell hidden : scan.hidden) {
                    int best = -1;
                    double bestDistance = Double.MAX_VALUE;
                    int equallyClose = 0;
                    for (int i = 0; i < scan.visible.size(); i++) {
                        double distance = hidden.pos.distSqr(scan.visible.get(i).pos);
                        if (distance < bestDistance) {
                            bestDistance = distance;
                            best = i;
                            equallyClose = 1;
                        } else if (distance == bestDistance) {
                            equallyClose++;
                        }
                    }
                    if (best < 0) continue;
                    if (equallyClose > 1) ambiguousNearest++;
                    ChairCell nearest = scan.visible.get(best);
                    if (matched[best]) duplicateNearestMatches++;
                    matched[best] = true;
                    String offset = offsetKey(nearest.pos, hidden.pos);
                    offsetHistogram.merge(offset, 1L, Long::sum);
                    facingByOffset.computeIfAbsent(offset, key -> new TreeMap<>())
                            .merge(hidden.facing == null ? "none" : hidden.facing, 1L, Long::sum);
                }
                for (boolean match : matched) {
                    if (!match) visibleUnmatched++;
                }
            } catch (Exception e) {
                LOGGER.warn("Chair measurement skipped {}: {}", resource, e.toString());
            }
        }

        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        LOGGER.info("Chair measurement: chairTemplates={}, scannedTemplates={}, visibleCells={}, hiddenCells={}, elapsedMs={}",
                chairTemplates, scannedTemplates, visibleCells, hiddenCells, elapsedMillis);
        offsetHistogram.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> LOGGER.info("Chair nearest-visible offset {} -> {}", entry.getKey(), entry.getValue()));

        String dominantOffset = null;
        long dominantCount = -1L;
        for (Map.Entry<String, Long> entry : offsetHistogram.entrySet()) {
            if (entry.getValue() > dominantCount) {
                dominantCount = entry.getValue();
                dominantOffset = entry.getKey();
            }
        }
        if (dominantOffset != null) {
            LOGGER.info("Chair dominant offset {} ({} cells), hidden facing distribution: {}",
                    dominantOffset, dominantCount, facingByOffset.get(dominantOffset));
        }
        LOGGER.info("Chair pairing anomalies: hiddenWithoutVisible={}, visibleUnmatched={}, templatesVisibleOnly={}, "
                        + "templatesHiddenOnly={}, duplicateNearestMatches={}, ambiguousNearest={}",
                hiddenWithoutVisible, visibleUnmatched, visibleOnlyTemplates,
                hiddenOnlyTemplates, duplicateNearestMatches, ambiguousNearest);
        helper.succeed();
    }

    private static ChairScan scanChairs(StructureTemplate template) {
        short[] data = template.getTemplateData();
        Map<Integer, String> ruleData = template.getBlockRuleData();
        int sx = template.sizeX;
        int sy = template.sizeY;
        int sz = template.sizeZ;
        Map<Integer, ChairRule> cache = new HashMap<>();
        ChairScan scan = new ChairScan();
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int idx = (y * sx * sz) + (z * sx) + x;
                    if (idx >= data.length) continue;
                    int ruleId = data[idx];
                    if (ruleId == 0) continue;
                    ChairRule rule = cache.computeIfAbsent(ruleId, id -> ChairRule.parse(ruleData.get(id)));
                    if (rule.blockName == null || !CHAIR_ID.equals(rule.blockName)) continue;
                    if ("true".equals(rule.visible)) {
                        scan.visible.add(new ChairCell(new BlockPos(x, y, z), rule.facing));
                    } else if ("false".equals(rule.visible)) {
                        scan.hidden.add(new ChairCell(new BlockPos(x, y, z), rule.facing));
                    }
                }
            }
        }
        return scan;
    }

    private static String offsetKey(BlockPos visible, BlockPos hidden) {
        return (visible.getX() - hidden.getX()) + ","
                + (visible.getY() - hidden.getY()) + ","
                + (visible.getZ() - hidden.getZ());
    }

    private static final class ChairScan {
        private final List<ChairCell> visible = new ArrayList<>();
        private final List<ChairCell> hidden = new ArrayList<>();
    }

    private static final class ChairCell {
        private final BlockPos pos;
        private final String facing;

        private ChairCell(BlockPos pos, String facing) {
            this.pos = pos;
            this.facing = facing;
        }
    }

    private static final class ChairRule {
        private final String blockName;
        private final String visible;
        private final String facing;

        private ChairRule(String blockName, String visible, String facing) {
            this.blockName = blockName;
            this.visible = visible;
            this.facing = facing;
        }

        private static ChairRule parse(String ruleData) {
            if (ruleData == null) return new ChairRule(null, null, null);
            Matcher nameMatcher = RULE_BLOCK_NAME.matcher(ruleData);
            String blockName = nameMatcher.find() ? nameMatcher.group(1) : null;
            if (!CHAIR_ID.equals(blockName)) return new ChairRule(blockName, null, null);

            Map<String, String> properties = new HashMap<>();
            Matcher propertiesMatcher = RULE_PROPERTIES.matcher(ruleData);
            if (propertiesMatcher.find()) {
                Matcher propertyMatcher = PROPERTY_ENTRY.matcher(propertiesMatcher.group(1));
                while (propertyMatcher.find()) {
                    properties.put(propertyMatcher.group(1), propertyMatcher.group(2));
                }
            }
            return new ChairRule(blockName, properties.get("visible"), properties.get("facing"));
        }
    }

    private ChairOffsetMeasurementGameTest() {
    }
}
