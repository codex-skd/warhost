package com.skd.warhost.structure.validation;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

public enum StructureValidationType {
    GROUND("ground", StructureValidatorGround::new),
    UNDERGROUND("underground", StructureValidatorUnderground::new),
    SKY("sky", StructureValidatorSky::new),
    WATER("water", StructureValidatorWater::new),
    UNDERWATER("underwater", StructureValidatorUnderwater::new),
    HARBOR("harbor", StructureValidatorHarbor::new),
    ISLAND("island", StructureValidatorIsland::new),
    // Kept from A3.1 so older templates/callers do not break; both behave like ground.
    FLAT("flat", StructureValidatorGround::new),
    NONE("none", StructureValidatorGround::new);

    private final String name;
    private final Supplier<StructureValidator> createValidator;

    StructureValidationType(String name, Supplier<StructureValidator> createValidator) {
        this.name = name;
        this.createValidator = createValidator;
    }

    public String getName() {
        return name;
    }

    public StructureValidator createValidator() {
        return createValidator.get();
    }

    public StructureValidator getValidator() {
        return createValidator();
    }

    public static StructureValidationType fromName(String name) {
        if (name == null) {
            return GROUND;
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        for (StructureValidationType value : values()) {
            if (value.name.equals(normalized)) {
                return value;
            }
        }
        return GROUND;
    }

    public static Optional<StructureValidationType> getTypeFromName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        for (StructureValidationType value : values()) {
            if (value.name.equals(normalized)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }
}
