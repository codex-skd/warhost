package com.skd.warhost.structure.validation.border;

import java.util.HashMap;
import java.util.Map;

public class BorderMatrixCache {
    private BorderMatrixCache() {
    }

    private static final Map<StructureDimensions, BorderMatrix> simpleBorderMatrices = new HashMap<>();

    public static BorderMatrix getBorderMatrix(int xSize, int zSize, int borderSize) {
        // Per-template custom borders are not present in the original either.
        StructureDimensions dims = new StructureDimensions(xSize, zSize, borderSize);
        if (!simpleBorderMatrices.containsKey(dims)) {
            simpleBorderMatrices.put(dims, constructBorderMatrix(dims));
        }
        return simpleBorderMatrices.get(dims);
    }

    private static BorderMatrix constructBorderMatrix(StructureDimensions dims) {
        return new BorderMatrixBuilder(dims.xSize, dims.zSize, dims.borderSize).build();
    }

    private static class StructureDimensions {
        private final int xSize;
        private final int zSize;
        private final int borderSize;

        public StructureDimensions(int xSize, int zSize, int borderSize) {
            this.xSize = xSize;
            this.zSize = zSize;
            this.borderSize = borderSize;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            StructureDimensions that = (StructureDimensions) o;
            return xSize == that.xSize && zSize == that.zSize && borderSize == that.borderSize;
        }

        @Override
        public int hashCode() {
            int result = xSize;
            result = 31 * result + zSize;
            result = 31 * result + borderSize;
            return result;
        }
    }
}
