package com.danielgamer321.rotp_sf.action.stand;

import com.danielgamer321.rotp_sf.entity.stand.stands.StoneFreeEntity;
import com.danielgamer321.rotp_sf.init.InitStands;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.action.stand.StandEntityMeleeBarrage;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;

import static com.danielgamer321.rotp_sf.action.stand.StoneFreePunch.followUpAvailable;

public class StoneFreeBarrage extends StandEntityMeleeBarrage {

    public StoneFreeBarrage(StandEntityMeleeBarrage.Builder builder) {
        super(builder);
    }

    @Override
    protected Action<IStandPower> replaceAction(IStandPower power, ActionTarget target) {
        if (!(power.isActive() && power.getStandManifestation() instanceof StandEntity)) {
            return InitStands.STONE_FREE_USER_STRING_SWEEP.get();
        }
        else {
            StandEntity stand = (StandEntity) power.getStandManifestation();
            if ((stand.getCurrentTaskAction() != null && stand.getCurrentTaskAction() != this &&
                    stand.getCurrentTaskAction() != InitStands.STONE_FREE_PUNCH.get() &&
                    followUpAvailable(stand, power)) || stand.isArmsOnlyMode()) {
                return InitStands.STONE_FREE_USER_STRING_SWEEP.get();
            }
        }
        return super.replaceAction(power, target);
    }

    @Override
    public StandAction[] getExtraUnlockable() {
        return new StandAction[] { InitStands.STONE_FREE_USER_STRING_SWEEP.get(), InitStands.STONE_FREE_USER_STRING_WHIP.get() };
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        super.onTaskSet(world, standEntity, standPower, phase, task, ticks);
        if (!world.isClientSide()) {
            StoneFreePunch.attackTheDetectedEntities(world, standEntity, task);
        }
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (!world.isClientSide()) {
            StoneFreePunch.attackTheDetectedEntities(world, standEntity, task);
        }
        super.standTickPerform(world, standEntity, userPower, task);
    }

    @Override
    public ActionConditionResult checkStandTarget(ActionTarget target, StandEntity standEntity, IStandPower standPower) {
        if (((StoneFreeEntity) standEntity).canAttacksTheNearestOne()) {
            switch (target.getType()) {
                case ENTITY:
                    Entity targetEntity = target.getEntity();
                    return ActionConditionResult.noMessage(targetEntity instanceof LivingEntity && canStandTargetEntity(standEntity, (LivingEntity) targetEntity, standPower));
                default:
                    return ActionConditionResult.POSITIVE;
            }
        }
        return super.checkStandTarget(target, standEntity, standPower);
    }
}
