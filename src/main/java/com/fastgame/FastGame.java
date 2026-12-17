package com.fastgame;

import net.minecraftforge.fml.common.Mod;

@Mod(
        modid = FastGame.MOD_ID,
        name = FastGame.NAME,
        version = FastGame.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        updateJSON = FastGame.UPDATE_JSON_URL
)
public final class FastGame {
    public static final String MOD_ID = "fastgame";
    public static final String NAME = "FastGame";
    public static final String VERSION = "1.0.1";
    public static final String UPDATE_JSON_URL =
            "https://raw.githubusercontent.com/mathispeltier08-sketch/FastGame-1.12.2/mathispeltier08-sketch-fastgame-tree-miner-mod/src/main/resources/update.json";
}
