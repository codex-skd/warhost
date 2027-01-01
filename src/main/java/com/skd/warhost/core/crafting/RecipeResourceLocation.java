package com.skd.warhost.core.crafting;

import net.minecraft.resources.ResourceLocation;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RecipeResourceLocation {
    public static final RecipeResourceLocation NO_RECIPE_REGISTRY_NAME = new RecipeResourceLocation(RecipeType.NONE, "", "");

    private static final Pattern VALID_PATTERN = Pattern.compile("([a-z_]+)\\|(.+:.+)");

    private final RecipeType recipeType;
    private final ResourceLocation resourceLocation;

    public RecipeResourceLocation(RecipeType recipeType, ResourceLocation resourceLocation) {
        this.recipeType = recipeType;
        this.resourceLocation = resourceLocation;
    }

    public RecipeResourceLocation(RecipeType recipeType, String resourceDomain, String resourcePath) {
        this(recipeType, ResourceLocation.fromNamespaceAndPath(resourceDomain, resourcePath));
    }

    public RecipeType getRecipeType() {
        return recipeType;
    }

    public ResourceLocation getResourceLocation() {
        return resourceLocation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RecipeResourceLocation other = (RecipeResourceLocation) o;
        return recipeType == other.recipeType && resourceLocation.equals(other.resourceLocation);
    }

    @Override
    public int hashCode() {
        int result = recipeType.hashCode();
        result = 31 * result + resourceLocation.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return recipeType.getName() + "|" + resourceLocation;
    }

    public static RecipeResourceLocation deserialize(String recipeResourceLocation) {
        Matcher match = VALID_PATTERN.matcher(recipeResourceLocation);
        if (match.find() && !match.group(1).equals(RecipeType.NONE.getName())) {
            ResourceLocation location = ResourceLocation.tryParse(match.group(2));
            if (location != null) {
                return new RecipeResourceLocation(RecipeType.deserialize(match.group(1)), location);
            }
        }
        return NO_RECIPE_REGISTRY_NAME;
    }

    public enum RecipeType {
        NONE,
        RESEARCH,
        REGULAR;

        public String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        public static RecipeType deserialize(String name) {
            for (RecipeType type : values()) {
                if (type.getName().equals(name)) {
                    return type;
                }
            }
            return NONE;
        }
    }
}
