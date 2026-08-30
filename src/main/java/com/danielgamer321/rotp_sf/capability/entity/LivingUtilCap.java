package com.danielgamer321.rotp_sf.capability.entity;

import com.danielgamer321.rotp_sf.action.stand.*;
import com.danielgamer321.rotp_sf.entity.damaging.projectile.ownerbound.SFUBarrierEntity;
import com.danielgamer321.rotp_sf.init.InitSounds;
import com.danielgamer321.rotp_sf.network.packets.fromserver.TrPlacedBarriersCountPacket;
import com.danielgamer321.rotp_sf.network.PacketManager;
import com.danielgamer321.rotp_sf.util.SFBarriersNet;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.github.standobyte.jojo.util.mc.MCUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

public class LivingUtilCap {
    private final LivingEntity entity;
    private boolean userString = true;
    private boolean isLeashed = false;
    private boolean grapple = false;
    private int PLACED_BARRIERS;
    private SFUBarrierEntity stringToUser;
    private SFUBarrierEntity stringFromStand;
    private SFBarriersNet placedBarriers = new SFBarriersNet();
    private int timeDetected = 0;
    private boolean mobiusStripMode = false;

    public LivingUtilCap(LivingEntity entity) {
        this.entity = entity;
    }

    public void tick() {
        if (!entity.level.isClientSide()) {
            placedBarriers.tick();
            setPlacedBarriersCount(placedBarriers.getSize());
            if (timeDetected > 0) {
                timeDetected--;
            }
        }
    }

    public boolean userString(LivingEntity user) {
        if (StoneFreeUserStringAttack.getLandedString(user) || StoneFreeUserStringSweep.getLandedString(user) ||
                StoneFreeUserStringWhip.getLandedString(user) || StoneFreeUserStringBind.getLandedString(user) ||
                StoneFreeUserStringPick.getLandedString(user) || StoneFreeUserGrapple.getLandedString(user)) {
            userString = false;
        }
        else {
            userString = true;
        }
        return userString;
    }

    public boolean grapple(LivingEntity user) {
        if (StoneFreeUserGrapple.getLandedString(user)) {
            grapple = true;
        }
        else {
            grapple = false;
        }
        return grapple;
    }

    public void setLeashed(boolean isLeashed) {
        this.isLeashed = isLeashed;
    }

    public boolean isLeashed() {
        return isLeashed;
    }

    public SFBarriersNet getBarriersNet() {
        return placedBarriers;
    }

    public boolean canPlaceBarrier(IStandPower power) {
        return getPlacedBarriersCount() < StoneFreeUserBarrier.getMaxBarriersPlaceable(power);
    }

    public void createUserString(IStandPower power) {
        LivingEntity user = power.getUser();
        if (!user.level.isClientSide()) {
            if (stringToUser == null || !stringToUser.isAlive()) {
                boolean mode = false;
                stringToUser = new SFUBarrierEntity(user.level, user, power);
                if (stringFromStand != null && stringFromStand.isAlive()) {
                    stringFromStand.remove();
                }
                stringFromStand = stringToUser;
                user.level.addFreshEntity(stringFromStand);
            }
        }
    }

    public boolean hasBarrierAttached() {
        return getPlacedBarriersCount() > 0 ||
                stringToUser != null && stringToUser.isAlive() && stringToUser != stringFromStand;
    }

    public void attachBarrier(BlockPos blockPos, IStandPower power) {
        LivingEntity user = power.getUser();
        if (!user.level.isClientSide()) {
            if (!canPlaceBarrier(power)) {
                return;
            }
            if (stringToUser != null && stringToUser.isAlive()) {
                if (blockPos.equals(stringToUser.getOriginBlockPos())) {
                    return;
                }
                stringToUser.attachToBlockPos(blockPos);
                placedBarriers.add(stringToUser);
                setPlacedBarriersCount(placedBarriers.getSize());
            }
            stringToUser = new SFUBarrierEntity(user.level, user, power);
            stringToUser.setOriginBlockPos(blockPos);
            if (!StoneFreeUserBarrier.barriers(user.level, user).isEmpty()) {
                stringToUser.setReady(false);
            }
            user.level.addFreshEntity(stringToUser);
            MCUtil.playSound(user.level, null, user, InitSounds.STONE_FREE_BARRIER_PLACED.get(),
                    SoundCategory.AMBIENT, 1.0F, 1.0F, StandUtil::playerCanHearStands);
        }
    }

    public void setPlacedBarriersCount(int barriers) {
        barriers = Math.max(barriers, 0);
        if (this.PLACED_BARRIERS != barriers) {
            this.PLACED_BARRIERS = barriers;
            if (!entity.level.isClientSide()) {
                PacketManager.sendToClientsTrackingAndSelf(new TrPlacedBarriersCountPacket(entity.getId(), barriers), entity);
            }
        }
    }

    public void addPlacedBarriers(SFUBarrierEntity barrier) {
        placedBarriers.add(barrier);
        setPlacedBarriersCount(placedBarriers.getSize());
    }
    
    public int getPlacedBarriersCount() {
        return PLACED_BARRIERS;
    }

    public void setTimeDetected() {
        this.timeDetected = 40;
    }

    public void maintainTimeDetected() {
        this.timeDetected = 10;
    }

    public int getTimeRemaining() {
        return timeDetected;
    }

    public void setMobiusStripMode(boolean Status) {
        this.mobiusStripMode = Status;
    }

    public boolean getMobiusStripMode() {
        return mobiusStripMode;
    }

    public CompoundNBT toNBT() {
        CompoundNBT nbt = new CompoundNBT();
        nbt.putInt("TimeDetected", timeDetected);
        nbt.putBoolean("IsLeashed", isLeashed);
        nbt.putBoolean("MobiusStripMode", mobiusStripMode);
        return nbt;
    }

    public void fromNBT(CompoundNBT nbt) {
        this.timeDetected = nbt.getInt("TimeDetected");
        this.isLeashed = nbt.getBoolean("IsLeashed");
        this.mobiusStripMode = nbt.getBoolean("MobiusStripMode");
    }
}
