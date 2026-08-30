package com.danielgamer321.rotp_sf.action.stand;

import com.danielgamer321.rotp_sf.capability.entity.LivingUtilCapProvider;
import com.danielgamer321.rotp_sf.entity.stand.stands.StoneFreeEntity;
import com.danielgamer321.rotp_sf.init.InitStands;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.action.stand.StandEntityLightAttack;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.general.ObjectWrapper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeMod;

import java.util.List;

public class StoneFreePunch extends StandEntityLightAttack {

    public StoneFreePunch(StandEntityLightAttack.Builder builder) {
        super(builder);
    }

    @Override
    protected Action<IStandPower> replaceAction(IStandPower power, ActionTarget target) {
        if (!(power.isActive() && power.getStandManifestation() instanceof StandEntity)) {
            return InitStands.STONE_FREE_USER_STRING_ATTACK.get();
        }
        else {
            StandEntity stand = (StandEntity) power.getStandManifestation();
            if (stand.getCurrentTaskAction() != null && stand.getCurrentTaskAction() != this &&
                    stand.getCurrentTaskAction() != InitStands.STONE_FREE_BARRAGE.get() &&
                    followUpAvailable(stand, power)) {
                return InitStands.STONE_FREE_USER_STRING_ATTACK.get();
            }
        }
        return super.replaceAction(power, target);
    }

    public static boolean followUpAvailable(StandEntity stand, IStandPower power) {
        StandEntityActionModifier followUp = InitStands.STONE_FREE_STRING_CAPTURE.get();
        return !stand.getCurrentTask().map(task -> {
            return task.getAction() == InitStands.STONE_FREE_STRING_PUNCH.get() &&
                    !task.getModifierActions().filter(action -> action == followUp).findAny().isPresent() &&
                    power.checkRequirements(followUp, new ObjectWrapper<>(task.getTarget()), true).isPositive();
        }).orElse(false);
    }

    @Override
    public StandAction[] getExtraUnlockable() {
        return new StandAction[] { InitStands.STONE_FREE_USER_STRING_ATTACK.get(), InitStands.STONE_FREE_USER_STRING_WHIP.get() };
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        super.onTaskSet(world, standEntity, standPower, phase, task, ticks);
        if (!world.isClientSide()) {
            attackTheDetectedEntities(world, standEntity, task);
        }
    }

    public static void attackTheDetectedEntities(World world, StandEntity stand, StandEntityTask task) {
        LivingEntity user = stand.getUser();
        if (user != null) {
            LivingEntity theNearest = null;
            if (!entitiesDetected(world, user).isEmpty()) {
                double distanceFromTarget = -1;
                LivingEntity livingTarget = null;
                if (task.getTarget().getType() == ActionTarget.TargetType.ENTITY) {
                    Entity target = task.getTarget().getEntity();
                    if (target instanceof LivingEntity && stand.isTargetInReach(task.getTarget())) {
                        livingTarget = (LivingEntity) target;
                        distanceFromTarget = user.position().distanceToSqr(livingTarget.position());
                    }
                }
                for (LivingEntity entity : entitiesDetected(world, user)) {
                    double distance = user.position().distanceTo(entity.position());
                    if (theNearest == null || (distance < user.position().distanceTo(theNearest.position()))) {
                        theNearest = entity;
                    }
                }
                if (theNearest != null) {
                    int ticksRemaining = theNearest.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap ->
                            cap.getTimeRemaining()).orElse(0);
                    if (theNearest != livingTarget) {
                        double distanceFromNearest = theNearest.distanceToSqr(user);
                        LivingEntity finalTarget = livingTarget != null && distanceFromTarget < distanceFromNearest ? livingTarget : theNearest;
                        ActionTarget newTarget = new ActionTarget(finalTarget);
                        stand.setTaskTarget(newTarget);
                        stand.moveTo(finalTarget.position());
                        stand.aimWithThisOrUser(stand.getAttributeValue(ForgeMod.REACH_DISTANCE.get()), task.getTarget());
                        ((StoneFreeEntity) stand).attacksTheNearestOne(true);
                    }
                    else {
                        ((StoneFreeEntity) stand).attacksTheNearestOne(false);
                    }
                    if (ticksRemaining < 10) {
                        theNearest.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(LivingUtilCap ->
                                LivingUtilCap.maintainTimeDetected());
                    }
                }
            }
        }
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (!world.isClientSide()) {
            attackTheDetectedEntities(world, standEntity, task);
        }
        super.standPerform(world, standEntity, userPower, task);
    }

    @Override
    protected ActionConditionResult checkTarget(ActionTarget target, LivingEntity user, IStandPower power) {
        if (power.isActive() && power.getStandManifestation() instanceof StoneFreeEntity) {
            if (((StoneFreeEntity) power.getStandManifestation()).canAttacksTheNearestOne()) {
                return ActionConditionResult.POSITIVE;
            }
        }
        return super.checkTarget(target, user, power);
    }

    public static List<LivingEntity> entitiesDetected(World world, LivingEntity entity) {
        return world.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(entity instanceof StandEntity ? 3.5 : 2.5),
                target -> target.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap ->
                        cap.getTimeRemaining()).orElse(0) > 0 && target.isAlive());
    }
}
