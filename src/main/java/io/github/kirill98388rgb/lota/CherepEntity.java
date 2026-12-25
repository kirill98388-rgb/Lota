package io.github.kirill98388rgb.lota;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Крылатый череп: моб, который парит на месте и смотрит на ближайшего игрока. */
public class CherepEntity extends Mob {
    public static final int IDLE = 0;
    public static final int SPAWNING = 1;
    public static final int LEAVING = 2;
    private static final int SPAWN_TICKS = 40;
    private static final int LEAVE_TICKS = 14;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(CherepEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID summonerId;
    private int stateTicks;      // сервер: сколько тиков длится текущее состояние
    private int stateStartTick;  // клиент: tickCount в момент смены состояния

    public CherepEntity(EntityType<? extends CherepEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    // ------------------------------------------------------------ состояние

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, IDLE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) {
            this.stateStartTick = this.tickCount;
        }
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.stateTicks = 0;
        this.entityData.set(DATA_STATE, state);
    }

    /** Сколько тиков идёт текущая анимация (для модели на клиенте). */
    public float getStateTime(float ageInTicks) {
        return ageInTicks - this.stateStartTick;
    }

    @Nullable
    public UUID getSummonerId() {
        return this.summonerId;
    }

    public void setSummonerId(UUID summonerId) {
        this.summonerId = summonerId;
    }

    /** Поворачивает череп лицом к точке. */
    public void facePoint(double x, double z) {
        float yaw = (float) (Mth.atan2(z - this.getZ(), x - this.getX()) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) {
            return;
        }
        Player player = level.getNearestPlayer(this, 16.0D);
        if (player != null) {
            this.facePoint(player.getX(), player.getZ());
        }
        int state = this.getState();
        if (state == SPAWNING) {
            this.spawnEffects(level, ++this.stateTicks);
        } else if (state == LEAVING) {
            this.leaveEffects(level, ++this.stateTicks);
        }
    }

    // ------------------------------------------------------------ эффекты

    private void spawnEffects(ServerLevel level, int tick) {
        double x = this.getX();
        double y = this.getY() + this.getBbHeight() / 2.0D;
        double z = this.getZ();
        if (tick == 1) {
            this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 0.7F, 1.5F);
        }
        if (tick <= 24) { // двойная спираль из огоньков душ, сужается к центру
            double yaw = Math.toRadians(this.getYRot());
            double radius = 0.55D * (1.0D - tick / 28.0D);
            for (int arm = 0; arm < 2; arm++) {
                double angle = Math.toRadians(tick * 40.0D) + arm * Math.PI;
                double side = radius * Math.cos(angle);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(yaw) * side,
                        y + radius * Math.sin(angle), z + Math.sin(yaw) * side, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (tick == 12) {
            level.sendParticles(ParticleTypes.SOUL, x, y - 0.2D, z, 3, 0.2D, 0.15D, 0.2D, 0.02D);
        }
        if (tick == 27) {
            level.sendParticles(ParticleTypes.POOF, x, y, z, 7, 0.2D, 0.2D, 0.2D, 0.02D);
        }
        if (tick == 30) {
            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 14, 0.05D, 0.05D, 0.05D, 0.07D);
            this.playSound(SoundEvents.VEX_AMBIENT, 0.9F, 1.3F);
        }
        if (tick >= SPAWN_TICKS) {
            this.setState(IDLE);
        }
    }

    private void leaveEffects(ServerLevel level, int tick) {
        if (tick == 1) {
            this.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5F, 1.7F);
        }
        if (tick == 12) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + this.getBbHeight() / 2.0D,
                    this.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.02D);
        }
        if (tick >= LEAVE_TICKS) {
            this.discard();
        }
    }

    // ------------------------------------------------------------ поведение

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                CherepEntity.this.yBodyRot = CherepEntity.this.yHeadRot; // тело поворачивается вместе с головой
            }
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    // ------------------------------------------------------------ сохранение

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.summonerId != null) {
            tag.putUUID("Summoner", this.summonerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Summoner")) {
            this.summonerId = tag.getUUID("Summoner");
        }
        this.setNoAi(true); // /summon без тегов сбрасывает этот флаг
    }
}
