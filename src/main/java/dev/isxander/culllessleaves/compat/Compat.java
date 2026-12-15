package dev.isxander.culllessleaves.compat;

import net.minecraft.client.Minecraft;

public class Compat {
    /**
     * Minecraft 26.x replaced the fancy/fast graphics modes with a "Cutout Leaves" option,
     * which Sodium's leaves quality setting also controls.
     */
    public static boolean isFancyLeaves() {
        return Minecraft.getInstance().options.cutoutLeaves().get();
    }
}
