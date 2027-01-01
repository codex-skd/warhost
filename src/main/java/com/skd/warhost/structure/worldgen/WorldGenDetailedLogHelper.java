package com.skd.warhost.structure.worldgen;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.function.Supplier;

public final class WorldGenDetailedLogHelper {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static boolean shouldLogValidationMessages = true; //TODO add command that sets these and default to false

    public static void log(String msg, Supplier<?>... paramSuppliers) {
        if (shouldLogValidationMessages && LOGGER.isDebugEnabled()) {
            Object[] params = Arrays.stream(paramSuppliers).map(Supplier::get).toArray();
            LOGGER.debug(msg, params);
        }
    }

    private WorldGenDetailedLogHelper() {
    }
}
