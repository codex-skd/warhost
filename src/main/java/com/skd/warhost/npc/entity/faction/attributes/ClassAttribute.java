package com.skd.warhost.npc.entity.faction.attributes;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.monster.Spider;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ClassAttribute extends BaseAttribute<Class> {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<String, Class<?>> LEGACY_CLASSES = new HashMap<>();

    static {
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityHorse", Horse.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntitySkeletonHorse", SkeletonHorse.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityZombieHorse", ZombieHorse.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityLlama", Llama.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityChicken", Chicken.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityPig", Pig.class);
        LEGACY_CLASSES.put("net.minecraft.entity.passive.EntityRabbit", Rabbit.class);
        LEGACY_CLASSES.put("net.minecraft.entity.monster.EntitySpider", Spider.class);
        LEGACY_CLASSES.put("net.minecraft.entity.monster.EntityPolarBear", PolarBear.class);
    }

    private final Class<?> baseClass;

    public ClassAttribute(String name, Class<?> baseClass) {
        super(name);
        this.baseClass = baseClass;
    }

    @Override
    public Class<Class> getValueClass() {
        return Class.class;
    }

    @Override
    public Optional<Class> parseValue(String value) {
        Class<?> clazz = LEGACY_CLASSES.get(value);
        if (clazz == null) {
            try {
                clazz = Class.forName(value);
            } catch (ClassNotFoundException e) {
                LOG.error("Entity class was not found for: {}", value);
                return Optional.empty();
            }
        }

        if (!baseClass.isAssignableFrom(clazz)) {
            return Optional.empty();
        }

        return Optional.of(clazz);
    }
}
