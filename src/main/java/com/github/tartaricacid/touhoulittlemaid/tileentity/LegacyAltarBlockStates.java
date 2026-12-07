package com.github.tartaricacid.touhoulittlemaid.tileentity;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Map;

import static java.util.Map.entry;

final class LegacyAltarBlockStates {
    // Minecraft 1.21.1 reports/blocks.json. Pillar states use consecutive IDs in X, Y, Z order.
    private static final Map<Integer, String> FIRST_STATE_IDS = Map.ofEntries(
            entry(130, "oak_log"), entry(133, "spruce_log"), entry(136, "birch_log"), entry(139, "jungle_log"),
            entry(142, "acacia_log"), entry(145, "cherry_log"), entry(148, "dark_oak_log"), entry(151, "mangrove_log"),
            entry(162, "stripped_spruce_log"), entry(165, "stripped_birch_log"), entry(168, "stripped_jungle_log"),
            entry(171, "stripped_acacia_log"), entry(174, "stripped_cherry_log"), entry(177, "stripped_dark_oak_log"),
            entry(180, "stripped_oak_log"), entry(183, "stripped_mangrove_log"),
            entry(189, "oak_wood"), entry(192, "spruce_wood"), entry(195, "birch_wood"), entry(198, "jungle_wood"),
            entry(201, "acacia_wood"), entry(204, "cherry_wood"), entry(207, "dark_oak_wood"), entry(210, "mangrove_wood"),
            entry(213, "stripped_oak_wood"), entry(216, "stripped_spruce_wood"), entry(219, "stripped_birch_wood"),
            entry(222, "stripped_jungle_wood"), entry(225, "stripped_acacia_wood"), entry(228, "stripped_cherry_wood"),
            entry(231, "stripped_dark_oak_wood"), entry(234, "stripped_mangrove_wood"),
            entry(2061, "red_wool"), entry(12742, "red_concrete"),
            entry(18579, "warped_stem"), entry(18582, "stripped_warped_stem"),
            entry(18585, "warped_hyphae"), entry(18588, "stripped_warped_hyphae"),
            entry(18596, "crimson_stem"), entry(18599, "stripped_crimson_stem"),
            entry(18602, "crimson_hyphae"), entry(18605, "stripped_crimson_hyphae"));
    private static final Direction.Axis[] PILLAR_AXES = {Direction.Axis.X, Direction.Axis.Y, Direction.Axis.Z};

    private LegacyAltarBlockStates() {
    }

    @Nullable
    static BlockState resolve(int id) {
        if (id == 0) {
            return Blocks.AIR.defaultBlockState();
        }
        for (int offset = 0; offset < PILLAR_AXES.length; offset++) {
            String name = FIRST_STATE_IDS.get(id - offset);
            if (name != null) {
                BlockState state = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name)).defaultBlockState();
                if (state.hasProperty(RotatedPillarBlock.AXIS)) {
                    return state.setValue(RotatedPillarBlock.AXIS, PILLAR_AXES[offset]);
                }
                return offset == 0 ? state : null;
            }
        }
        return null;
    }
}
