package net.kaupenjoe.tutorialmod.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SkibidiZombieEntity extends Zombie {

    public SkibidiZombieEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
        // Белый блок на голове ("унитаз" из мема). Можно заменить на Items.QUARTZ_BLOCK
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.WHITE_CONCRETE));
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.SCALE, 5.0D)                 // <-- гигант в 5 раз
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0D); // не зовёт подмогу
    }

    @Override
    protected void registerGoals() {
        // Пусто: босс не ходит и не атакует — он вечно танцует на месте.
        // Хотите обычного бойца — вызовите super.registerGoals().
    }

    @Override
    public void tick() {
        super.tick();
        // Подпрыгивание раз в секунду (серверная часть анимации)
        if (!this.level().isClientSide && this.onGround() && this.tickCount % 20 == 0) {
            this.getJumpControl().jump();
        }
    }

    @Override
    protected void jumpFromGround() {
        super.jumpFromGround();
        // Для 10-блокового гиганта обычный прыжок мелковат — усиливаем
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, motion.y * 1.8D, motion.z);
        this.hasImpulse = true;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false; // босс не горит на солнце
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false; // не деспавнится
    }
}
