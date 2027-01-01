package com.skd.warhost.structure.worldgen;

import com.mojang.serialization.Codec;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class WarhostStructureFeature extends Feature<NoneFeatureConfiguration> {
    public WarhostStructureFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        try {
            StructureTemplateManager.loadFromResource("/assets/warhost/template/BrigandHighwayMan.aws");
            java.util.List<String> names = StructureTemplateManager.getNames();
            if (names.isEmpty()) return false;
            StructureTemplate template = StructureTemplateManager.get(names.get(0));
            if (template == null || template.getTemplateData() == null) return false;
            short[] data = template.getTemplateData();
            int sx = template.sizeX, sy = template.sizeY, sz = template.sizeZ;
            int placed = 0;
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    for (int x = 0; x < sx; x++) {
                        int idx = (y * sx * sz) + (z * sx) + x;
                        if (idx >= data.length) continue;
                        int ruleId = data[idx];
                        if (ruleId == 0) continue;
                        String blockName = template.getBlockRules().getOrDefault(ruleId, "minecraft:stone");
                        String ruleData = template.getBlockRuleData().get(ruleId);
                        net.minecraft.world.level.block.state.BlockState state = ruleData != null
                                ? com.skd.warhost.structure.converter.BlockStateConverter.convertFromRuleData(ruleData)
                                : com.skd.warhost.structure.converter.BlockStateConverter.convert(blockName, 0);
                        BlockPos pos = origin.offset(x - template.offsetX, y - template.offsetY, z - template.offsetZ);
                        level.setBlock(pos, state, 3);
                        placed++;
                    }
                }
            }
            return placed > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
