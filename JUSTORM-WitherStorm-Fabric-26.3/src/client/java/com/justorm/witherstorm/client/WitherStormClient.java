package com.justorm.witherstorm.client;

import com.justorm.witherstorm.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.WitherBossRenderer;

public final class WitherStormClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.WITHER_STORM, WitherBossRenderer::new);
    }
}
