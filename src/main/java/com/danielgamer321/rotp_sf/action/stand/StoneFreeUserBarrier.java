package com.danielgamer321.rotp_sf.action.stand;

import com.danielgamer321.rotp_sf.capability.entity.LivingUtilCapProvider;
import com.danielgamer321.rotp_sf.entity.damaging.projectile.ownerbound.SFUBarrierEntity;
import com.danielgamer321.rotp_sf.init.InitEffects;
import com.danielgamer321.rotp_sf.power.impl.stand.type.StoneFreeStandType;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.item.GlovesItem;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mod.JojoModUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeMod;

import java.util.List;

import static com.danielgamer321.rotp_sf.power.impl.stand.type.StoneFreeStandType.stingsTiedToEntities;

public class StoneFreeUserBarrier extends StringAction {

    public StoneFreeUserBarrier(Builder builder) {
        super(builder);
    }
    
    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        boolean canPlaceBarrier = user.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap -> cap.canPlaceBarrier(power)).orElse(false);
        if (!canPlaceBarrier) {
            return conditionMessage("barrier");
        }
        if (target.getType() == ActionTarget.TargetType.BLOCK && target.getBlockPos() != null && theHandIsFree(user.getMainHandItem())) {
            return super.checkSpecificConditions(user, power, target);
        }
        else if (aimForBarrier(user).getType() == RayTraceResult.Type.BLOCK && !barriers(user.level, user).isEmpty()) {
            BlockPos pos = ((BlockRayTraceResult) aimForBarrier(user)).getBlockPos();
            if (pos != null && getBarrierReady(user, pos, user.getAttributeValue(ForgeMod.REACH_DISTANCE.get()) + 1) &&
                    pos.distSqr(user.blockPosition()) <= 400) {
                return super.checkSpecificConditions(user, power, target);
            }
        }
        return ActionConditionResult.NEGATIVE;
    }

    public static boolean theHandIsFree(ItemStack item) {
        return item.isEmpty() || item.getItem() instanceof GlovesItem;
    }

    @Override
    public void perform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (!world.isClientSide()) {
            RayTraceResult rayTrace = aimForBarrier(user);
            BlockPos pos = null;
            if (rayTrace.getType() == RayTraceResult.Type.BLOCK) {
                pos = ((BlockRayTraceResult) rayTrace).getBlockPos();
            }
            if (pos != null && getBarrierReady(user, pos, user.getAttributeValue(ForgeMod.REACH_DISTANCE.get()) + 1) &&
                    !barriers(world, user).isEmpty()) {
                BlockPos finalPos = pos;
                barriers(world, user).forEach(barrier -> {
                    SFUBarrierEntity newBarrier = new SFUBarrierEntity(world, user, power);
                    newBarrier.setOriginBlockPos(finalPos);
                    newBarrier.attachToBlockPos(barrier.getOriginBlockPos());
                    world.addFreshEntity(newBarrier);
                    user.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(LivingUtilCap ->
                            LivingUtilCap.addPlacedBarriers(newBarrier));
                    barrier.ready = false;
                });
            }
            else if (target.getType() == ActionTarget.TargetType.BLOCK) {
                user.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(LivingUtilCap ->
                        LivingUtilCap.attachBarrier(target.getBlockPos(), power));
            }
        }
    }

    public static List<SFUBarrierEntity> barriers(World world, LivingEntity user) {
        return world.getEntitiesOfClass(SFUBarrierEntity.class, user.getBoundingBox().inflate(42), barrier ->
                        barrier != null && barrier.isAlive() && barrier.getOwner() == user && barrier.ready);
    }

    private RayTraceResult aimForBarrier(LivingEntity user) {
        return JojoModUtil.rayTrace(user, 20, entity -> entity instanceof LivingEntity && user.canAttack((LivingEntity) entity));
    }
    
    public static int getMaxBarriersPlaceable(IStandPower power) {
        int level = power.getResolveLevel();
        LivingEntity user = power.getUser();
        return level >= 4 ? MaxVarietyOfBarriers(user) : 60 - stingsTiedToEntities(user).size();
    }

    public static int MaxVarietyOfBarriers(LivingEntity user) {
        int boundEntities = stingsTiedToEntities(user).size();
        return user.hasEffect(InitEffects.MOBIUS_STRIP.get())? 90 - boundEntities : 100 - boundEntities;
    }

    public static boolean getBarrierReady(LivingEntity user, BlockPos pos, double range) {
        List<SFUBarrierEntity> barrierReady = user.level.getEntitiesOfClass(SFUBarrierEntity.class,
                user.getBoundingBox().inflate(42), barrier -> user == barrier.getOwner() &&
                        barrier.ready && !pos.equals(barrier.getOriginBlockPos()) && barrier.getOriginBlockPos().distSqr(pos) <= range * range);
        return !barrierReady.isEmpty();
    }
    
    @Override
    public TranslationTextComponent getTranslatedName(IStandPower power, String key) {
        LivingEntity user = power.getUser();
        int barriers = user instanceof PlayerEntity ? ((StoneFreeStandType<?>) power.getType()).getPlacedBarriersCount(power) : 0;
        return new TranslationTextComponent (key, barriers, getMaxBarriersPlaceable(power));
    }
}
