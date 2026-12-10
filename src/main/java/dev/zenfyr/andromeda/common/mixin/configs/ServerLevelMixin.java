package dev.zenfyr.andromeda.common.mixin.configs;

import dev.zenfyr.andromeda.bootstrap.ModuleManager;
import dev.zenfyr.andromeda.bootstrap.config.BaseConfig;
import dev.zenfyr.andromeda.bootstrap.config.ConfigDefinition;
import dev.zenfyr.andromeda.bootstrap.config.RegisterConfigEvent;
import dev.zenfyr.andromeda.common.Andromeda;
import dev.zenfyr.andromeda.common.config.DataConfigs;
import dev.zenfyr.andromeda.common.config.handler.GameConfigHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin extends Level implements DataConfigs.AttachmentGetter {

  @Unique private GameConfigHandler andromeda$configs;

  protected ServerLevelMixin(
      WritableLevelData levelData,
      ResourceKey<Level> dimension,
      RegistryAccess registryAccess,
      Holder<DimensionType> dimensionTypeRegistration,
      boolean isClientSide,
      int maxChainedNeighborUpdates) {
    super(
        levelData,
        dimension,
        registryAccess,
        dimensionTypeRegistration,
        isClientSide,
        maxChainedNeighborUpdates);
  }

  @Inject(
      at =
          @At(
              value = "FIELD",
              target =
                  "Lnet/minecraft/server/level/ServerLevel;chunkSource:Lnet/minecraft/server/level/ServerChunkCache;",
              ordinal = 0,
              shift = At.Shift.AFTER,
              opcode = Opcodes.PUTFIELD),
      method = "<init>")
  private void andromeda$initStates(CallbackInfo ci) {
    var manager = ModuleManager.get();
    this.andromeda$configs = new GameConfigHandler(
        manager,
        Andromeda.GAME,
        this.getServer().storageSource.getDimensionPath(this.dimension()).resolve("world_config"),
        RegisterConfigEvent.GAME);

    DataConfigs.get(this.getServer()).applyConfigs(this, this.dimension().identifier());
  }

  @Override
  public <T extends BaseConfig> T am$get(ConfigDefinition<T> module) {
    return this.andromeda$configs.get(module);
  }

  @Override
  public GameConfigHandler andromeda$getConfigs() {
    return andromeda$configs;
  }
}
