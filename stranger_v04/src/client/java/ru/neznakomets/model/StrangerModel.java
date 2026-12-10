package ru.neznakomets.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import ru.neznakomets.state.StrangerRenderState;

/** Простая гуманоидная модель с пропорциями игрока Minecraft. */
public final class StrangerModel extends EntityModel<StrangerRenderState> {
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public StrangerModel(ModelPart root) {
        super(root);
        head = root.getChild(PartNames.HEAD);
        leftArm = root.getChild(PartNames.LEFT_ARM);
        rightArm = root.getChild(PartNames.RIGHT_ARM);
        leftLeg = root.getChild(PartNames.LEFT_LEG);
        rightLeg = root.getChild(PartNames.RIGHT_LEG);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(PartNames.HEAD,
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8),
                PartPose.offset(0, 0, 0));
        root.addOrReplaceChild(PartNames.BODY,
                CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4),
                PartPose.offset(0, 0, 0));
        root.addOrReplaceChild(PartNames.RIGHT_ARM,
                CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4),
                PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild(PartNames.LEFT_ARM,
                CubeListBuilder.create().texOffs(40, 32).addBox(-1, -2, -2, 4, 12, 4),
                PartPose.offset(5, 2, 0));
        root.addOrReplaceChild(PartNames.RIGHT_LEG,
                CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4),
                PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild(PartNames.LEFT_LEG,
                CubeListBuilder.create().texOffs(0, 32).addBox(-2, 0, -2, 4, 12, 4),
                PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(StrangerRenderState state) {
        super.setupAnim(state);
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        float speed = state.walkAnimationSpeed;
        float pos = state.walkAnimationPos;
        rightArm.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 2.0f * speed * 0.5f;
        leftArm.xRot = Mth.cos(pos * 0.6662f) * 2.0f * speed * 0.5f;
        rightLeg.xRot = Mth.cos(pos * 0.6662f) * 1.4f * speed;
        leftLeg.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 1.4f * speed;
    }
}
