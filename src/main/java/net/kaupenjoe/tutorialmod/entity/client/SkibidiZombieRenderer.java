package net.kaupenjoe.tutorialmod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.kaupenjoe.tutorialmod.entity.custom.SkibidiZombieEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;

public class SkibidiZombieRenderer extends MobRenderer<SkibidiZombieEntity, ZombieRenderState, SkibidiZombieModel> {
    private static final ResourceLocation ZOMBIE_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

    public SkibidiZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new SkibidiZombieModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.addLayer(new SkibidiHeadLayer(this));
    }

    @Override
    public ZombieRenderState createRenderState() {
        return new ZombieRenderState();
    }

    @Override
    public void extractRenderState(SkibidiZombieEntity entity, ZombieRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieRenderState state) {
        return ZOMBIE_TEXTURE;
    }

    @Override
    protected void setupRotations(ZombieRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        if (state.deathTime <= 0.0F) {
            // Брейкданс: непрерывное вращение всего тела, 1 оборот в секунду (18°/тик)
            float spin = state.ageInTicks * 18.0F;
            poseStack.mulPose(Axis.YP.rotationDegrees(-spin));
        }
    }
}
