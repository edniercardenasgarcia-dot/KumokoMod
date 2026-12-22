package com.ednier.kumokomod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

@Mod(modid = KumokoMod.MODID, name = KumokoMod.NAME, version = KumokoMod.VERSION)
public class KumokoMod {

    public static final String MODID = "kumokomod";
    public static final String NAME = "Kumoko Mod";
    public static final String VERSION = "1.0";

    public static Item lanzadorTelarana;
    public static Item ojoEspacial;
    public static Item orbeEvolucion;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        lanzadorTelarana = new ItemLanzadorTelarana();
        ojoEspacial = new ItemOjoEspacial();
        orbeEvolucion = new ItemOrbeEvolucion();

        GameRegistry.registerItem(lanzadorTelarana, "lanzador_telarana");
        GameRegistry.registerItem(ojoEspacial, "ojo_espacial");
        GameRegistry.registerItem(orbeEvolucion, "orbe_evolucion");

        EntityRegistry.registerModEntity(EntityTelarana.class, "TelaranaKumoko", 1, this, 64, 10, true);

        EventosKumoko eventos = new EventosKumoko();
        FMLCommonHandler.instance().bus().register(eventos);
        MinecraftForge.EVENT_BUS.register(eventos);
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new ComandoKumoko());
    }

    public static boolean esAracne(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        return data.getBoolean("EsAracne");
    }

    public static void alternarAracne(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        boolean estadoActual = data.getBoolean("EsAracne");
        data.setBoolean("EsAracne", !estadoActual);

        if (!estadoActual) {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.LIGHT_PURPLE + "[KumokoMod] " + EnumChatFormatting.WHITE + "Has evolucionado a Aracne."));
        } else {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.GRAY + "[KumokoMod] " + EnumChatFormatting.WHITE + "Has vuelto a tu forma humana."));
        }
    }

    public static class EventosKumoko {

        @SubscribeEvent
        public void alEntrarAlMundo(PlayerLoggedInEvent event) {
            EntityPlayer player = event.player;
            NBTTagCompound data = player.getEntityData();
            if (!data.hasKey("KumokoIniciado")) {
                data.setBoolean("KumokoIniciado", true);
                data.setBoolean("EsAracne", true);
                player.addChatMessage(new ChatComponentText(EnumChatFormatting.LIGHT_PURPLE + "[KumokoMod] " + EnumChatFormatting.WHITE + "Despiertas como Aracne. Usa /kumoko para cambiar de forma."));
            }
        }

        @SubscribeEvent
        public void enCadaTickJugador(PlayerTickEvent event) {
            EntityPlayer player = event.player;
            if (!esAracne(player)) return;

            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 240, 0, true));

            if (player.isPotionActive(Potion.poison)) {
                player.removePotionEffect(Potion.poison.id);
            }

            if (player.isCollidedHorizontally && !player.onGround) {
                player.motionY = 0.2D;
                player.fallDistance = 0.0F;
            }
        }

        @SubscribeEvent
        public void alAtacar(LivingAttackEvent event) {
            if (event.source.getEntity() instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) event.source.getEntity();
                if (esAracne(player)) {
                    event.entityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
                }
            }
        }

        @SubscribeEvent
        public void alMatar(LivingDeathEvent event) {
            if (event.source.getEntity() instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) event.source.getEntity();
                if (esAracne(player)) {
                    player.heal(4.0F);
                    player.getFoodStats().addStats(4, 0.5F);
                }
            }
        }

        @SubscribeEvent
        public void alInteractuar(PlayerInteractEvent event) {
            EntityPlayer player = event.entityPlayer;
            if (!player.worldObj.isRemote && esAracne(player) && player.isSneaking()) {
                if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
                    int x = event.x;
                    int y = event.y;
                    int z = event.z;
                    String nombreBloque = player.worldObj.getBlock(x, y, z).getLocalizedName();
                    player.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + "[Apreciacion] " + EnumChatFormatting.WHITE + "Bloque: " + nombreBloque));
                }
            }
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
            world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (!world.isRemote) {
                EntityTelarana proyectil = new EntityTelarana(world, player);
                world.spawnEntityInWorld(proyectil);
            }
            return stack;
        }
    }

    public static class EntityTelarana extends EntityThrowable {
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
                    x = (int) mop.entityHit.posX;
                    y = (int) mop.entityHit.posY;
                    z = (int) mop.entityHit.posZ;
                } else {
                    x = mop.blockX;
                    y = mop.blockY + 1;
                    z = mop.blockZ;
                }
                if (this.worldObj.isAirBlock(x, y, z)) {
                    this.worldObj.setBlock(x, y, z, Blocks.web);
                }
                this.setDead();
            }
        }
    }

    public static class ItemOjoEspacial extends Item {
        public ItemOjoEspacial() {
            setUnlocalizedName("ojo_espacial");
            setTextureName("minecraft:ender_eye");
            setCreativeTab(CreativeTabs.tabTransport);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                Vec3 inicio = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
                Vec3 mirada = player.getLookVec();
                Vec3 fin = inicio.addVector(mirada.xCoord * 25.0D, mirada.yCoord * 25.0D, mirada.zCoord * 25.0D);
                MovingObjectPosition hit = world.rayTraceBlocks(inicio, fin);

                double destX = fin.xCoord;
                double destY = fin.yCoord;
                double destZ = fin.zCoord;

                if (hit != null) {
                    destX = hit.hitVec.xCoord;
                    destY = hit.hitVec.yCoord + 1.0D;
                    destZ = hit.hitVec.zCoord;
                }

                player.setPositionAndUpdate(destX, destY, destZ);
                player.fallDistance = 0.0F;
                world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
            }
            return stack;
        }
    }

    public static class ItemOrbeEvolucion extends Item {
        public ItemOrbeEvolucion() {
            setUnlocalizedName("orbe_evolucion");
            setTextureName("minecraft:magma_cream");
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
public static class ComandoKumoko extends CommandBase {
@Override
public String getCommandName() {
return "kumoko";
}
@Override
public String getCommandUsage(ICommandSender sender) {
return "/kumoko";
}
@Override
public void processCommand(ICommandSender sender, String[] args) {
if (sender instanceof EntityPlayer) {
alternarAracne((EntityPlayer) sender);
}
}
@Override
public int getRequiredPermissionLevel() {
return 0;
}
}
}

Dale a **Commit changes** y revisa **Actions** para confirmar que compile en verde.

<FollowUp>
Avísame cuando salga el **check verde en GitHub Actions** (o si aparece algún mensaje) para probar el `.jar` en PojavLauncher.
</FollowUp>
Probar sin personalización

Gemini lo que me pasaste en letras blancas debo copiarlo?

Algo no salió bien. ¿Podrías volver a intentarlo?

Gemini lo que me pasaste en letras blancas debo copiarlo?

Sí, debes copiarlo todo (tanto el bloque oscuro de arriba como las últimas líneas que salieron en letras blancas justo debajo).
Como el bloque se cortó un poquito al final, aquí tienes esas últimas líneas dentro de un bloque para que te sea más fácil copiarlas y pegarlas justo debajo del bloque grande anterior (donde termina en @Override):
java
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                alternarAracne(player);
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
            return "/kumoko";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            if (sender instanceof EntityPlayer) {
                alternarAracne((EntityPlayer) sender);
            }
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }
    }
}
Usa el código con precaución.

Fíjate en este detalle importante al pegar:

• El bloque grande anterior termina en @Override.
• Pega este segundo bloque justo en la línea siguiente, sin dejar otro @Override repetido.
• Además, este bloque ya trae corregido String[] args (con los corchetes []), que es obligatorio en Java para el comando /kumoko.
Dale a Commit changes y cuéntame cómo sale en Actions.
Avísame si te da el check verde en GitHub Actions o si aparece algún error en el log para revisarlo.
Probar sin personalización
