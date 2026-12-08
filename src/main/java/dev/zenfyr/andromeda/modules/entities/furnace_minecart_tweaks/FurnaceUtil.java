package dev.zenfyr.andromeda.modules.entities.furnace_minecart_tweaks;

import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

public class FurnaceUtil {

  public static OptionalInt getItemFuel(
      ServerLevel level, ItemStack fuel, Entity furnace, ItemStack tool, @Nullable Player player) {
    if (!fuel.has(DataComponents.COOKING_FUEL)) return OptionalInt.empty();

    LootContext context = new LootContext.Builder(new LootParams.Builder(level)
            .withParameter(LootContextParams.TARGET_ENTITY, furnace)
            .withParameter(LootContextParams.TOOL, tool)
            .withOptionalParameter(LootContextParams.INTERACTING_ENTITY, player)
            .create(LootContextParamSets.ENTITY_INTERACT))
        .create(Optional.empty());

    return OptionalInt.of(fuel.get(DataComponents.COOKING_FUEL).burnTime().get(context, 0));
  }
}
