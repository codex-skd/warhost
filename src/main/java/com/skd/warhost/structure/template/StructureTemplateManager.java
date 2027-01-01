package com.skd.warhost.structure.template;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import com.skd.warhost.structure.loader.TemplateLoader;

import com.skd.warhost.structure.loader.TemplateLoader;

import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class StructureTemplateManager {
    private static final Map<String, StructureTemplate> TEMPLATES = new HashMap<>();
    private static final Set<ITemplateObserver> OBSERVERS = new HashSet<>();

    public static void register(StructureTemplate template) {
        TEMPLATES.put(template.name, template);
        for (ITemplateObserver observer : OBSERVERS) {
            observer.notifyTemplateChange(template);
        }
    }

    public static Optional<StructureTemplate> getTemplate(String name) {
        return Optional.ofNullable(TEMPLATES.get(name));
    }

    public static Set<String> getTemplates() {
        return new HashSet<>(TEMPLATES.keySet());
    }

    public static Map<String, StructureTemplate> getSurvivalStructures() {
        Map<String, StructureTemplate> result = new HashMap<>();
        for (Map.Entry<String, StructureTemplate> entry : TEMPLATES.entrySet()) {
            if (entry.getValue().getValidationSettings().isSurvival()) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    public static Set<String> getSurvivalTemplates() {
        return getSurvivalStructures().keySet();
    }

    public static void onTemplateData(CompoundTag tag) {
        register(StructureTemplate.deserializeNBT(tag));
    }

    public static void registerObserver(ITemplateObserver observer) {
        OBSERVERS.add(observer);
    }

    public static void unregisterObserver(ITemplateObserver observer) {
        OBSERVERS.remove(observer);
    }

    public interface ITemplateObserver {
        void notifyTemplateChange(StructureTemplate template);
    }

    public static void clear() {
        TEMPLATES.clear();
    }

    public static StructureTemplate get(String name) {
        return TEMPLATES.get(name);
    }

    public static boolean removeTemplate(String name) {
        return TEMPLATES.remove(name) != null;
    }

    public static List<String> getNames() {
        return new ArrayList<>(TEMPLATES.keySet());
    }

    public static int loadDirectory(File dir) {
        List<StructureTemplate> templates = TemplateLoader.loadDirectory(dir);
        for (StructureTemplate template : templates) {
            register(template);
        }
        return templates.size();
    }

    public static void loadFromFile(File file) throws IOException {
        CompoundTag tag = NbtIo.readCompressed(file.toPath(), net.minecraft.nbt.NbtAccounter.unlimitedHeap());
        StructureTemplate t = StructureTemplate.deserializeNBT(tag);
        register(t);
    }

    public static void saveToFile(StructureTemplate template, File file) throws IOException {
        NbtIo.writeCompressed(template.serializeNBT(), file.toPath());
    }

    public static void loadFromResource(String resourcePath) {
        try (InputStream in = StructureTemplateManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) return;
            StructureTemplate t = TemplateLoader.load(in, resourcePath);
            if (t != null) register(t);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private StructureTemplateManager() {
    }
}
