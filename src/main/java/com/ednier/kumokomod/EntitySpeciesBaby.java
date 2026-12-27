package com.ednier.kumokomod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntitySpeciesBaby extends EntityMob {
    public EntitySpeciesBaby(World world) {
        super(world);
        this.setSize(0.6F, 0.6F);
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.3D, true));
        this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(4, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(18, (byte) 0);
        this.dataWatcher.addObject(19, "");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(26.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.38D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    public void setupBaby(int tipo, String ownerName) {
        this.dataWatcher.updateObject(18, (byte) tipo);
        this.dataWatcher.updateObject(19, ownerName);
    }

    public int getBabyType() {
        return this.dataWatcher.getWatchableObjectByte(18);
    }

    public String getOwnerName() {
        return this.dataWatcher.getWatchableObjectString(19);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.fallDistance = 0.0F;
        if (!this.onGround && this.motionY < 0.0D) {
            this.motionY *= 0.6D;
        }
        String ownerName = this.getOwnerName();
        if (ownerName != null && ownerName.length() > 0) {
            EntityPlayer owner = this.worldObj.getPlayerEntityByName(ownerName);
            if (owner != null) {
                double dist = this.getDistanceSqToEntity(owner);
                if (dist > 256.0D) {
                    this.setPosition(owner.posX + 1.0D, owner.posY + 1.0D, owner.posZ + 1.0D);
                } else if (dist > 16.0D && this.getAttackTarget() == null) {
                    this.getNavigator().tryMoveToEntityLiving(owner, 1.35D);
                    if (owner.posY > this.posY + 1.0D) {
                        this.motionY = 0.25D;
                    }
                }
                if (owner.getLastAttacker() != null && owner.getLastAttacker() != this) {
                    this.setAttackTarget(owner.getLastAttacker());
                }
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean ok = super.attackEntityAsMob(target);
        if (ok && target instanceof EntityLivingBase) {
            int tipo = this.getBabyType();
            if (tipo == 0) {
                ((EntityLivingBase) target).addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
            } else if (tipo == 1) {
                target.setFire(4);
            } else if (tipo == 2) {
                ((EntityLivingBase) target).addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
            }
        }
        return ok;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getEntity() instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) source.getEntity();
            if (p.getCommandSenderName().equals(this.getOwnerName())) {
                return false;
            }
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("BabyType", (byte) this.getBabyType());
        tag.setString("OwnerName", this.getOwnerName());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setupBaby(tag.getByte("BabyType"), tag.getString("OwnerName"));
    }
}
