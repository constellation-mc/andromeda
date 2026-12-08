package dev.zenfyr.andromeda.modules.entities.furnace_minecart_tweaks.mixin;

import dev.zenfyr.andromeda.common.Andromeda;
import dev.zenfyr.andromeda.modules.entities.furnace_minecart_tweaks.FurnaceMinecartTweaks;
import dev.zenfyr.andromeda.modules.entities.furnace_minecart_tweaks.FurnaceUtil;
import dev.zenfyr.pulsar.api.itemstack.ItemStackUtil;
import dev.zenfyr.pulsar.api.platform.SupportUtil;
import dev.zenfyr.pulsar.api.reflection.Reflect;
import dev.zenfyr.pulsar.api.util.ExceptionUtil;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecartFurnace.class)
abstract class FurnaceMinecartIntakeMixin extends AbstractMinecart {

  // stfu IDEA.
  @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
  @Unique private static final Optional<Field> fb$pauseFuel = SupportUtil.fallback(
      "fabrication",
      () -> Reflect.findField(MinecartFurnace.class, "fabrication$pauseFuel"),
      Optional::empty);

  @Shadow
  public int fuel;

  protected FurnaceMinecartIntakeMixin(EntityType<?> entityType, Level level) {
    super(entityType, level);
  }

  @Inject(at = @At("HEAD"), method = "tick")
  private void andromeda$tick(CallbackInfo ci) {
    if (!Andromeda.MAIN.get(FurnaceMinecartTweaks.CONFIG).takeFuelWhenLow) return;

    if (!this.level().isClientSide() && this.fuel < 100) {
      if (level().getGameTime() % 20 == 0) {
        if (fb$pauseFuel
            .map(f -> ExceptionUtil.supply(() -> f.getInt(this)) > 0)
            .orElse(false)) return;

        AbstractMinecart entity = this.level()
            .getEntitiesOfClass(
                AbstractMinecart.class,
                this.getBoundingBox().inflate(1.5, 0, 1.5),
                Container.class::isInstance)
            .stream()
            .min(Comparator.comparingDouble(value -> value.distanceToSqr(this)))
            .orElse(null);

        if (entity instanceof Container inventory) {
          for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack stack = inventory.getItem(i);
            var fuel =
                FurnaceUtil.getItemFuel((ServerLevel) this.level(), stack, this, stack, null);

            if (fuel.isPresent()) {
              int itemFuel = fuel.getAsInt();
              if ((this.fuel + (itemFuel * 2.25))
                  <= Andromeda.MAIN.get(FurnaceMinecartTweaks.CONFIG).maxFuel) {
                ItemStackTemplate reminder = stack.getCraftingRemainder();
                if (reminder != null)
                  ItemStackUtil.spawn(entity.position(), reminder.create(), level());
                stack.shrink(1);

                this.fuel += (int) (itemFuel * 2.25);
              }
              break;
            }
          }
        }
      }
    }
  }
}
