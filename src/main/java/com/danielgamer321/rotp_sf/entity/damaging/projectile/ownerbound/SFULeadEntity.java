package com.danielgamer321.rotp_sf.entity.damaging.projectile.ownerbound;

import com.danielgamer321.rotp_sf.init.InitEntities;
import com.danielgamer321.rotp_sf.init.InitSounds;
import com.github.standobyte.jojo.entity.damaging.projectile.ownerbound.OwnerBoundProjectileEntity;

import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mc.damage.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class SFULeadEntity extends OwnerBoundProjectileEntity {
    private LivingEntity standUser;

    public SFULeadEntity(World world, LivingEntity entity) {
        super(InitEntities.SFU_LEAD.get(), entity, world);
        this.standUser = entity;
    }

    public SFULeadEntity(EntityType<? extends SFULeadEntity> entityType, World world) {
        super(entityType, world);
    }
    
    @Override
    public void tick() {
        super.tick();
        LivingEntity owner = getOwner();
        if (owner == null || !owner.isAlive() || !isAlive()) {
            if (!level.isClientSide()) {
                remove();
            }
            return;
        }
        LivingEntity bound = getEntityAttachedTo();
        if (bound != null) {
            if (!bound.isAlive()) {
                if (!level.isClientSide()) {
                    remove();
                }
            }
            else {
                Vector3d vecToOwner = owner.position().subtract(bound.position());
                double length = vecToOwner.length();
                if (length > 20) {
                    if (!level.isClientSide()) {
                        MCUtil.playSound(level, null, this.getX(), this.getY(), this.getZ(),
                                InitSounds.STONE_FREE_BARRIER_RIPPED.get(), getSoundSource(), 1.0F, 1.0F, StandUtil::playerCanHearStands);
                        DamageUtil.hurtThroughInvulTicks(standUser, DamageSource.GENERIC, 0.12F);
                        remove();
                    }
                }
                else if (length > 6) {
                    dragTarget(bound, vecToOwner.normalize().scale(1.5));
                    bound.fallDistance = 0;
                }
            }
        }
    }
    
    @Override
	public boolean isBodyPart() {
        return true;
    }

    private static final Vector3d OFFSET = new Vector3d(-0.15D, -0.1D, 0.0D);
    @Override
    protected Vector3d getOwnerRelativeOffset() {
        return OFFSET;
    }

    @Override
	public int ticksLifespan() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult blockRayTraceResult) {}

    @Override
    protected void onHitEntity(EntityRayTraceResult entityRayTraceResult) {}

    @Override
    public float getBaseDamage() {
        return 0;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    protected float movementSpeed() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return true;
    }

    @Override
    public void writeSpawnData(PacketBuffer buffer) {
        super.writeSpawnData(buffer);
        buffer.writeInt(standUser.getId());
    }

    @Override
    public void readSpawnData(PacketBuffer additionalData) {
        super.readSpawnData(additionalData);
        Entity entity = level.getEntity(additionalData.readInt());
        if (entity instanceof LivingEntity) {
            standUser = (LivingEntity) entity;
        }
    }
}