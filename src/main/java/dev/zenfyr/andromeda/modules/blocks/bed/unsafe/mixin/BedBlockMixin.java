package dev.zenfyr.andromeda.modules.blocks.bed.unsafe.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.zenfyr.andromeda.modules.blocks.bed.unsafe.Unsafe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBedBlock.class)
abstract class BedBlockMixin {

  @ModifyExpressionValue(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;destroyOnUse()Z"),
      method = "useWithoutItem")
  private boolean andromeda$explode(
      boolean original, @Local(argsOnly = true, name = "level") Level level) {
    if (level.isClientSide()) return original;

    return original || level.am$get(Unsafe.CONFIG).available;
  }
}
