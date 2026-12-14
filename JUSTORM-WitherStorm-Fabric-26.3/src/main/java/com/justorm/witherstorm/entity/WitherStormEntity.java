package com.justorm.witherstorm.entity;

import com.justorm.witherstorm.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Original JUSTORM boss prototype. Combat, absorption and audio intensity
 * escalate through nine health-based phases.
 */
public class WitherStormEntity extends WitherBoss {
    private int stormAge;
    private int lastMusicTick;
    private int lastPhase = 1;

    public WitherStormEntity(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(1800.0);
        setHealth(1800.0F);
        xpReward = 1800;
    }

    public int getStormPhase() {
        float ratio = getHealth() / getMaxHealth();
        if (ratio > 0.90F) return 1;
        if (ratio > 0.78F) return 2;
        if (ratio > 0.65F) return 3;
        if (ratio > 0.52F) return 4;
        if (ratio > 0.39F) return 5;
        if (ratio > 0.26F) return 6;
        if (ratio > 0.15F) return 7;
        if (ratio > 0.06F) return 8;
        return 9;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        stormAge++;

        int phase = getStormPhase();
        if (phase != lastPhase) {
            onPhaseChanged(phase);
            lastPhase = phase;
        }

        applyTractorBeam(phase);
        emitStormEffects(phase);

        // Terrain consumption accelerates and widens in later phases.
        if (phase >= 3 && stormAge % Math.max(5, 34 - phase * 3) == 0) {
            absorbTerrain(phase);
        }

        // The Storm alternates heavy shockwaves and sweeping tendril attacks.
        if (stormAge % Math.max(30, 125 - phase * 9) == 0) {
            shockwave(phase);
        }
        if (phase >= 2 && stormAge % Math.max(24, 100 - phase * 7) == 0) {
            tentacleLash(phase);
        }

        if (phase >= 6 && stormAge % 90 == 0 && getHealth() < getMaxHealth()) {
            heal(phase >= 8 ? 3.0F : 1.5F);
        }

        // Replays the original ambience at escalating intensity, with a
        // different pitch for each stage. This is phase-aware, not nine
        // separate soundtrack compositions.
        if (stormAge - lastMusicTick >= 900) {
            float pitch = 0.62F + phase * 0.075F;
            level().playSound(null, blockPosition(), ModSounds.STORM_AMBIENCE,
                    SoundSource.HOSTILE, 5.0F + phase * 0.45F, pitch);
            lastMusicTick = stormAge;
        }

        if (stormAge > 2_000_000) stormAge = 0;
    }

