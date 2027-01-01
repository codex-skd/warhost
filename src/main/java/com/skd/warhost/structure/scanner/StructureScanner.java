package com.skd.warhost.structure.scanner;

import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public final class StructureScanner {
    public static StructureTemplate scan(Level level, BlockPos min, BlockPos max, String name) {
        if (level == null || min == null || max == null) return null;
        int minX = Math.min(min.getX(), max.getX());
        int minY = Math.min(min.getY(), max.getY());
        int minZ = Math.min(min.getZ(), max.getZ());
        int maxX = Math.max(min.getX(), max.getX());
        int maxY = Math.max(min.getY(), max.getY());
        int maxZ = Math.max(min.getZ(), max.getZ());
        int sx = maxX - minX + 1;
        int sy = maxY - minY + 1;
        int sz = maxZ - minZ + 1;
        short[] data = new short[sx * sy * sz];
        Map<Integer, String> blockRules = new HashMap<>();
        Map<Integer, String> blockRuleData = new HashMap<>();
        Map<String, Integer> nameToRule = new HashMap<>();
        int nextRule = 1;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    BlockPos pos = new BlockPos(minX + x, minY + y, minZ + z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        data[(y * sx * sz) + (z * sx) + x] = 0;
                        continue;
                    }
                    String blockName = state.getBlock().builtInRegistryHolder().key().location().toString();
                    Integer ruleId = nameToRule.get(blockName);
                    if (ruleId == null) {
                        ruleId = nextRule++;
                        nameToRule.put(blockName, ruleId);
                        blockRules.put(ruleId, blockName);
                        blockRuleData.put(ruleId, "JSON:{blockState:{blockName:\"" + blockName + "\",properties:{}}}");
                    }
                    data[(y * sx * sz) + (z * sx) + x] = ruleId.shortValue();
                }
            }
        }
        StructureTemplate t = new StructureTemplate(name == null ? "scanned" : name, sx, sy, sz,
                sx / 2, 0, sz / 2);
        t.setTemplateData(data);
        t.setBlockRules(blockRules);
        t.setBlockRuleData(blockRuleData);
        return t;
    }

    private StructureScanner() {
    }
}
