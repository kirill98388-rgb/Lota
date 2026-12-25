package io.github.kirill98388rgb.lota.client;

import io.github.kirill98388rgb.lota.CherepEntity;
import io.github.kirill98388rgb.lota.LotaMod;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/** Модель крылатого черепа: геометрия из CherepGeometry, движения из CherepAnimation. */
public class CherepModel extends HierarchicalModel<CherepEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(LotaMod.MOD_ID, "cherep"), "main");
    /** Размер модели в мире: 1.0 = обычный масштаб моба, где 16 пикселей равны блоку. */
    static final float SIZE = 0.21F;
    private static final float DEG = (float) (Math.PI / 180.0);

    private final ModelPart root;
    private final ModelPart mob;
    private final ModelPart head;
    private final ModelPart wingLeft;
    private final ModelPart wingRight;
    private final ModelPart tail;

    public CherepModel(ModelPart root) {
        this.root = root;
        this.mob = root.getChild("mob");
        this.head = this.mob.getChild("head");
        this.wingLeft = this.mob.getChild("wing_l").getChild("wing_l_flap");
        this.wingRight = this.mob.getChild("wing_r").getChild("wing_r_flap");
        this.tail = this.mob.getChild("tail").getChild("tail_sway");
    }

    public static LayerDefinition createBodyLayer() {
        return CherepGeometry.createLayer();
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    /** Размер черепа в последнем кадре: от 0 (ещё не появился) до 1. */
    float currentScale() {
        return this.mob.visible ? this.mob.xScale : 0.0F;
    }

    @Override
    public void setupAnim(CherepEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float ticks = entity.getStateTime(ageInTicks);
        CherepAnimation pose = switch (entity.getState()) {
            case CherepEntity.SPAWNING -> CherepAnimation.spawn(ticks);
            case CherepEntity.LEAVING -> CherepAnimation.leave(ticks);
            default -> CherepAnimation.idle(ticks);
        };
        this.mob.visible = pose.scale > 0.001F;
        this.mob.y = CherepGeometry.ORIGIN_Y - pose.rise * 16.0F / SIZE;
        this.mob.yRot = -pose.spin * DEG;
        this.mob.xScale = pose.scale;
        this.mob.yScale = pose.scale;
        this.mob.zScale = pose.scale;
        this.head.zRot = -pose.tilt * DEG;
        this.wingLeft.zRot = pose.flap * DEG;
        this.wingRight.zRot = -pose.flap * DEG;
        this.tail.zRot = -pose.sway * DEG;
    }
}
