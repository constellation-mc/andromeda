package dev.zenfyr.andromeda.modules.entities.boats.items;

import dev.zenfyr.andromeda.common.util.MiscUtil;
import dev.zenfyr.pulsar.api.util.MakeSure;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AndromedaBoatItem<T extends AbstractBoat> extends Item {

  private static final Predicate<Entity> RIDERS =
      EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
  private final Supplier<EntityType<?>> keeper;

  public AndromedaBoatItem(Supplier<EntityType<?>> keeper, Properties settings) {
    super(settings);
    this.keeper = keeper;
  }

  @Override
  public InteractionResult use(Level level, Player user, InteractionHand hand) {
    ItemStack itemStack = user.getItemInHand(hand);
    HitResult hitResult = getPlayerPOVHitResult(level, user, ClipContext.Fluid.ANY);
    if (hitResult.getType() == HitResult.Type.MISS) {
      return InteractionResult.PASS;
    } else {
      Vec3 vec3d = user.getViewVector(1.0F);
      List<Entity> list = level.getEntities(
          user, user.getBoundingBox().expandTowards(vec3d.scale(5.0)).inflate(1.0), RIDERS);
      if (!list.isEmpty()) {
        Vec3 vec3d2 = user.getEyePosition();

        for (Entity entity : list) {
          AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
          if (box.contains(vec3d2)) {
            return InteractionResult.PASS;
          }
        }
      }

      if (hitResult.getType() == HitResult.Type.BLOCK) {
        T furnace =
            (T) MakeSure.notNull(this.keeper.get().create(level, EntitySpawnReason.DISPENSER));
        furnace.setPos(
            hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z);

        furnace.setYRot(user.getYRot());
        if (!level.noCollision(furnace, furnace.getBoundingBox())) {
          return InteractionResult.FAIL;
        } else {
          if (!level.isClientSide()) {
            level.addFreshEntity(furnace);
            level.gameEvent(
                user, GameEvent.ENTITY_PLACE, MiscUtil.vec3dAsBlockPos(hitResult.getLocation()));
            if (!user.getAbilities().instabuild) {
              itemStack.shrink(1);
            }
          }

          user.awardStat(Stats.ITEM_USED.get(this));
          return InteractionResult.SUCCESS;
        }
      } else {
        return InteractionResult.PASS;
      }
    }
  }
}
