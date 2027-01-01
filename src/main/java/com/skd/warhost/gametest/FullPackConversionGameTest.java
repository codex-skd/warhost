package com.skd.warhost.gametest;

import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.converter.BlockStateConverter.AirFallback;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Converts every rule of every reference .aws template without building anything. This exposes the
 * real fallback-to-air surface of the shipped pack, which the single sample template cannot cover.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class FullPackConversionGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-full-pack-test");
    private static final String[] TEMPLATE_ROOTS = {
            "/assets/warhost/template"
    };
    // Every minecraft: id that is still expected to fall to air has to be listed here with a reason.
    private static final Set<String> ALLOWED_MISSING_MINECRAFT = Set.of();

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void measuresFullPackConversions(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth", "primitive_menagerie")) return;
        BlockStateConverter.resetAirFallbackCounts();
        long startNanos = System.nanoTime();

        List<String> resources = new ArrayList<>();
        for (String root : TEMPLATE_ROOTS) {
            try {
                resources.addAll(listTemplates(root));
            } catch (Exception e) {
                LOGGER.warn("Could not enumerate templates under {}", root, e);
            }
        }
        Set<String> seen = new HashSet<>();
        resources.removeIf(resource -> !seen.add(resource.replace('\\', '/')));
        resources.sort(Comparator.naturalOrder());

        int parsed = 0;
        int failed = 0;
        long rules = 0L;
        for (String resource : resources) {
            try (InputStream in = FullPackConversionGameTest.class.getResourceAsStream(resource)) {
                if (in == null) {
                    failed++;
                    LOGGER.warn("Template resource disappeared: {}", resource);
                    continue;
                }
                StructureTemplate template = TemplateLoader.load(in, resource);
                if (template == null || template.getBlockRuleData() == null) {
                    failed++;
                    LOGGER.warn("Template parser returned no data: {}", resource);
                    continue;
                }
                parsed++;
                for (String ruleData : template.getBlockRuleData().values()) {
                    BlockStateConverter.convertFromRuleData(ruleData);
                    rules++;
                }
            } catch (Exception e) {
                failed++;
                LOGGER.warn("Failed to parse template {}: {}", resource, e.toString());
            }
        }

        Map<AirFallback, Map<String, Long>> byReasonAndNamespace = new LinkedHashMap<>();
        for (AirFallback reason : AirFallback.values()) {
            byReasonAndNamespace.put(reason, BlockStateConverter.getAirFallbackCounts(reason));
        }
        Map<String, Long> airByBlock = new TreeMap<>();
        for (AirFallback reason : AirFallback.values()) {
            BlockStateConverter.getAirFallbackBlockCounts(reason)
                    .forEach((name, count) -> airByBlock.merge(name, count, Long::sum));
        }
        List<Map.Entry<String, Long>> topAirBlocks = airByBlock.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(20)
                .toList();

        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        LOGGER.info("Full pack conversion: templatesParsed={}, templatesFailed={}, rulesConverted={}, elapsedMs={}",
                parsed, failed, rules, elapsedMillis);
        for (Map.Entry<AirFallback, Map<String, Long>> entry : byReasonAndNamespace.entrySet()) {
            LOGGER.info("Air fallbacks {} by namespace: {}", entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Long> entry : topAirBlocks) {
            LOGGER.info("Air fallback top: {} -> {}", entry.getKey(), entry.getValue());
        }

        Map<String, Long> unknownMinecraft = new TreeMap<>();
        BlockStateConverter.getAirFallbackBlockCounts(AirFallback.UNKNOWN).forEach((name, count) -> {
            if (name.startsWith("minecraft:") && !ALLOWED_MISSING_MINECRAFT.contains(name)) {
                unknownMinecraft.put(name, count);
            }
        });
        LOGGER.info("Minecraft ids outside the allowlist that fell to air: {}", unknownMinecraft);

        List<String> unmappedForeignAir = airByBlock.keySet().stream()
                .filter(name -> name.startsWith("rustic:") || name.startsWith("eplus:")
                        || name.startsWith("simplytea:") || name.startsWith("waystones:"))
                .sorted()
                .toList();
        LOGGER.info("Foreign ids that fell to air: {}", unmappedForeignAir);

        if (parsed < 1000) {
            helper.fail("Only " + parsed + " templates were parsed; expected at least 1000");
            return;
        }
        if (failed > 0) {
            helper.fail(failed + " templates failed to parse");
            return;
        }
        if (!unknownMinecraft.isEmpty()) {
            helper.fail("Minecraft ids fell to air unexpectedly: " + unknownMinecraft);
            return;
        }
        if (!unmappedForeignAir.isEmpty()) {
            helper.fail("Foreign ids fell to air unexpectedly: " + unmappedForeignAir);
            return;
        }
        helper.succeed();
    }

    static List<String> listTemplates(String root) throws Exception {
        Set<String> resources = new TreeSet<>();
        String relative = root.startsWith("/") ? root.substring(1) : root;

        URL url = FullPackConversionGameTest.class.getResource(root);
        if (url != null) {
            if ("file".equals(url.getProtocol())) {
                Path base = Paths.get(url.toURI());
                if (Files.isDirectory(base)) collectDirectory(base, root, resources);
            } else if ("jar".equals(url.getProtocol())) {
                JarURLConnection connection = (JarURLConnection) url.openConnection();
                try (JarFile jar = connection.getJarFile()) {
                    collectJarEntries(jar, relative, resources);
                }
            }
        }

        // The dev run's working directory is run/, so use the JVM classpath instead of relative paths.
        String classPath = System.getProperty("java.class.path", "");
        for (String entry : classPath.split(Pattern.quote(File.pathSeparator))) {
            if (entry.isBlank()) continue;
            Path path = Paths.get(entry);
            if (Files.isDirectory(path)) {
                Path base = path.resolve(relative);
                if (Files.isDirectory(base)) collectDirectory(base, root, resources);
            } else if (Files.isRegularFile(path) && entry.endsWith(".jar")) {
                try (JarFile jar = new JarFile(path.toFile())) {
                    collectJarEntries(jar, relative, resources);
                }
            }
        }

        try {
            var modFileInfo = ModList.get().getModFileById("warhost");
            if (modFileInfo != null) {
                Path base = modFileInfo.getFile().findResource(relative.split("/"));
                if (base != null && Files.isDirectory(base)) collectDirectory(base, root, resources);
            }
        } catch (Throwable ignored) {
            // ModList is only a fallback; the classpath scan above covers the development environment.
        }

        if (resources.isEmpty()) {
            for (Path base : sourceCandidates(relative)) {
                if (Files.isDirectory(base)) collectDirectory(base, root, resources);
            }
        }
        return new ArrayList<>(resources);
    }

    private static List<Path> sourceCandidates(String relative) {
        List<Path> candidates = new ArrayList<>();
        Path dir = Paths.get("").toAbsolutePath().normalize();
        for (int i = 0; i < 4 && dir != null; i++, dir = dir.getParent()) {
            candidates.add(dir.resolve("src/main/resources").resolve(relative));
        }
        return candidates;
    }

    private static void collectDirectory(Path base, String root, Set<String> resources) throws Exception {
        try (Stream<Path> paths = Files.walk(base)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".aws"))
                    .forEach(path -> resources.add(root + "/"
                            + base.relativize(path).toString().replace('\\', '/')));
        }
    }

    private static void collectJarEntries(JarFile jar, String relative, Set<String> resources) {
        String prefix = relative + "/";
        jar.stream()
                .map(JarEntry::getName)
                .filter(name -> name.startsWith(prefix) && name.endsWith(".aws"))
                .forEach(name -> resources.add("/" + name));
    }

    private FullPackConversionGameTest() {
    }
}
