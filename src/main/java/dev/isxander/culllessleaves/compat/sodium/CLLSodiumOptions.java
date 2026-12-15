package dev.isxander.culllessleaves.compat.sodium;

import dev.isxander.culllessleaves.CullLessLeaves;
import dev.isxander.culllessleaves.config.CullLessLeavesConfig;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Adds the Cull Less Leaves options to Sodium's video settings screen.
 */
public class CLLSodiumOptions implements ConfigEntryPoint {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("cull-less-leaves", path);
    }

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        CullLessLeavesConfig defaults = new CullLessLeavesConfig();
        builder.registerOwnModOptions()
                .addPage(builder.createOptionPage()
                        .setName(Component.translatable("cull-less-leaves.title"))
                        .addOptionGroup(builder.createOptionGroup()
                                .addOption(builder.createBooleanOption(id("enabled"))
                                        .setName(Component.translatable("cull-less-leaves.sodium.option.enabled"))
                                        .setTooltip(Component.translatable("cull-less-leaves.sodium.option.enabled.description"))
                                        .setDefaultValue(defaults.enabled)
                                        .setBinding(value -> CullLessLeaves.getConfig().enabled = value, () -> CullLessLeaves.getConfig().enabled)
                                        .setStorageHandler(CullLessLeavesConfig.INSTANCE::save)
                                        .setImpact(OptionImpact.MEDIUM)
                                        .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                                .addOption(builder.createIntegerOption(id("depth"))
                                        .setName(Component.translatable("cull-less-leaves.sodium.option.depth"))
                                        .setTooltip(Component.translatable("cull-less-leaves.option.depth.tooltip"))
                                        .setRange(1, 4, 1)
                                        .setValueFormatter(value -> Component.literal(Integer.toString(value)))
                                        .setDefaultValue(defaults.depth)
                                        .setBinding(value -> CullLessLeaves.getConfig().depth = value, () -> CullLessLeaves.getConfig().depth)
                                        .setStorageHandler(CullLessLeavesConfig.INSTANCE::save)
                                        .setImpact(OptionImpact.MEDIUM)
                                        .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                                .addOption(builder.createIntegerOption(id("random_rejection"))
                                        .setName(Component.translatable("cull-less-leaves.option.random_rejection"))
                                        .setTooltip(Component.translatable("cull-less-leaves.option.random_rejection.tooltip"))
                                        .setRange(0, 100, 10)
                                        .setValueFormatter(value -> Component.literal(value + "%"))
                                        .setDefaultValue((int) (defaults.randomRejection * 100f))
                                        .setBinding(value -> CullLessLeaves.getConfig().randomRejection = value / 100f, () -> (int) (CullLessLeaves.getConfig().randomRejection * 100f))
                                        .setStorageHandler(CullLessLeavesConfig.INSTANCE::save)
                                        .setImpact(OptionImpact.LOW)
                                        .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                                .addOption(builder.createBooleanOption(id("fast_mangrove_roots_culling"))
                                        .setName(Component.translatable("cull-less-leaves.option.fast_mangrove_roots_culling"))
                                        .setTooltip(Component.translatable("cull-less-leaves.option.fast_mangrove_roots_culling.tooltip"))
                                        .setDefaultValue(defaults.fastMangroveRootsCulling)
                                        .setBinding(value -> CullLessLeaves.getConfig().fastMangroveRootsCulling = value, () -> CullLessLeaves.getConfig().fastMangroveRootsCulling)
                                        .setStorageHandler(CullLessLeavesConfig.INSTANCE::save)
                                        .setImpact(OptionImpact.LOW)
                                        .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))));
    }
}
