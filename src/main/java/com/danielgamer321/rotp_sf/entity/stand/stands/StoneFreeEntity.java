package com.danielgamer321.rotp_sf.entity.stand.stands;

import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityType;

import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;

public class StoneFreeEntity extends StandEntity {
    private static final DataParameter<Boolean> CAN_CAPTURE = EntityDataManager.defineId(StoneFreeEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> HAS_FOREARM = EntityDataManager.defineId(StoneFreeEntity.class, DataSerializers.BOOLEAN);    
    private static final DataParameter<Boolean> HAS_SHORT_FOREARM = EntityDataManager.defineId(StoneFreeEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> MOVE_TO_DEFEND = EntityDataManager.defineId(StoneFreeEntity.class, DataSerializers.BOOLEAN);

    public StoneFreeEntity(StandEntityType<StoneFreeEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void playStandSummonSound() {
        if (!isArmsOnlyMode()) {
            super.playStandSummonSound();
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAN_CAPTURE, true);
        entityData.define(HAS_FOREARM, true);
        entityData.define(HAS_SHORT_FOREARM, false);
        entityData.define(MOVE_TO_DEFEND, false);
    }

    public boolean canCapture() {
        return entityData.get(CAN_CAPTURE);
    }

    public void setCapture(boolean capture) {
        entityData.set(CAN_CAPTURE, capture);
    }
    
    public boolean hasForeArm() {
        return entityData.get(HAS_FOREARM);
    }

    public void setForeArm(boolean forearm) {
        entityData.set(HAS_FOREARM, forearm);
    }
    
    public boolean hasShortForeArm() {
        return entityData.get(HAS_SHORT_FOREARM);
    }

    public void setShortForeArm(boolean shortforearm) {
        entityData.set(HAS_SHORT_FOREARM, shortforearm);
    }

    public boolean canAttacksTheNearestOne() {
        return entityData.get(MOVE_TO_DEFEND);
    }

    public void attacksTheNearestOne(boolean canDoIt) {
        entityData.set(MOVE_TO_DEFEND, canDoIt);
    }
}
