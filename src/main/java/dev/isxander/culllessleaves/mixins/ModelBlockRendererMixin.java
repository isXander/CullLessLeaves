package dev.isxander.culllessleaves.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.culllessleaves.CullLessLeaves;
import dev.isxander.culllessleaves.Cullable;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Block.shouldRenderFace no longer receives the level or position, so the check
 * hooks the model renderer, which still has both.
 */
@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
    @ModifyExpressionValue(
            method = "shouldRenderFace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"
            )
    )
    private boolean shouldCullLeafSide(boolean shouldRender, BlockAndTintGetter level, BlockState state, Direction side, BlockPos neighborPos) {
        if (shouldRender && CullLessLeaves.getConfig().enabled && state.getBlock() instanceof Cullable cullable) {
            return !cullable.cll$shouldCullSide(state, level, neighborPos.relative(side.getOpposite()), side);
        }
        return shouldRender;
    }
}
