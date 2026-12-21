package net.kaupenjoe.tutorialmod.event;

import net.kaupenjoe.tutorialmod.TutorialMod;
import net.kaupenjoe.tutorialmod.entity.ModEntities;
import net.kaupenjoe.tutorialmod.entity.custom.SkibidiZombieEntity;
import net.kaupenjoe.tutorialmod.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = TutorialMod.MOD_ID)
public class PortalSummonHandler {
    public static final int SUMMON_DELAY_TICKS = 100;
    private static final List<ActivePortal> ACTIVE_PORTALS = new ArrayList<>();

    public static void startSummon(ServerLevel level, BlockPos pos) {
        ACTIVE_PORTALS.add(new ActivePortal(level, pos, level.getGameTime()));
        level.playSound(null, pos, ModSounds.PORTAL_MUSIC.get(), SoundSource.RECORDS, 1.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent.Post event) {
        if (!ACTIVE_PORTALS.isEmpty()) {
            ACTIVE_PORTALS.removeIf(ActivePortal::tick);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_PORTALS.clear();
    }

    private static final class ActivePortal {
        private final ServerLevel level;
        private final BlockPos pos;
        private final long startGameTime;

        private ActivePortal(ServerLevel level, BlockPos pos, long startGameTime) {
            this.level = level;
            this.pos = pos;
            this.startGameTime = startGameTime;
        }

        private boolean tick() {
            long age = level.getGameTime() - startGameTime;
            if (age >= SUMMON_DELAY_TICKS) {
                spawnBoss();
                return true;
            }
            spawnPortalParticles(age);
            return false;
        }

        private void spawnPortalParticles(long age) {
            double cx = pos.getX() + 0.5D;
            double cy = pos.getY();
            double cz = pos.getZ() + 0.5D;
            double rotation = age * 0.12D;

            for (int i = 0; i < 24; i++) {
                double angle = i * (Math.PI * 2.0D / 24.0D);
                double ringX = Math.cos(angle) * 1.6D;
                double ringY = Math.sin(angle) * 1.6D + 2.1D;
                double wx = cx + ringX * Math.cos(rotation);
                double wz = cz + ringX * Math.sin(rotation);
                level.sendParticles(ParticleTypes.SQUID_INK, true, wx, cy + ringY, wz,
                        1, 0.02D, 0.02D, 0.02D, 0.0D);
                if (i % 3 == 0) {
                    level.sendParticles(ParticleTypes.PORTAL, true, wx, cy + ringY, wz,
                            2, 0.1D, 0.1D, 0.1D, 0.05D);
                }
            }

            for (int i = 0; i < 12; i++) {
                double angle = i * (Math.PI * 2.0D / 12.0D) - rotation;
                level.sendParticles(ParticleTypes.SQUID_INK, true,
                        cx + Math.cos(angle) * 2.3D, cy + 0.1D, cz + Math.sin(angle) * 2.3D,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            level.sendParticles(ParticleTypes.PORTAL, true, cx, cy + 2.1D, cz,
                    8, 0.6D, 1.2D, 0.6D, 0.15D);
            level.sendParticles(ParticleTypes.SQUID_INK, true, cx, cy + 2.1D, cz,
                    2, 0.4D, 1.0D, 0.4D, 0.01D);
        }

        private void spawnBoss() {
            level.getChunk(pos);

            SkibidiZombieEntity boss = ModEntities.SKIBIDI_ZOMBIE.get().create(level, EntitySpawnReason.EVENT);
            if (boss == null) return;

            double x = pos.getX() + 0.5D;
            double y = pos.getY();
            double z = pos.getZ() + 0.5D;

            boss.moveTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
            boss.setCustomName(Component.literal("Skibidi Boss"));
            boss.setCustomNameVisible(true);
            boss.setHealth(boss.getMaxHealth());
            boss.setPersistenceRequired();

            level.addFreshEntity(boss);

            level.playSound(null, pos, ModSounds.SKIBIDI_DANCE.get(), SoundSource.RECORDS, 2.0F, 1.0F);
            level.sendParticles(ParticleTypes.EXPLOSION, true, x, y + 1.0D, z, 3, 1.0D, 1.0D, 1.0D, 0.0D);
            level.sendParticles(ParticleTypes.SQUID_INK, true, x, y + 2.0D, z, 60, 1.5D, 2.0D, 1.5D, 0.05D);
        }
    }
}
