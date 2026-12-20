package com.ednier.kumokomod;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.FMLCommonHandler;

@Mod(modid = KumokoMod.MODID, version = KumokoMod.VERSION, name = "Kumoko Mod")
public class KumokoMod {
    public static final String MODID = "kumokomod";
    public static final String VERSION = "1.0";

    public static Item hiloArana;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        hiloArana = new ItemHiloArana()
            .setUnlocalizedName("hiloArana")
            .setTextureName("minecraft:string")
            .setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.registerItem(hiloArana, "hiloArana");
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        FMLCommonHandler.instance().bus().register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (!player.worldObj.isRemote) {
            // Habilidades pasivas de Kumoko: Visión en la oscuridad, velocidad y salto
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0, true));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
            
            // Inmunidad al veneno
            if (player.isPotionActive(Potion.poison)) {
                player.removePotionEffect(Potion.poison.id);
            }
        }
    }

    public static class ItemHiloArana extends Item {
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                MovingObjectPosition mop = this.getMovingObjectPositionFromPlayer(world, player, false);
                if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                    int x = mop.blockX;
                    int y = mop.blockY + 1;
                    int z = mop.blockZ;
                    if (world.isAirBlock(x, y, z)) {
                        world.setBlock(x, y, z, Blocks.web);
                    }
                }
            }
            return stack;
        }
    }
}
