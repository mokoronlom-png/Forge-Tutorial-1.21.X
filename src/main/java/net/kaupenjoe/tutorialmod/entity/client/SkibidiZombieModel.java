package net.kaupenjoe.tutorialmod.entity.client;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.util.Mth;

public class SkibidiZombieModel extends ZombieModel<ZombieRenderState> {

    public SkibidiZombieModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(ZombieRenderState state) {
        super.setupAnim(state);
        if (state.deathTime > 0.0F) return;

        float ageInTicks = state.ageInTicks;
        float t = ageInTicks * 0.35F;

        // Руки крутятся "мельницей" (полный оборот ~за 18 тиков), в противофазе
        this.rightArm.xRot = (ageInTicks * 0.35F) % Mth.TWO_PI;
        this.leftArm.xRot = (ageInTicks * 0.35F + Mth.PI) % Mth.TWO_PI;
        this.rightArm.yRot = 0.0F;
        this.leftArm.yRot = 0.0F;
        this.rightArm.zRot = 0.5F + Mth.sin(t) * 0.35F;
        this.leftArm.zRot = -0.5F - Mth.sin(t) * 0.35F;

        // Ноги поочерёдно выбрасываются вперёд-назад и разводятся в стороны
        this.rightLeg.xRot = Mth.sin(t * 2.0F) * 1.2F;
        this.leftLeg.xRot = -Mth.sin(t * 2.0F) * 1.2F;
        this.rightLeg.yRot = 0.0F;
        this.leftLeg.yRot = 0.0F;
        this.rightLeg.zRot = 0.3F + Mth.cos(t) * 0.2F;
        this.leftLeg.zRot = -0.3F - Mth.cos(t) * 0.2F;

        // Голова качается в такт (блок на голове двигается вместе с ней)
        this.head.xRot = Mth.sin(t * 2.0F) * 0.4F;
        this.head.yRot = Mth.sin(t) * 0.6F;
        this.hat.copyFrom(this.head);

        // Корпус наклонён и пульсирует
        this.body.xRot = 0.3F + Mth.sin(t * 2.0F) * 0.15F;
    }
}
