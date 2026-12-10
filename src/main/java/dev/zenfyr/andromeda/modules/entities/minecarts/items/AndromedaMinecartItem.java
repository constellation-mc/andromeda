package dev.zenfyr.andromeda.modules.entities.minecarts.items;

import dev.zenfyr.andromeda.common.util.Keeper;
import dev.zenfyr.pulsar.api.util.MakeSure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;

public class AndromedaMinecartItem<T extends AbstractMinecart> extends Item {

  private final Keeper<EntityType<T>> keeper;

  public AndromedaMinecartItem(Keeper<EntityType<T>> keeper, Properties settings) {
    super(settings);
    this.keeper = keeper;
  }

  protected void onCreate(ItemStack stack, T entity) {}

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    BlockPos blockPos = context.getClickedPos();
    BlockState blockState = level.getBlockState(blockPos);
    if (!blockState.is(BlockTags.RAILS)) {
      return InteractionResult.FAIL;
    } else {
      ItemStack itemStack = context.getItemInHand();
      if (!level.isClientSide()) {
        RailShape railShape = blockState.getBlock() instanceof BaseRailBlock
            ? blockState.getValue(((BaseRailBlock) blockState.getBlock()).getShapeProperty())
            : RailShape.NORTH_SOUTH;
        double d = 0.0;
        if (railShape.isSlope()) {
          d = 0.5;
        }

        T minecart =
            MakeSure.notNull(this.keeper.orThrow().create(level, EntitySpawnReason.DISPENSER));
        minecart.setPos(
            (double) blockPos.getX() + 0.5,
            (double) blockPos.getY() + 0.0625 + d,
            (double) blockPos.getZ() + 0.5);

        onCreate(itemStack, minecart);

        var customName = itemStack.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
          minecart.setCustomName(customName);
        }

        level.addFreshEntity(minecart);
        level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, blockPos);
      }

      itemStack.shrink(1);
      return InteractionResult.SUCCESS;
    }
  }
}
