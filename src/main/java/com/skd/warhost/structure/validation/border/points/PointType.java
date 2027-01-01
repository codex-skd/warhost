package com.skd.warhost.structure.validation.border.points;

public enum PointType {
    REFERENCE_POINT("R"),
    OUTER_BORDER("O"),
    SMOOTHED_BORDER("S"),
    STRUCTURE_BORDER("B"),
    STRUCTURE_INSIDE("I");

    private final String acronym;

    PointType(String acronym) {
        this.acronym = acronym;
    }

    public String getAcronym() {
        return acronym;
    }
}
