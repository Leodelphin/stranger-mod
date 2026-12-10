package ru.neznakomets;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;

import ru.neznakomets.model.StrangerModel;
import ru.neznakomets.renderer.StrangerRenderer;

public final class StrangerModClient implements ClientModInitializer {
    public static final ModelLayerLocation STRANGER_LAYER = new ModelLayerLocation(StrangerMod.id("stranger"), "main");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(STRANGER_LAYER, StrangerModel::createBodyLayer);
        EntityRenderers.register(StrangerEntities.STRANGER, StrangerRenderer::new);
    }
}
