package io.github.kirill98388rgb.lota.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Геометрия крылатого черепа. Файл создаётся скриптом tools/gen_model.py, руками не редактировать. */
final class CherepGeometry {
    /** Высота начала координат модели в пикселях (ось Y модели направлена вниз). */
    static final float ORIGIN_Y = -9.0F;

    private CherepGeometry() {
    }

    static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition mob = mesh.getRoot().addOrReplaceChild("mob", CubeListBuilder.create(),
                PartPose.offset(0.0F, ORIGIN_Y, 0.0F));

        mob.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(49, 29).addBox(-8.0F, -16.0F, -6.0F, 16.0F, 2.0F, 12.0F)
                .texOffs(85, 0).addBox(-10.0F, -14.0F, -8.0F, 20.0F, 2.0F, 16.0F)
                .texOffs(0, 0).addBox(-12.0F, -12.0F, -8.0F, 24.0F, 10.0F, 18.0F)
                .texOffs(7, 78).addBox(-12.0F, -12.0F, -10.0F, 24.0F, 2.0F, 2.0F)
                .texOffs(78, 84).addBox(-12.0F, -10.0F, -10.0F, 3.0F, 1.0F, 2.0F)
                .texOffs(89, 84).addBox(-12.0F, -5.0F, -10.0F, 3.0F, 1.0F, 2.0F)
                .texOffs(28, 84).addBox(-5.0F, -10.0F, -10.0F, 10.0F, 1.0F, 2.0F)
                .texOffs(53, 84).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 1.0F, 2.0F)
                .texOffs(100, 84).addBox(9.0F, -10.0F, -10.0F, 3.0F, 1.0F, 2.0F)
                .texOffs(111, 84).addBox(9.0F, -5.0F, -10.0F, 3.0F, 1.0F, 2.0F)
                .texOffs(119, 69).addBox(-12.0F, -9.0F, -10.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(85, 69).addBox(-4.0F, -9.0F, -10.0F, 8.0F, 4.0F, 2.0F)
                .texOffs(128, 69).addBox(10.0F, -9.0F, -10.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(60, 78).addBox(-12.0F, -4.0F, -10.0F, 24.0F, 2.0F, 2.0F)
                .texOffs(158, 0).addBox(-8.0F, -2.0F, -10.0F, 16.0F, 2.0F, 16.0F)
                .texOffs(164, 78).addBox(-3.5F, 0.0F, -10.0F, 3.0F, 2.0F, 2.0F)
                .texOffs(122, 84).addBox(-3.0F, 2.0F, -10.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(175, 78).addBox(0.5F, 0.0F, -10.0F, 3.0F, 2.0F, 2.0F)
                .texOffs(131, 84).addBox(1.0F, 2.0F, -10.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        mob.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(106, 29).addBox(-10.0F, -7.0F, -7.0F, 10.0F, 4.0F, 10.0F)
                .texOffs(118, 45).addBox(-9.0F, -8.0F, -6.0F, 9.0F, 1.0F, 9.0F)
                .texOffs(155, 45).addBox(-9.0F, -3.0F, -6.0F, 9.0F, 1.0F, 9.0F)
                .texOffs(147, 29).addBox(0.0F, -7.0F, -7.0F, 10.0F, 4.0F, 10.0F)
                .texOffs(192, 45).addBox(0.0F, -8.0F, -6.0F, 9.0F, 1.0F, 9.0F)
                .texOffs(0, 58).addBox(0.0F, -3.0F, -6.0F, 9.0F, 1.0F, 9.0F)
                .texOffs(0, 29).addBox(-8.0F, -1.0F, -5.0F, 16.0F, 7.0F, 8.0F)
                .texOffs(79, 45).addBox(-6.0F, 6.0F, -4.0F, 12.0F, 4.0F, 7.0F)
                .texOffs(70, 58).addBox(-4.0F, 10.0F, -3.0F, 8.0F, 4.0F, 6.0F)
                .texOffs(0, 45).addBox(-11.0F, -8.0F, 3.0F, 22.0F, 8.0F, 4.0F)
                .texOffs(158, 58).addBox(-9.0F, 0.0F, 3.0F, 18.0F, 6.0F, 3.0F)
                .texOffs(34, 69).addBox(-7.0F, 6.0F, 3.0F, 14.0F, 5.0F, 2.0F)
                .texOffs(113, 78).addBox(-5.0F, 11.0F, 3.0F, 10.0F, 3.0F, 1.0F)
                .texOffs(185, 69).addBox(-2.0F, -7.0F, 7.0F, 4.0F, 3.0F, 2.0F)
                .texOffs(151, 78).addBox(-2.0F, -3.0F, 7.0F, 4.0F, 2.0F, 2.0F)
                .texOffs(198, 69).addBox(-1.5F, 1.0F, 6.0F, 3.0F, 3.0F, 2.0F)
                .texOffs(140, 84).addBox(-1.5F, 7.0F, 5.0F, 3.0F, 2.0F, 1.0F)
                .texOffs(240, 78).addBox(-3.0F, -4.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(247, 78).addBox(-2.0F, -3.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(0, 84).addBox(-1.0F, -4.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(7, 84).addBox(0.0F, -3.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(14, 84).addBox(1.0F, -4.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(21, 84).addBox(2.0F, -3.0F, -8.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(37, 58).addBox(-4.0F, 14.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                .texOffs(201, 58).addBox(-3.5F, 16.0F, -3.5F, 7.0F, 2.0F, 7.0F)
                .texOffs(230, 58).addBox(-3.0F, 18.0F, -3.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition wingLeft = mob.addOrReplaceChild("wing_l", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-10.0F, -14.0F, 6.0F, 0.0F, 0.43633F, 0.0F));
        wingLeft.addOrReplaceChild("wing_l_flap", CubeListBuilder.create()
                .texOffs(137, 69).addBox(-20.0F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(0, 69).addBox(-18.0F, -12.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(99, 58).addBox(-16.0F, -12.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(117, 58).addBox(-14.0F, -10.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(53, 45).addBox(-12.0F, -10.0F, -1.0F, 4.0F, 10.0F, 2.0F)
                .texOffs(188, 29).addBox(-8.0F, -8.0F, -1.0F, 4.0F, 12.0F, 2.0F)
                .texOffs(223, 0).addBox(-4.0F, -8.0F, -1.0F, 2.0F, 14.0F, 2.0F)
                .texOffs(214, 29).addBox(-2.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.ZERO);

        PartDefinition wingRight = mob.addOrReplaceChild("wing_r", CubeListBuilder.create(),
                PartPose.offsetAndRotation(10.0F, -14.0F, 6.0F, 0.0F, -0.43633F, 0.0F));
        wingRight.addOrReplaceChild("wing_r_flap", CubeListBuilder.create()
                .texOffs(146, 69).addBox(18.0F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(9, 69).addBox(16.0F, -12.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(108, 58).addBox(14.0F, -12.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(126, 58).addBox(12.0F, -10.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(66, 45).addBox(8.0F, -10.0F, -1.0F, 4.0F, 10.0F, 2.0F)
                .texOffs(201, 29).addBox(4.0F, -8.0F, -1.0F, 4.0F, 12.0F, 2.0F)
                .texOffs(232, 0).addBox(2.0F, -8.0F, -1.0F, 2.0F, 14.0F, 2.0F)
                .texOffs(223, 29).addBox(0.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.ZERO);

        PartDefinition tail = mob.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, -0.69813F, 0.0F));
        tail.addOrReplaceChild("tail_sway", CubeListBuilder.create()
                .texOffs(135, 58).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(136, 78).addBox(6.0F, -1.0F, -1.0F, 5.0F, 2.0F, 2.0F)
                .texOffs(144, 58).addBox(5.0F, 0.0F, -1.0F, 1.0F, 8.0F, 2.0F)
                .texOffs(238, 69).addBox(11.0F, 0.0F, -1.0F, 1.0F, 3.0F, 2.0F)
                .texOffs(27, 69).addBox(4.0F, 1.0F, -1.0F, 1.0F, 6.0F, 2.0F)
                .texOffs(149, 84).addBox(6.0F, 1.0F, -1.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(156, 84).addBox(10.0F, 1.0F, -1.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(151, 58).addBox(12.0F, 1.0F, -1.0F, 1.0F, 8.0F, 2.0F)
                .texOffs(78, 69).addBox(13.0F, 3.0F, -1.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(220, 69).addBox(0.0F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(245, 69).addBox(6.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F)
                .texOffs(164, 69).addBox(11.0F, 6.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(186, 78).addBox(7.0F, 7.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(171, 69).addBox(10.0F, 7.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(163, 84).addBox(14.0F, 7.0F, -1.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(0, 78).addBox(2.0F, 8.0F, -1.0F, 1.0F, 3.0F, 2.0F)
                .texOffs(178, 69).addBox(9.0F, 8.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(170, 84).addBox(1.0F, 9.0F, -1.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(195, 78).addBox(3.0F, 10.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(204, 78).addBox(7.0F, 10.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(213, 78).addBox(5.0F, 11.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(106, 69).addBox(17.0F, 3.0F, -1.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(18, 69).addBox(16.0F, 4.0F, -1.5F, 1.0F, 5.0F, 3.0F)
                .texOffs(229, 69).addBox(20.0F, 4.0F, -1.5F, 1.0F, 2.0F, 3.0F)
                .texOffs(155, 69).addBox(15.0F, 5.0F, -1.5F, 1.0F, 3.0F, 3.0F)
                .texOffs(222, 78).addBox(14.0F, 6.0F, -1.5F, 1.0F, 1.0F, 3.0F)
                .texOffs(67, 69).addBox(17.0F, 6.0F, -1.5F, 2.0F, 4.0F, 3.0F)
                .texOffs(209, 69).addBox(19.0F, 7.0F, -1.5F, 2.0F, 2.0F, 3.0F)
                .texOffs(231, 78).addBox(19.0F, 9.0F, -1.5F, 1.0F, 1.0F, 3.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 256, 256);
    }
}
