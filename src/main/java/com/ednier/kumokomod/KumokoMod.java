package com.ednier.kumokomod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import net.minecraft.block.Block;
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
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
@Mod(modid = KumokoMod.MODID, name = "KumokoMod", version = KumokoMod.VERSION)
public class KumokoMod {
    public static final String MODID = "kumokomod";
    public static final String VERSION = "1.0";
    public static final int WATCHER_ARACNE = 28;

    @SidedProxy(clientSide = "com.ednier.kumokomod.ClientProxy", serverSide = "com.ednier.kumokomod.KumokoMod")
    public static KumokoMod proxy;

    public static CreativeTabs tabKumoko;
    public static Item webLauncher;
    public static Item spatialEye;
    public static Item evolutionOrb;

    public void registerRenderers() {
    }
    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        tabKumoko = new CreativeTabs("tabKumoko") {
            @Override
            public Item getTabIconItem() {
                return Items.spider_eye;
            }
        };

        webLauncher = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!esAracne(player)) return stack;
                world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
                if (!world.isRemote) {
                    world.spawnEntityInWorld(new EntitySnowball(world, player) {
                        @Override
                        protected void onImpact(MovingObjectPosition pos) {
                            if (!this.worldObj.isRemote) {
                                int x = pos.blockX;
                                int y = pos.blockY + 1;
                                int z = pos.blockZ;
                                if (this.worldObj.isAirBlock(x, y, z)) {
                                    this.worldObj.setBlock(x, y, z, Blocks.web);
                                }
                                this.setDead();
                            }
                        }
                    });
                }
                return stack;
            }
        }.setUnlocalizedName("webLauncher").setTextureName("minecraft:string").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(webLauncher, "webLauncher");
        spatialEye = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!esAracne(player)) return stack;
                if (!world.isRemote) {
                    MovingObjectPosition mop = player.rayTrace(25.0D, 1.0F);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        player.setPositionAndUpdate(mop.blockX + 0.5D, mop.blockY + 1.0D, mop.blockZ + 0.5D);
                        world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
                        player.addChatMessage(new ChatComponentText("\u00a7d[Ojo Espacial]\u00a7f Teletransportado."));
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("spatialEye").setTextureName("minecraft:ender_eye").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(spatialEye, "spatialEye");

        evolutionOrb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    boolean nuevo = !esAracne(player);
                    setAracne(player, nuevo);
                    player.addChatMessage(new ChatComponentText(nuevo ? "\u00a75\u00a1Evolucionaste a Aracne!" : "\u00a77Volviste a forma Humana."));
                }
                return stack;
            }
        }.setUnlocalizedName("evolutionOrb").setTextureName("minecraft:magma_cream").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(evolutionOrb, "evolutionOrb");
    }
    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        proxy.registerRenderers();

        GameRegistry.addRecipe(new ItemStack(webLauncher), " S ", "SFS", " S ", 'S', Items.string, 'F', Items.spider_eye);
        GameRegistry.addRecipe(new ItemStack(spatialEye), " E ", "EPE", " E ", 'E', Items.ender_pearl, 'P', Items.spider_eye);
        GameRegistry.addRecipe(new ItemStack(evolutionOrb), " D ", "DSD", " D ", 'D', Items.diamond, 'S', Items.fermented_spider_eye);
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandBase() {
            @Override
            public String getCommandName() { return "kumoko"; }
            @Override
            public String getCommandUsage(ICommandSender sender) { return "/kumoko"; }
            @Override
            public int getRequiredPermissionLevel() { return 0; }
            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                if (sender instanceof EntityPlayer) {
                    EntityPlayer p = (EntityPlayer) sender;
                    boolean nuevo = !esAracne(p);
                    setAracne(p, nuevo);
                    p.addChatMessage(new ChatComponentText(nuevo ? "\u00a75Forma Aracne ACTIVADA" : "\u00a77Forma Aracne DESACTIVADA"));
                }
            }
        });
    }
    public static boolean esAracne(EntityPlayer player) {
        try {
            return player.getDataWatcher().getWatchableObjectByte(WATCHER_ARACNE) == 1;
        } catch (Exception e) {
            return false;
        }
    }

    public static void setAracne(EntityPlayer player, boolean valor) {
        try {
            player.getDataWatcher().updateObject(WATCHER_ARACNE, (byte) (valor ? 1 : 0));
        } catch (Exception e) {
            player.getDataWatcher().addObject(WATCHER_ARACNE, (byte) (valor ? 1 : 0));
        }
    }

    @SubscribeEvent
    public void onEntityConstructing(EntityConstructing event) {
        if (event.entity instanceof EntityPlayer) {
            try {
                event.entity.getDataWatcher().addObject(WATCHER_ARACNE, (byte) 0);
            } catch (Exception ignored) {}
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        if (!event.player.worldObj.isRemote) {
            setAracne(event.player, true);
            event.player.addChatMessage(new ChatComponentText("\u00a75[KumokoMod]\u00a7f Has reencarnado como Aracne. Usa /kumoko o el Orbe para alternar."));
        }
    }
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        EntityPlayer p = event.player;
        if (!esAracne(p)) return;

        p.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
        p.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
        p.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0, true));
        if (p.isPotionActive(Potion.poison)) p.removePotionEffect(Potion.poison.id);

        if (p.isCollidedHorizontally) {
            p.motionY = 0.22D;
            p.fallDistance = 0.0F;
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) event.source.getEntity();
            if (esAracne(p) && event.entityLiving != null) {
                event.entityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) event.source.getEntity();
            if (esAracne(p)) {
                p.heal(4.0F);
                p.getFoodStats().addStats(4, 0.5F);
            }
        }
    }
}
