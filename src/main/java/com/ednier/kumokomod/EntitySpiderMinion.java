package com.ednier.kumokomod;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntitySpiderMinion extends EntityCreature {
    private String ownerName = "";
    private int spiderType = 0; // 0=Cria, 1=Guardiana, 2=Aguijon, 3=Tejedora

    public EntitySpiderMinion(World world) {
        super(world);
        this.setSize(0.75F, 0.75F);
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.4D, true));
        this.tasks.addTask(3, new EntityAIWander(this, 0.9D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(18, Integer.valueOf(0));
    }

    public void setupType(int type, String owner) {
        this.spiderType = type;
        this.ownerName = owner;
        this.dataWatcher.updateObject(18, Integer.valueOf(type));
        if (type == 1) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(80.0D);
            this.setCustomNameTag("Arana Guardiana Blindada");
        } else if (type == 2) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(45.0D);
            this.setCustomNameTag("Arana de Aguijon Venenoso");
        } else if (type == 3) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40.0D);
            this.setCustomNameTag("Arana Tejedora");
        } else {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25.0D);
            this.setCustomNameTag("Cria Aracne");
        }
        this.setHealth(this.getMaxHealth());
    }

    public int getSpiderType() {
        return this.dataWatcher.getWatchableObjectInt(18);
    }

    public float getScaleSize() {
        int t = getSpiderType();
        if (t == 1) return 0.85F;
        if (t == 2 || t == 3) return 0.55F;
        return 0.38F;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.38D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(28.0D);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;

        EntityPlayer owner = (ownerName == null || ownerName.isEmpty()) ? null : this.worldObj.getPlayerEntityByName(ownerName);
        if (owner != null) {
            double dist = this.getDistanceSqToEntity(owner);
            if (dist > 350.0D) {
                this.setPositionAndUpdate(owner.posX + 1.0D, owner.posY, owner.posZ + 1.0D);
            } else if (dist > 14.0D && this.getAttackTarget() == null) {
                this.getNavigator().tryMoveToEntityLiving(owner, 1.35D);
            }
            if (owner.getLastAttacker() != null && !(owner.getLastAttacker() instanceof EntitySpiderMinion) && !(owner.getLastAttacker() instanceof EntityAracneMate)) {
                this.setAttackTarget(owner.getLastAttacker());
            }
        }

        if (this.getAttackTarget() == null) {
            List mobs = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(9.0D, 4.0D, 9.0D));
            for (Object obj : mobs) {
                if (obj instanceof IMob && !(obj instanceof EntitySpiderMinion) && !(obj instanceof EntityAracneMate)) {
                    this.setAttackTarget((EntityLivingBase) obj);
                    break;
                }
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        int t = getSpiderType();
        float dmg = (t == 1) ? 10.0F : 6.0F;
        boolean hit = target.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (hit && target instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) target;
            if (t == 2) {
                living.addPotionEffect(new PotionEffect(Potion.poison.id, 140, 2));
                living.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
            } else if (t == 3) {
                living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 3));
                int bx = (int) Math.floor(living.posX);
                int by = (int) Math.floor(living.posY);
                int bz = (int) Math.floor(living.posZ);
                if (this.worldObj.isAirBlock(bx, by, bz)) {
                    this.worldObj.setBlock(bx, by, bz, Blocks.web);
                }
            }
        }
        return hit;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Owner", ownerName);
        tag.setInteger("SpiderType", getSpiderType());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        ownerName = tag.getString("Owner");
        int t = tag.getInteger("SpiderType");
        this.spiderType = t;
        this.dataWatcher.updateObject(18, Integer.valueOf(t));
    }
}
