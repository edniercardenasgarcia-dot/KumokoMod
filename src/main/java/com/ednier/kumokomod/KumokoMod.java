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
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

@Mod(modid = KumokoMod.MODID, name = "KumokoMod", version = "1.0")
public class KumokoMod {
    public static final String MODID = "kumokomod";

    @SidedProxy(clientSide = "com.ednier.kumokomod.ClientProxy", serverSide = "com.ednier.kumokomod.KumokoMod")
    public static KumokoMod proxy;

    public static CreativeTabs tabKumoko = new CreativeTabs("tabKumoko") {
        @Override
        public Item getTabIconItem() {
            return Items.spider_eye;
        }
    };

    public static Item webLauncher;
    public static Item spatialEye;
    public static Item evolutionOrb;

    public void registerRenderers() {}

    public static boolean esAracne(EntityPlayer player) {
        if (player == null) return false;
        try {
            return player.getDataWatcher().getWatchableObjectByte(28) == 1;
        } catch (Exception e) {
            return player.getEntityData().getBoolean("isArachne");
        }
    }

    public static void setAracne(EntityPlayer player, boolean estado) {
        if (player == null) return;
        player.getEntityData().setBoolean("isArachne", estado);
        try {
            player.getDataWatcher().updateObject(28, (byte) (estado ? 1 : 0));
        } catch (Exception e) {
            player.getDataWatcher().addObject(28, (byte) (estado ? 1 : 0));
        }
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        webLauncher = new ItemWebLauncher().setUnlocalizedName("webLauncher").setTextureName("minecraft:string").setCreativeTab(tabKumoko);
        spatialEye = new ItemSpatialEye().setUnlocalizedName("spatialEye").setTextureName("minecraft:ender_eye").setCreativeTab(tabKumoko);
        evolutionOrb = new ItemEvolutionOrb().setUnlocalizedName("evolutionOrb").setTextureName("minecraft:magma_cream").setCreativeTab(tabKumoko);

        GameRegistry.registerItem(webLauncher, "webLauncher");
        GameRegistry.registerItem(spatialEye, "spatialEye");
        GameRegistry.registerItem(evolutionOrb, "evolutionOrb");

        GameRegistry.addRecipe(new ItemStack(webLauncher), " S ", "SGS", " S ", 'S', Items.string, 'G', Items.slime_ball);
        GameRegistry.addRecipe(new ItemStack(spatialEye), " E ", "EOE", " E ", 'E', Items.ender_pearl, 'O', Items.spider_eye);
        GameRegistry.addRecipe(new ItemStack(evolutionOrb), " D ", "DSD", " D ", 'D', Items.diamond, 'S', Items.fermented_spider_eye);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        proxy.registerRenderers();
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandKumoko());
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        setAracne(event.player, true);
        event.player.addChatMessage(new ChatComponentText("\u00a75[KumokoMod]\u00a7f Has despertado como \u00a7dAracne\u00a7f."));
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (!esAracne(player)) return;

        if (!player.worldObj.isRemote) {
            setAracne(player, true);
        }

        player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
        player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
        player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 240, 0, true));
        if (player.isPotionActive(Potion.poison)) {
            player.removePotionEffect(Potion.poison.id);
        }
        if (player.isCollidedHorizontally && !player.onGround) {
            player.motionY = 0.25D;
        }
        if (player.isSneaking() && !player.worldObj.isRemote) {
            Vec3 look = player.getLookVec();
            Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
            Vec3 end = start.addVector(look.xCoord * 8, look.yCoord * 8, look.zCoord * 8);
            MovingObjectPosition mop = player.worldObj.rayTraceBlocks(start, end);
            if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                String name = player.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ).getLocalizedName();
                player.addChatMessage(new ChatComponentText("\u00a7d[Apreciaci\u00f3n]\u00a77 Bloque: \u00a7f" + name));
            }
        }
    }

    @SubscribeEvent
    public void onAttack(LivingHurtEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            if (esAracne(player)) {
                event.entityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
            }
        }
    }

    @SubscribeEvent
    public void onKill(LivingDeathEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            if (esAracne(player)) {
                player.heal(4.0F);
                player.getFoodStats().addStats(4, 0.5F);
            }
        }
    }

    public static class ItemWebLauncher extends Item {
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                Vec3 look = player.getLookVec();
                int x = (int) Math.floor(player.posX + look.xCoord * 4);
                int y = (int) Math.floor(player.posY + 1 + look.yCoord * 4);
                int z = (int) Math.floor(player.posZ + look.zCoord * 4);
                if (world.isAirBlock(x, y, z)) {
                    world.setBlock(x, y, z, Blocks.web);
                }
            }
            return stack;
        }
    }

    public static class ItemSpatialEye extends Item {
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                Vec3 look = player.getLookVec();
                player.setPositionAndUpdate(player.posX + look.xCoord * 8, player.posY + 1 + look.yCoord * 8, player.posZ + look.zCoord * 8);
                player.fallDistance = 0.0F;
            }
            return stack;
        }
    }

    public static class ItemEvolutionOrb extends Item {
        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                boolean current = esAracne(player);
                setAracne(player, !current);
                String estado = !current ? "\u00a7dAracne" : "\u00a7fHumano";
                player.addChatMessage(new ChatComponentText("\u00a75[Evoluci\u00f3n]\u00a7f Forma actual: " + estado));
            }
            return stack;
        }
    }

    public static class CommandKumoko extends CommandBase {
        @Override
        public String getCommandName() { return "kumoko"; }
        @Override
        public String getCommandUsage(ICommandSender sender) { return "/kumoko"; }
        @Override
        public int getRequiredPermissionLevel() { return 0; }
        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            if (sender instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) sender;
                boolean current = esAracne(player);
                setAracne(player, !current);
                player.addChatMessage(new ChatComponentText("\u00a75[KumokoMod]\u00a7f Transformaci\u00f3n alternada."));
            }
        }
    }
}
