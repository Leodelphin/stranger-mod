package ru.neznakomets.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import ru.neznakomets.StrangerMod;
import ru.neznakomets.StrangerModClient;
import ru.neznakomets.StrangerEntity;
import ru.neznakomets.model.StrangerModel;
import ru.neznakomets.state.StrangerRenderState;

public final class StrangerRenderer extends MobRenderer<StrangerEntity, StrangerRenderState, StrangerModel> {
    private static final Identifier TEXTURE = StrangerMod.id("textures/entity/stranger.png");

    public StrangerRenderer(EntityRendererProvider.Context context) {
        super(context, new StrangerModel(context.bakeLayer(StrangerModClient.STRANGER_LAYER)), 0.35f);
    }

    @Override
    public StrangerRenderState createRenderState() {
        return new StrangerRenderState();
    }

    @Override
    public Identifier getTextureLocation(StrangerRenderState state) {
        return TEXTURE;
    }
}
