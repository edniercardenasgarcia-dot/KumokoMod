package com.ednier.kumokomod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

@Mod(modid = KumokoMod.MODID, name = "Kumoko Aracne Mod", version = KumokoMod.VERSION)
public class KumokoMod {
    public static final String MODID = "kumokomod";
    public static final String VERSION = "2.0";

    public static Item orbeAracne;
    public static Item lanzadorTelarana;
    public static Item ojoEspacial;

    private static final String TAG_ARACNE = "KumokoAracneActivo";
    private static final String TAG_INICIALIZADO = "KumokoInicializado";
    private static final String TAG_COOLDOWN_APRECIACION = "KumokoApreciacionCD";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        orbeAracne = new ItemOrbeAracne();
        GameRegistry.registerItem(orbeAracne, "orbe_aracne");

        lanzadorTelarana = new ItemLanzadorTelarana();
        GameRegistry.registerItem(lanzadorTelarana, "lanzador_telarana");

        ojoEspacial = new ItemOjoEspacial();
        GameRegistry.registerItem(ojoEspacial, "ojo_espacial");

        GameRegistry.addRecipe(new ItemStack(orbeAracne),
                "HSH",
                "SES",
                "HSH",
                'H', Items.string,
                'S', Items.spider_eye,
                'E', Items.ender_pearl);

        GameRegistry.addRecipe(new ItemStack(lanzadorTelarana),
                "  H",
                " H ",
                "H  ",
                'H', Items.string);

        GameRegistry.addRecipe(new ItemStack(ojoEspacial),
                "SE",
                'S', Items.spider_eye,
                'E', Items.ender_eye);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new ComandoKumoko());
    }

    public static boolean esAracne(EntityPlayer player) {
        return player.getEntityData().getBoolean(TAG_ARACNE);
    }

    public static void alternarAracne(EntityPlayer player) {
        boolean nuevoEstado = !esAracne(player);
        player.getEntityData().setBoolean(TAG_ARACNE, nuevoEstado);
        if (nuevoEstado) {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.LIGHT_PURPLE + "[Kumoko] ¡Evolución a Aracne activada! Poderes de araña despertados."));
            player.worldObj.playSoundAtEntity(player, "mob.spider.say", 1.0F, 1.2F);
        } else {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.GRAY + "[Kumoko] Has vuelto a tu forma humana."));
            player.removePotionEffect(Potion.nightVision.id);
            player.removePotionEffect(Potion.moveSpeed.id);
            player.removePotionEffect(Potion.jump.id);
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        if (!player.getEntityData().getBoolean(TAG_INICIALIZADO)) {
            player.getEntityData().setBoolean(TAG_INICIALIZADO, true);
            player.getEntityData().setBoolean(TAG_ARACNE, true);
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.LIGHT_PURPLE + "[Kumoko] ¡Has reencarnado como Aracne! Tus poderes ya están activos."));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        if (!esAracne(player)) return;

        if (!player.worldObj.isRemote) {
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 2, true));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 2, true));
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0, true));

            if (player.isPotionActive(Potion.poison)) {
                player.removePotionEffect(Potion.poison.id);
            }
        }

        if (player.isCollidedHorizontally && !player.onGround) {
            player.motionY = 0.28D;
            player.fallDistance = 0.0F;
        }
        if (player.fallDistance > 0) {
            player.fallDistance = 0.0F;
        }

        if (!player.worldObj.isRemote && player.isSneaking()) {
            int cd = player.getEntityData().getInteger(TAG_COOLDOWN_APRECIACION);
            if (cd > 0) {
                player.getEntityData().setInteger(TAG_COOLDOWN_APRECIACION, cd - 1);
            } else {
                EntityLivingBase objetivo = obtenerObjetivoMirado(player, 16.0D);
                if (objetivo != null) {
                    int vida = (int) Math.ceil(objetivo.getHealth());
                    int vidaMax = (int) Math.ceil(objetivo.getMaxHealth());
                    player.addChatMessage(new ChatComponentText(
                            EnumChatFormatting.AQUA + "[Apreciación] " + EnumChatFormatting.WHITE +
                            objetivo.getCommandSenderName() + EnumChatFormatting.RED + " ❤ " + vida + "/" + vidaMax));
                    player.getEntityData().setInteger(TAG_COOLDOWN_APRECIACION, 40);
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.source.getEntity();
            if (esAracne(attacker) && !attacker.worldObj.isRemote) {
                event.entityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 120, 1));
                event.entityLiving.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 0));
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer killer = (EntityPlayer) event.source.getEntity();
            if (esAracne(killer) && !killer.worldObj.isRemote) {
                killer.heal(4.0F);
                killer.getFoodStats().addStats(4, 0.5F);
            }
        }
    }

    private EntityLivingBase obtenerObjetivoMirado(EntityPlayer player, double distancia) {
        Vec3 inicio = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 mirada = player.getLookVec();
        Vec3 fin = inicio.addVector(mirada.xCoord * distancia, mirada.yCoord * distancia, mirada.zCoord * distancia);
        EntityLivingBase encontrado = null;
        double minDist = distancia;

        for (Object obj : player.worldObj.getEntitiesWithinAABBExcludingEntity(player,
                player.boundingBox.addCoord(mirada.xCoord * distancia, mirada.yCoord * distancia, mirada.zCoord * distancia).expand(1.0D, 1.0D, 1.0D))) {
            if (obj instanceof EntityLivingBase) {
                EntityLivingBase ent = (EntityLivingBase) obj;
                MovingObjectPosition hit = ent.boundingBox.expand(0.3D, 0.3D, 0.3D).calculateIntercept(inicio, fin);
                if (hit != null) {
                    double d = inicio.distanceTo(hit.hitVec);
                    if (d < minDist) {
                        minDist = d;
                        encontrado = ent;
                    }
                }
            }
        }
        return encontrado;
    }

    public static class ItemOrbeAracne extends Item {
        public ItemOrbeAracne() {
            setUnlocalizedName("orbe_aracne");
            setTextureName("minecraft:spider_eye");
            setCreativeTab(CreativeTabs.tabMisc);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                alternarAracne(player);
            }
            return stack;
        }
    }

    public static class ItemLanzadorTelarana extends Item {
        public ItemLanzadorTelarana() {
            setUnlocalizedName("lanzador_telarana");
            setTextureName("minecraft:string");
            setCreativeTab(CreativeTabs.tabCombat);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            world.playSoundAtEntity(player, "random.bow", 0.7F, 1.4F);
            if (!world.isRemote) {
                EntityTelarana proyectil = new EntityTelarana(world, player);
                world.spawnEntityInWorld(proyectil);
          }
        return stack;
    }
}
public static class EntityTelarana extends EntitySnowball {
        public EntityTelarana(World world) {
            super(world);
        }

