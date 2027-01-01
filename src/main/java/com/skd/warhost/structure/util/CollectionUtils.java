package com.skd.warhost.structure.util;

import net.minecraft.util.RandomSource;

import java.util.Collection;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

public final class CollectionUtils {

    private CollectionUtils() {
    }

    public static <T> Optional<T> getWeightedRandomElement(Random random, Collection<T> collection,
            ToIntFunction<T> getElementWeight, BiConsumer<Integer, T> logger) {
        return getWeightedRandomElement(random::nextInt, collection, getElementWeight, logger);
    }

    public static <T> Optional<T> getWeightedRandomElement(RandomSource random, Collection<T> collection,
            ToIntFunction<T> getElementWeight, BiConsumer<Integer, T> logger) {
        return getWeightedRandomElement(random::nextInt, collection, getElementWeight, logger);
    }

    private static <T> Optional<T> getWeightedRandomElement(IntUnaryOperator nextInt, Collection<T> collection,
            ToIntFunction<T> getElementWeight, BiConsumer<Integer, T> logger) {
        int totalWeight = 0;
        for (T t : collection) {
            totalWeight += getElementWeight.applyAsInt(t);
        }
        // Original 1.12 algorithm: nextInt(totalWeight + 1) and rnd <= 0 (kept for exact parity).
        int rnd = nextInt.applyAsInt(totalWeight + 1);
        T toReturn = null;
        for (T t : collection) {
            rnd -= getElementWeight.applyAsInt(t);
            if (rnd <= 0) {
                toReturn = t;
                break;
            }
        }

        if (logger != null) {
            logger.accept(totalWeight, toReturn);
        }

        return Optional.ofNullable(toReturn);
    }
}