    private void onPhaseChanged(int phase) {
        if (!(level() instanceof ServerLevel server)) return;
        double radius = 4.0 + phase * 1.4;
        server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 2.0, getZ(),
                2 + phase, radius * 0.12, 0.8, radius * 0.12, 0.02);
        server.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(),
                18 + phase * 5, radius * 0.35, 1.2, radius * 0.35, 0.035);

        // A transition pulse pushes nearby entities away from the Storm.
        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class, getBoundingBox().inflate(radius),
                entity -> entity != this && entity.isAlive() && !entity.isAlliedTo(this))) {
            Vec3 away = target.position().subtract(position()).normalize();
            target.setDeltaMovement(target.getDeltaMovement().add(away.scale(0.35 + phase * 0.045)));
            target.syncVelocity = true;
        }
    }

    private void applyTractorBeam(int phase) {
        double radius = 14.0 + phase * 3.8;
        double strength = 0.018 + phase * 0.007;
        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class, getBoundingBox().inflate(radius),
                entity -> entity != this && entity.isAlive() && !entity.isAlliedTo(this))) {
            Vec3 delta = position().subtract(target.position());
            if (delta.lengthSqr() < radius * radius && delta.lengthSqr() > 1.0) {
                target.setDeltaMovement(target.getDeltaMovement().add(delta.normalize().scale(strength)));
                target.syncVelocity = true;
            }
        }
    }

    private void emitStormEffects(int phase) {
        if (!(level() instanceof ServerLevel server) || stormAge % 3 != 0) return;
        int count = 3 + phase * 2;
        double spread = 1.2 + phase * 0.35;
        server.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 2, getZ(),
                count, spread, 2.0, spread, 0.08);
        server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1, getZ(),
                count / 2, spread, 1.4, spread, 0.025);

        // Procedural particle tendrils remain visible until the custom
        // articulated model/renderer is added in a later implementation pass.
        if (stormAge % 5 == 0) {
            for (int arm = 0; arm < 6; arm++) {
                double angle = Math.PI * 2 * arm / 6.0 + stormAge * 0.025;
                for (int segment = 1; segment <= 5 + phase; segment++) {
                    double reach = segment * (0.9 + phase * 0.035);
                    double wave = Math.sin(stormAge * 0.10 + segment * 0.6 + arm) * (0.4 + phase * 0.025);
                    server.sendParticles(ParticleTypes.SOUL,
                            getX() + Math.cos(angle) * reach + wave,
                            getY() + 1.2 - segment * 0.16,
                            getZ() + Math.sin(angle) * reach - wave,
                            1, 0.03, 0.03, 0.03, 0.0);
                }
            }
        }
    }

    private void absorbTerrain(int phase) {
        int radius = phase >= 8 ? 5 : 2 + phase / 2;
        int verticalRange = phase >= 7 ? 3 : 2;
        BlockPos center = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -verticalRange, -radius),
                center.offset(radius, verticalRange, radius))) {
            if (random.nextFloat() > (phase >= 8 ? 0.24F : 0.07F + phase * 0.012F)) continue;
            BlockState state = level().getBlockState(pos);
            if (state.isAir() || state.hasBlockEntity() || state.getDestroySpeed(level(), pos) < 0) continue;
            if (state.is(Blocks.BEDROCK) || state.is(Blocks.END_PORTAL)
                    || state.is(Blocks.END_PORTAL_FRAME) || state.is(Blocks.NETHER_PORTAL)
                    || state.is(Blocks.COMMAND_BLOCK) || state.is(Blocks.CHAIN_COMMAND_BLOCK)
                    || state.is(Blocks.REPEATING_COMMAND_BLOCK) || state.is(Blocks.BARRIER)
                    || state.is(Blocks.STRUCTURE_BLOCK) || state.is(Blocks.JIGSAW)) continue;
            // No drops: consumed blocks are absorbed by the Storm.
            level().destroyBlock(pos, false, this);
        }
    }

    private void tentacleLash(int phase) {
        double radius = 7.0 + phase * 1.5;
        float damage = 2.0F + phase * 1.25F;
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 1.4, getZ(),
                    8 + phase * 2, radius * 0.45, 0.9, radius * 0.45, 0.0);
            server.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.0, getZ(),
                    14 + phase * 3, radius * 0.55, 0.7, radius * 0.55, 0.12);
        }
        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class, getBoundingBox().inflate(radius),
                entity -> entity != this && entity.isAlive() && !entity.isAlliedTo(this))) {
            if (distanceTo(target) > radius) continue;
            if (level() instanceof ServerLevel server) {
                target.hurtServer(server, damageSources().wither(), damage);
            }
            Vec3 away = target.position().subtract(position()).normalize();
            target.setDeltaMovement(target.getDeltaMovement().add(away.scale(0.45 + phase * 0.07))
                    .add(0.0, 0.12 + phase * 0.015, 0.0));
            target.syncVelocity = true;
        }
    }

    private void shockwave(int phase) {
        double radius = 5.0 + phase * 1.7;
        float damage = 3.0F + phase * 1.8F;
        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class, getBoundingBox().inflate(radius),
                entity -> entity != this && entity.isAlive() && !entity.isAlliedTo(this))) {
            if (distanceTo(target) <= radius) {
                if (level() instanceof ServerLevel server) {
                    target.hurtServer(server, damageSources().wither(), damage);
                }
                Vec3 away = target.position().subtract(position()).normalize();
                target.setDeltaMovement(target.getDeltaMovement().add(away.scale(0.3 + phase * 0.06)));
                target.syncVelocity = true;
            }
        }
    }
}