        public EntityTelarana(World world, EntityLivingBase thrower) {
            super(world, thrower);
        }

        @Override
        protected void onImpact(MovingObjectPosition mop) {
            if (!this.worldObj.isRemote) {
                int x, y, z;
                if (mop.entityHit != null) {
                    x = (int) Math.floor(mop.entityHit.posX);
                    y = (int) Math.floor(mop.entityHit.posY);
                    z = (int) Math.floor(mop.entityHit.posZ);
                    if (mop.entityHit instanceof EntityLivingBase) {
                        ((EntityLivingBase) mop.entityHit).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 3));
                    }
                } else {
                    x = mop.blockX;
                    y = mop.blockY + 1;
                    z = mop.blockZ;
                }
                if (this.worldObj.isAirBlock(x, y, z)) {
                    this.worldObj.setBlock(x, y, z, Blocks.web);
                 }
}
}
   }
                this.setDead();
            }
        }
    }

    public static class ItemOjoEspacial extends Item {
        public ItemOjoEspacial() {
            setUnlocalizedName("ojo_espacial");
            setTextureName("minecraft:ender_eye");
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                Vec3 inicio = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
                Vec3 mirada = player.getLookVec();
                Vec3 fin = inicio.addVector(mirada.xCoord * 24.0D, mirada.yCoord * 24.0D, mirada.zCoord * 24.0D);
                MovingObjectPosition hit = world.rayTraceBlocks(inicio, fin);

                double destX = fin.xCoord;
                double destY = fin.yCoord;
                double destZ = fin.zCoord;

                if (hit != null) {
                    destX = hit.hitVec.xCoord - mirada.xCoord * 0.8D;
                    destY = hit.hitVec.yCoord + 0.5D;
                    destZ = hit.hitVec.zCoord - mirada.zCoord * 0.8D;
                }
        return stack;
    }
}

                player.setPositionAndUpdate(destX, destY, destZ);
                player.fallDistance = 0.0F;
                world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
            }
            return stack;
        }
    }

    public static class ComandoKumoko extends CommandBase {
        @Override
        public String getCommandName() {
            return "kumoko";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/kumoko - Activa o desactiva la evolucion Aracne";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            if (sender instanceof EntityPlayer) {
                alternarAracne((EntityPlayer) sender);
            }
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;        return 0;
    }
}
}

        }
    }
}
