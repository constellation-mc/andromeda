package dev.zenfyr.andromeda.modules.items.pouches.client;

import dev.zenfyr.andromeda.modules.items.pouches.PouchesMain;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class PouchesClient {

  public static void init() {
    EntityRenderers.register(
        BuiltInClientRegistries.ENTITY_RENDERER,
        PouchesMain.POUCH.orThrow(),
        ThrownItemRenderer::new);
  }
}
