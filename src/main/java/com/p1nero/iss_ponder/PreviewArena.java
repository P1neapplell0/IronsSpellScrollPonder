package com.p1nero.iss_ponder;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PreviewArena {
    public static final String TARGET_TAG = "iss_ponder_preview_entity";
    public static final String PROJECTED_MOUNT_TAG = "iss_ponder_projected_mount";
    public static final int HALF_WIDTH = 3;
    public static final int HALF_DEPTH = 5;

    private PreviewArena() {
    }

    public static BlockState floor(int x, int z) {
        return ((x + z) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState();
    }
}
