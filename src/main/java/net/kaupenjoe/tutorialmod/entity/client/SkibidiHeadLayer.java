package net.kaupenjoe.tutorialmod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Рисует блок из слота HEAD прямо на голове модели (адаптировано под 1.21.3 RenderState). */
public class SkibidiHeadLayer extends RenderLayer<ZombieRenderState, SkibidiZombieModel> {

    public SkibidiHeadLayer(SkibidiZombieRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       ZombieRenderState state, float netHeadYaw, float headPitch) {
        ItemStack headStack = state.headItem;
        if (headStack.isEmpty() || !(headStack.getItem() instanceof BlockItem blockItem)) {
            return;
        }

        poseStack.pushPose();
        // Переходим в систему координат головы (учитывает всю её анимацию)
        this.getParentModel().getHead().translateAndRotate(poseStack);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.625F, -0.625F, -0.625F);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                blockItem.getBlock().defaultBlockState(),
                poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
