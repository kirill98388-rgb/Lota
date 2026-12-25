package io.github.kirill98388rgb.lota.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.kirill98388rgb.lota.CherepEntity;
import io.github.kirill98388rgb.lota.LotaMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class CherepRenderer extends MobRenderer<CherepEntity, CherepModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(LotaMod.MOD_ID, "textures/entity/cherep.png");
    private static final float SHADOW = 0.25F;

    public CherepRenderer(EntityRendererProvider.Context context) {
        super(context, new CherepModel(context.bakeLayer(CherepModel.LAYER)), SHADOW);
    }

    @Override
    public ResourceLocation getTextureLocation(CherepEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(CherepEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partialTick, poseStack, buffer, light);
        this.shadowRadius = SHADOW * this.model.currentScale(); // тень растёт вместе с черепом
    }

    @Override
    protected void scale(CherepEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(CherepModel.SIZE, CherepModel.SIZE, CherepModel.SIZE);
    }

    @Override
    protected int getBlockLightLevel(CherepEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 10); // слабое призрачное свечение в темноте
    }
}
