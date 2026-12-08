package dev.zenfyr.andromeda.modules.blocks.bed.safe.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.zenfyr.andromeda.modules.blocks.bed.safe.Safe;
import dev.zenfyr.pulsar.api.util.TextUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBedBlock.class)
abstract class BedBlockMixin extends Block {

  public BedBlockMixin(Properties settings) {
    super(settings);
  }

  @ModifyExpressionValue(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;destroyOnUse()Z"),
      method = "useWithoutItem")
  public boolean andromeda$onUse(
      boolean original,
      @Local(argsOnly = true, name = "level") Level level,
      @Local(argsOnly = true, name = "pos") BlockPos pos,
      @Local(argsOnly = true, name = "player") Player player) {
    if (level.isClientSide()) return original;

    if (original && level.am$get(Safe.CONFIG).available) {
      player.sendOverlayMessage(TextUtil.translatable("action.andromeda.safebeds"));
      return false;
    }
    return original;
  }
}
