package darkorg.globalblockhardness.mixin;

import darkorg.globalblockhardness.config.GlobalBlockHardnessConfig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public class MixinInventory {
    @Inject(method = "getDestroySpeed", at = @At("TAIL"), cancellable = true)
    private void globalblockhardness$getDestroySpeed(BlockState pBlockState, CallbackInfoReturnable<Float> pCallbackInfoReturnable) {
        Block block = pBlockState.getBlock();
        float multiplier = GlobalBlockHardnessConfig.getMultiplier(block);

        if (multiplier <= 0.0F) {
            pCallbackInfoReturnable.setReturnValue(Float.MAX_VALUE);
        } else if (multiplier != 1.0F) {
            pCallbackInfoReturnable.setReturnValue(pCallbackInfoReturnable.getReturnValue() / multiplier);
        }
    }
}
