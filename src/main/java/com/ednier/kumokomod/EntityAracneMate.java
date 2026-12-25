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
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityAracneMate extends EntityCreature {
    private String ownerName = "";
    private int breedCooldown = 0;

    public EntityAracneMate(World world) {
        super(world);
        this.setSize(1.2F, 1.8F);
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.35D, true));
        this.tasks.addTask(3, new EntityAIWander(this, 0.9D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(120.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.36D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    public void setOwner(EntityPlayer player) {
        this.ownerName = player.getCommandSenderName();
        this.setCustomNameTag("Pareja Aracne de " + ownerName);
    }

    public EntityPlayer getOwner() {
        if (ownerName == null || ownerName.isEmpty()) return null;
        return this.worldObj.getPlayerEntityByName(ownerName);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (breedCooldown != 0) breedCooldown--;
        if (this.worldObj.isRemote) return;

        EntityPlayer owner = getOwner();
        if (owner != null) {
            double dist = this.getDistanceSqToEntity(owner);
            if (dist > 400.0D) {
                this.setPositionAndUpdate(owner.posX + 1.5D, owner.posY, owner.posZ + 1.5D);
            } else if (dist > 18.0D && this.getAttackTarget() == null) {
                this.getNavigator().tryMoveToEntityLiving(owner, 1.3D);
            }

            if (owner.getLastAttacker() != null && owner.getLastAttacker() != this) {
                this.setAttackTarget(owner.getLastAttacker());
            } else if (owner.getAITarget() != null && owner.getAITarget() != this) {
                this.setAttackTarget(owner.getAITarget());
            }

            // Recoger objetos cercanos y darselos a su Reina
            List items = this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.boundingBox.expand(3.5D, 1.5D, 3.5D));
            for (Object obj : items) {
                EntityItem ei = (EntityItem) obj;
                if (!ei.isDead && ei.getEntityItem() != null) {
                    if (owner.inventory.addItemStackToInventory(ei.getEntityItem().copy())) {
                        ei.setDead();
                    }
                }
            }
        }

        // Atacar monstruos cercanos automaticamente
        if (this.getAttackTarget() == null) {
            List mobs = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(10.0D, 4.0D, 10.0D));
            for (Object obj : mobs) {
                if (obj instanceof IMob && !(obj instanceof EntitySpiderMinion)) {
                    this.setAttackTarget((EntityLivingBase) obj);
                    break;
                }
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = target.attackEntityFrom(DamageSource.causeMobDamage(this), 12.0F);
        if (hit && target instanceof EntityLivingBase) {
            ((EntityLivingBase) target).addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
        }
        return hit;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (this.worldObj.isRemote) return true;
        if (ownerName.isEmpty()) setOwner(player);

        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && (held.getItem() == Items.spider_eye || held.getItem() == Items.fermented_spider_eye || held.getItem() == Items.rotten_flesh || held.getItem() == KumokoMod.nectarAracnido)) {
            if (!player.capabilities.isCreativeMode) held.stackSize--;
            this.heal(25.0F);
            if (breedCooldown == 0) {
                breedCooldown = 200;
                for (int i = 0; i != 2; i++) {
                    EntitySpiderMinion baby = new EntitySpiderMinion(this.worldObj);
                    baby.setupType(0, player.getCommandSenderName());
                    baby.setPosition(this.posX + (i == 0 ? 1.0D : -1.0D), this.posY, this.posZ);
                    this.worldObj.spawnEntityInWorld(baby);
                }
                player.addChatMessage(new ChatComponentText("\u00a7d[Aracne] \u00a7fTu pareja y tu han tenido 2 crias aranas aliadas!"));
            } else {
                player.addChatMessage(new ChatComponentText("\u00a7a[Aracne] \u00a7fTu pareja recupero vida y fuerza."));
            }
            return true;
        }
        player.addChatMessage(new ChatComponentText("\u00a7d[Pareja Aracne] \u00a7fVida: " + (int)this.getHealth() + "/" + (int)this.getMaxHealth() + " - Dale Ojo de Arana o Nectar para tener crias."));
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Owner", ownerName);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        ownerName = tag.getString("Owner");
    }
}
