package com.ednier.kumokomod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;

import java.util.List;

@Mod(modid = KumokoMod.MODID, name = KumokoMod.NAME, version = KumokoMod.VERSION)
public class KumokoMod {

    public static final String MODID = "kumokomod";
    public static final String NAME = "KumokoMod";
    public static final String VERSION = "1.0";

    @Instance(MODID)
    public static KumokoMod instance;

    public static class CommonProxy {
        public void registerRenderers() {
        }
    }

    @SidedProxy(clientSide = "com.ednier.kumokomod.ClientProxy", serverSide = "com.ednier.kumokomod.KumokoMod$CommonProxy")
    public static CommonProxy proxy;

    public static Item nectarAracnido;

    public static final CreativeTabs tabKumoko = new CreativeTabs("tabKumoko") {
        @Override
        public Item getTabIconItem() {
            return morphSelector != null ? morphSelector : Items.spider_eye;
        }
    };

    public static Item.ToolMaterial toolAracne = EnumHelper.addToolMaterial("ARACNE", 3, 1200, 8.0F, 4.0F, 18);
    public static Item.ToolMaterial toolAbeja = EnumHelper.addToolMaterial("ABEJA", 3, 1400, 9.0F, 5.0F, 20);
    public static Item.ToolMaterial toolDragon = EnumHelper.addToolMaterial("DRAGON", 3, 1800, 10.0F, 7.0F, 22);

    public static Item morphSelector;
    public static Item dragonBreath;
    public static Item webLauncher;
    public static Item spatialEye;
    public static Item evolutionOrb;
    public static Item reinforcedSilk;
    public static Item arachnidNectar;
    public static Item venomStinger;
    public static Item chitinCrown;
    public static Item eggSac;
    public static Item puppetThreads;
    public static Item bondRing;
    public static Item summonMate;
    public static Item summonGuard;
    public static Item summonVenom;
    public static Item summonWeaver;
    public static Item birdLaser;
    public static Item birdTalons;
    public static Item eggBeeBaby;
    public static Item eggDragonBaby;
    public static Item eggBirdBaby;
    public static Item babyWhistle;
    public static Item royalJelly;
    public static Item beeStingerBlade;
    public static Item honeyShield;
    public static Item dragonScale;
    public static Item jadeClaw;
    public static Item dragonOrb;
    public static Item skyFeather;
    public static Item sonicScreech;
    public static Item webBomb;
    public static Item queenElixir;
    public static Item chitinCore;

    public static Item acidRainCloud;
    public static Item cloudDevour;
    public static Item stormTornado;
    public static Item divineLightning;
    public static Item thornHail;
    public static Item cloudDragonRoar;
    public static Item vinePrison;
    public static Item darkCloudMeteor;
    public static Item soulDrainMist;
    public static Item dragonWingGale;
    public static Item tempestEclipse;
    public static Item netherSightEye;
    public static Item portalReturnStone;
    public static Item homeBedFeather;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.registerModEntity(EntityAracneMate.class, "AracneMate", 1, this, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySpiderMinion.class, "SpiderMinion", 2, this, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySpeciesBaby.class, "SpeciesBaby", 3, this, 80, 3, true);

        morphSelector = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    int actual = getForma(player);
                    int siguiente = actual + 1;
                    if (siguiente == 6) {
                        siguiente = 1;
                    }
                    setForma(player, siguiente);
                    player.addChatMessage(new ChatComponentText("Forma actual: " + getNombreForma(siguiente)));
                }
                return stack;
            }
        }.setUnlocalizedName("morphSelector").setTextureName("spider_eye").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(morphSelector, "morphSelector");

        dragonBreath = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    Vec3 look = player.getLookVec();
                    EntitySmallFireball fireball = new EntitySmallFireball(world, player, look.xCoord, look.yCoord, look.zCoord);
                    fireball.posY = player.posY + player.getEyeHeight();
                    world.spawnEntityInWorld(fireball);
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("dragonBreath").setTextureName("fireball").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(dragonBreath, "dragonBreath");

        webLauncher = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    MovingObjectPosition mop = getMovingObjectPositionFromPlayer(world, player, false);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        world.setBlock(mop.blockX, mop.blockY + 1, mop.blockZ, Blocks.web);
                        stack.damageItem(1, player);
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("webLauncher").setTextureName("string").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(webLauncher, "webLauncher");

        spatialEye = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    MovingObjectPosition mop = getMovingObjectPositionFromPlayer(world, player, false);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        player.setPositionAndUpdate(mop.blockX + 0.5D, mop.blockY + 1.0D, mop.blockZ + 0.5D);
                        player.fallDistance = 0.0F;
                        stack.damageItem(1, player);
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("spatialEye").setTextureName("ender_eye").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
        GameRegistry.registerItem(spatialEye, "spatialEye");

        evolutionOrb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, 1));
                    player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 600, 1));
                    player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 1));
                    stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("evolutionOrb").setTextureName("magma_cream").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(evolutionOrb, "evolutionOrb");

        reinforcedSilk = new Item().setUnlocalizedName("reinforcedSilk").setTextureName("string").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(reinforcedSilk, "reinforcedSilk");

        arachnidNectar = new ItemFood(8, 0.8F, false).setAlwaysEdible().setPotionEffect(Potion.regeneration.id, 10, 1, 1.0F).setUnlocalizedName("arachnidNectar").setTextureName("honey_bottle").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(arachnidNectar, "arachnidNectar");
        nectarAracnido = arachnidNectar;

                 venomStinger = new ItemSword(toolAracne).setUnlocalizedName("venomStinger").setTextureName("spider_eye").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(venomStinger, "venomStinger");

        birdLaser = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (getForma(player) != 4) {
                    if (!world.isRemote) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Ave del Paraiso."));
                    }
                    return stack;
                }
                Vec3 mira = player.getLookVec();
                double startX = player.posX;
                double startY = player.posY + 0.65D;
                double startZ = player.posZ;
                if (world.isRemote) {
                    for (int step = 1; step != 65; step++) {
                        double dist = step * 0.5D;
                        double px = startX + mira.xCoord * dist;
                        double py = startY + mira.yCoord * dist;
                        double pz = startZ + mira.zCoord * dist;
                        world.spawnParticle("flame", px, py, pz, 0.0D, 0.0D, 0.0D);
                        if (step % 4 == 0) {
                            world.spawnParticle("largesmoke", px, py, pz, 0.0D, 0.0D, 0.0D);
                        }
                    }
                } else {
                    world.playSoundAtEntity(player, "mob.ghast.fireball", 1.0F, 1.4F);
                    for (int step = 1; step != 65; step++) {
                        double dist = step * 0.5D;
                        double px = startX + mira.xCoord * dist;
                        double py = startY + mira.yCoord * dist;
                        double pz = startZ + mira.zCoord * dist;
                        int bx = MathHelper.floor_double(px);
                        int by = MathHelper.floor_double(py);
                        int bz = MathHelper.floor_double(pz);
                        if (!world.isAirBlock(bx, by, bz) && world.getBlock(bx, by, bz).getMaterial().blocksMovement()) {
                            break;
                        }
                        AxisAlignedBB hitBox = AxisAlignedBB.getBoundingBox(px - 1.2D, py - 1.2D, pz - 1.2D, px + 1.2D, py + 1.2D, pz + 1.2D);
                        List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, hitBox);
                        for (int i = 0; i != lista.size(); i++) {
                            EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                            if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                                ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 14.0F);
                                ent.setFire(6);
                            }
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("birdLaser").setTextureName("blaze_rod").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(birdLaser, "birdLaser");

        birdTalons = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 4) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Ave del Paraiso."));
                        return stack;
                    }
                    if (player.riddenByEntity != null) {
                        Entity presa = player.riddenByEntity;
                        presa.mountEntity(null);
                        presa.motionY = -1.3D;
                        world.playSoundAtEntity(player, "mob.enderdragon.wings", 1.0F, 1.3F);
                        player.addChatMessage(new ChatComponentText("Presa soltada desde las alturas."));
                    } else {
                        AxisAlignedBB box = player.boundingBox.expand(4.0D, 4.0D, 4.0D);
                        List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                        for (int i = 0; i != lista.size(); i++) {
                            EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                            if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                                ent.mountEntity(player);
                                world.playSoundAtEntity(player, "mob.bat.takeoff", 1.0F, 0.8F);
                                player.addChatMessage(new ChatComponentText("Presa atrapada en tus garras."));
                                break;
                            }
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("birdTalons").setTextureName("shears").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(birdTalons, "birdTalons");

        sonicScreech = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    world.playSoundAtEntity(player, "mob.ghast.scream", 1.5F, 1.5F);
                    AxisAlignedBB box = player.boundingBox.expand(10.0D, 6.0D, 10.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 10.0F);
                            ent.motionY = 0.6D;
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("sonicScreech").setTextureName("note_block").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
        GameRegistry.registerItem(sonicScreech, "sonicScreech");

        eggBeeBaby = crearHuevoBebe("eggBeeBaby", 0, 2, "Abejas Bebe nacidas.");
        GameRegistry.registerItem(eggBeeBaby, "eggBeeBaby");

        eggDragonBaby = crearHuevoBebe("eggDragonBaby", 1, 1, "Dragon Bebe nacido.");
        GameRegistry.registerItem(eggDragonBaby, "eggDragonBaby");

        eggBirdBaby = crearHuevoBebe("eggBirdBaby", 2, 2, "Aves del Paraiso Bebe nacidas.");
        GameRegistry.registerItem(eggBirdBaby, "eggBirdBaby");

        babyWhistle = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    AxisAlignedBB box = player.boundingBox.expand(32.0D, 16.0D, 32.0D);
                    List lista = world.getEntitiesWithinAABB(EntitySpeciesBaby.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntitySpeciesBaby bebe = (EntitySpeciesBaby) lista.get(i);
                        bebe.setPositionAndUpdate(player.posX + 1.0D, player.posY, player.posZ + 1.0D);
                        bebe.heal(10.0F);
                    }
                    player.addChatMessage(new ChatComponentText("Silbato Maternal: bebes reunidos y curados."));
                }
                return stack;
            }
        }.setUnlocalizedName("babyWhistle").setTextureName("gold_nugget").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(babyWhistle, "babyWhistle");

        royalJelly = new ItemFood(12, 1.0F, false).setAlwaysEdible().setPotionEffect(Potion.regeneration.id, 15, 1, 1.0F).setUnlocalizedName("royalJelly").setTextureName("potion_bottle_drinkable").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(royalJelly, "royalJelly");

        beeStingerBlade = new ItemSword(toolAbeja) {
            @Override
            public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
                target.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 2));
                return super.hitEntity(stack, target, attacker);
            }
        }.setUnlocalizedName("beeStingerBlade").setTextureName("golden_sword").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(beeStingerBlade, "beeStingerBlade");

        honeyShield = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 1));
                    player.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 600, 1));
                }
                return stack;
            }
        }.setUnlocalizedName("honeyShield").setTextureName("gold_ingot").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(honeyShield, "honeyShield");

        dragonScale = new Item().setUnlocalizedName("dragonScale").setTextureName("emerald").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(dragonScale, "dragonScale");

        jadeClaw = new ItemSword(toolDragon) {
            @Override
            public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
                target.setFire(6);
                return super.hitEntity(stack, target, attacker);
            }
        }.setUnlocalizedName("jadeClaw").setTextureName("diamond_sword").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(jadeClaw, "jadeClaw");

                        homeBedFeather = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    NBTTagCompound data = player.getEntityData();
                    if (data.hasKey("KumokoBedX")) {
                        double bx = data.getDouble("KumokoBedX");
                        double by = data.getDouble("KumokoBedY");
                        double bz = data.getDouble("KumokoBedZ");
                        player.setPositionAndUpdate(bx, by, bz);
                        player.fallDistance = 0.0F;
                        player.addChatMessage(new ChatComponentText("Has vuelto a la cama de tu casa."));
                    } else {
                        player.addChatMessage(new ChatComponentText("Duerme o toca una cama primero para guardar tu hogar."));
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("homeBedFeather").setTextureName("feather").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(homeBedFeather, "homeBedFeather");
    
        registrarItemsFaltantes();
        registrarItemsFinales();
    }

 


    private Item crearInvocador(String nombre, final int tipo, final String titulo) {
        Item item = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    EntitySpiderMinion minion = new EntitySpiderMinion(world);
                    minion.setPosition(player.posX + 1.2D, player.posY, player.posZ + 1.2D);
                    minion.setupType(tipo, player.getCommandSenderName());
                    world.spawnEntityInWorld(minion);
                    player.addChatMessage(new ChatComponentText(titulo));
                    stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName(nombre).setTextureName("spawn_egg").setCreativeTab(tabKumoko);
        return item;
    }

    private Item crearHuevoBebe(String nombre, final int tipo, final int cantidad, final String titulo) {
        Item item = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    for (int i = 0; i != cantidad; i++) {
                        EntitySpeciesBaby bebe = new EntitySpeciesBaby(world);
                        bebe.setPosition(player.posX + 1.0D + (i * 0.6D), player.posY, player.posZ + 1.0D);
                        bebe.setupBaby(tipo, player.getCommandSenderName());
                        world.spawnEntityInWorld(bebe);
                    }
                    player.addChatMessage(new ChatComponentText(titulo));
                    stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName(nombre).setTextureName("egg").setCreativeTab(tabKumoko);
        return item;
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        proxy.registerRenderers();

        GameRegistry.addShapelessRecipe(new ItemStack(morphSelector, 1), Items.spider_eye, Items.iron_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(birdLaser, 1), Items.spider_eye, Items.redstone, Items.coal);
        GameRegistry.addShapelessRecipe(new ItemStack(birdTalons, 1), Items.iron_ingot, Items.iron_ingot, Items.feather);
        GameRegistry.addShapelessRecipe(new ItemStack(reinforcedSilk, 2), Items.string, Items.string);
        GameRegistry.addShapelessRecipe(new ItemStack(arachnidNectar, 1), Items.sugar, Items.fermented_spider_eye, Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(webLauncher, 1), reinforcedSilk, Items.iron_ingot, Items.string);
        GameRegistry.addShapelessRecipe(new ItemStack(spatialEye, 1), reinforcedSilk, Items.ender_eye);
        GameRegistry.addShapelessRecipe(new ItemStack(dragonBreath, 1), Items.redstone, Items.fire_charge, Items.blaze_rod);
        GameRegistry.addShapelessRecipe(new ItemStack(evolutionOrb, 1), arachnidNectar, Items.diamond);
        GameRegistry.addShapelessRecipe(new ItemStack(venomStinger, 1), Items.fermented_spider_eye, arachnidNectar, Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(chitinCrown, 1), reinforcedSilk, Items.gold_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(eggSac, 1), reinforcedSilk, Items.egg);
        GameRegistry.addShapelessRecipe(new ItemStack(puppetThreads, 1), reinforcedSilk, reinforcedSilk, Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(bondRing, 1), Items.gold_ingot, arachnidNectar);
        GameRegistry.addShapelessRecipe(new ItemStack(summonMate, 1), arachnidNectar, bondRing, Items.diamond);
        GameRegistry.addShapelessRecipe(new ItemStack(summonGuard, 1), Items.iron_ingot, eggSac);
        GameRegistry.addShapelessRecipe(new ItemStack(summonVenom, 1), Items.spider_eye, eggSac);
        GameRegistry.addShapelessRecipe(new ItemStack(summonWeaver, 1), reinforcedSilk, eggSac);
        GameRegistry.addShapelessRecipe(new ItemStack(skyFeather, 2), Items.feather, Items.feather);
        GameRegistry.addShapelessRecipe(new ItemStack(sonicScreech, 1), skyFeather, Items.ghast_tear);
        GameRegistry.addShapelessRecipe(new ItemStack(eggBeeBaby, 1), Items.sugar, Items.egg);
        GameRegistry.addShapelessRecipe(new ItemStack(eggDragonBaby, 1), Items.blaze_powder, Items.egg);
        GameRegistry.addShapelessRecipe(new ItemStack(eggBirdBaby, 1), skyFeather, Items.egg);
        GameRegistry.addShapelessRecipe(new ItemStack(babyWhistle, 1), Items.gold_nugget, Items.string);
        GameRegistry.addShapelessRecipe(new ItemStack(royalJelly, 1), Items.sugar, Items.gold_ingot, Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(beeStingerBlade, 1), Items.gold_ingot, royalJelly, Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(honeyShield, 1), royalJelly, Items.iron_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(dragonScale, 2), Items.iron_ingot, Items.coal);
        GameRegistry.addShapelessRecipe(new ItemStack(jadeClaw, 1), dragonScale, Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(dragonOrb, 1), dragonScale, Items.ender_pearl);
        GameRegistry.addShapelessRecipe(new ItemStack(webBomb, 2), reinforcedSilk, Items.gunpowder);
        GameRegistry.addShapelessRecipe(new ItemStack(queenElixir, 1), royalJelly, Items.golden_apple, arachnidNectar, Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(chitinCore, 1), Blocks.obsidian, reinforcedSilk, Items.diamond);
        GameRegistry.addShapelessRecipe(new ItemStack(acidRainCloud, 1), Items.spider_eye, Items.water_bucket, Items.gunpowder);
        GameRegistry.addShapelessRecipe(new ItemStack(cloudDevour, 1), Items.fermented_spider_eye, Items.rotten_flesh, Items.iron_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(stormTornado, 1), Items.feather, Items.string, Items.redstone);
        GameRegistry.addShapelessRecipe(new ItemStack(divineLightning, 1), Items.blaze_rod, Items.redstone, Items.gold_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(thornHail, 1), Items.arrow, Items.spider_eye, Items.stick);
        GameRegistry.addShapelessRecipe(new ItemStack(cloudDragonRoar, 1), Items.fire_charge, Items.coal, Items.gold_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(vinePrison, 1), Blocks.vine, Items.string, Items.spider_eye);
        GameRegistry.addShapelessRecipe(new ItemStack(darkCloudMeteor, 1), Items.fire_charge, Blocks.obsidian, Items.gunpowder);
        GameRegistry.addShapelessRecipe(new ItemStack(soulDrainMist, 1), Items.redstone, Items.fermented_spider_eye, Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(dragonWingGale, 1), Items.feather, Items.gold_nugget, Items.sugar);
        GameRegistry.addShapelessRecipe(new ItemStack(tempestEclipse, 1), Items.diamond, Items.blaze_powder, Items.redstone);
        GameRegistry.addShapelessRecipe(new ItemStack(netherSightEye, 1), Items.spider_eye, Items.golden_carrot, Items.glowstone_dust);
        GameRegistry.addShapelessRecipe(new ItemStack(portalReturnStone, 1), Blocks.obsidian, Items.ender_pearl, Items.redstone);
        GameRegistry.addShapelessRecipe(new ItemStack(homeBedFeather, 1), Items.feather, Blocks.wool, Items.redstone);
    }

    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandBase() {
            @Override
            public String getCommandName() {
                return "kumoko";
            }

            @Override
            public String getCommandUsage(ICommandSender sender) {
                return "/kumoko [1|2|3|4|5]";
            }

            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                if (sender instanceof EntityPlayer && args.length != 0) {
                    EntityPlayer player = (EntityPlayer) sender;
                    int f = parseIntBounded(sender, args[0], 1, 5);
                    setForma(player, f);
                    player.addChatMessage(new ChatComponentText("Transformado en: " + getNombreForma(f)));
                }
            }
        });
        
    }


    public static String getNombreForma(int forma) {
        if (forma == 1) return "Spider Queen";
        if (forma == 2) return "Reina Abeja";
        if (forma == 3) return "Dragona Oriental";
        if (forma == 4) return "Ave del Paraiso";
        if (forma == 5) return "Diosa de la Tempestad Carmesi";
        return "Spider Queen";
    }

                public static boolean tieneOjoNether(EntityPlayer player) {
        if (player == null) return false;
        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == netherSightEye) {
                return true;
            }
        }
        return false;
    }

    public static void registrarItemsFaltantes() {
        dragonOrb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    MovingObjectPosition mop = getMovingObjectPositionFromPlayer(world, player, false);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        world.addWeatherEffect(new EntityLightningBolt(world, mop.blockX, mop.blockY + 1, mop.blockZ));
                        stack.damageItem(1, player);
                    }
                }
                return stack;
            }
                }.setUnlocalizedName("dragonOrb").setTextureName("ender_eye").setCreativeTab(tabKumoko);



        GameRegistry.registerItem(dragonOrb, "dragonOrb");

        webBomb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    AxisAlignedBB box = player.boundingBox.expand(6.0D, 3.0D, 6.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                            int x = MathHelper.floor_double(ent.posX);
                            int y = MathHelper.floor_double(ent.posY);
                            int z = MathHelper.floor_double(ent.posZ);
                            if (world.isAirBlock(x, y, z)) {
                                world.setBlock(x, y, z, Blocks.web);
                            }
                        }
                    }
                    stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("webBomb").setTextureName("slime_ball").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(webBomb, "webBomb");

        queenElixir = new ItemFood(14, 1.2F, false).setAlwaysEdible().setPotionEffect(Potion.regeneration.id, 20, 2, 1.0F).setUnlocalizedName("queenElixir").setTextureName("potion_bottle_drinkable").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(queenElixir, "queenElixir");

        chitinCore = new Item().setUnlocalizedName("chitinCore").setTextureName("nether_star").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(chitinCore, "chitinCore");

        acidRainCloud = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    player.getEntityData().setInteger("AcidRainTimer", 160);
                    player.getEntityData().setDouble("AcidRainX", player.posX);
                    player.getEntityData().setDouble("AcidRainY", player.posY + 5.0D);
                    player.getEntityData().setDouble("AcidRainZ", player.posZ);
                    player.addChatMessage(new ChatComponentText("Nube de Lluvia Acida invocada."));
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("acidRainCloud").setTextureName("ghast_tear").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(acidRainCloud, "acidRainCloud");

        cloudDevour = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    AxisAlignedBB box = player.boundingBox.expand(8.0D, 6.0D, 8.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.setPositionAndUpdate(player.posX, player.posY + 0.5D, player.posZ);
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 28.0F);
                            player.heal(10.0F);
                            player.getFoodStats().addStats(10, 1.0F);
                            world.playSoundAtEntity(player, "random.eat", 1.5F, 0.7F);
                            player.addChatMessage(new ChatComponentText("Enemigo devorado por la nube."));
                            stack.damageItem(1, player);
                            break;
                        }
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("cloudDevour").setTextureName("fermented_spider_eye").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(cloudDevour, "cloudDevour");

        stormTornado = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    AxisAlignedBB box = player.boundingBox.expand(14.0D, 8.0D, 14.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.motionX = (player.posX - ent.posX) * 0.35D;
                            ent.motionZ = (player.posZ - ent.posZ) * 0.35D;
                            ent.motionY = 1.65D;
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 14.0F);
                        }
                    }
                    world.playSoundAtEntity(player, "mob.enderdragon.wings", 1.5F, 0.6F);
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("stormTornado").setTextureName("feather").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(stormTornado, "stormTornado");

        divineLightning = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    Vec3 mira = player.getLookVec();
                    for (int step = 2; step != 40; step++) {
                        double px = player.posX + mira.xCoord * step;
                        double py = player.posY + player.getEyeHeight() + mira.yCoord * step;
                        double pz = player.posZ + mira.zCoord * step;
                        int bx = MathHelper.floor_double(px);
                        int by = MathHelper.floor_double(py);
                        int bz = MathHelper.floor_double(pz);
                        if (!world.isAirBlock(bx, by, bz) || step == 39) {
                            world.addWeatherEffect(new EntityLightningBolt(world, bx, by, bz));
                            world.addWeatherEffect(new EntityLightningBolt(world, bx + 2, by, bz));
                            world.addWeatherEffect(new EntityLightningBolt(world, bx - 2, by, bz));
                            break;
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("divineLightning").setTextureName("blaze_rod").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(divineLightning, "divineLightning");
        thornHail = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    AxisAlignedBB box = player.boundingBox.expand(12.0D, 6.0D, 12.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 16.0F);
                            ent.addPotionEffect(new PotionEffect(Potion.poison.id, 160, 2));
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("thornHail").setTextureName("snowball").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(thornHail, "thornHail");

        cloudDragonRoar = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    world.playSoundAtEntity(player, "mob.enderdragon.growl", 2.0F, 0.7F);
                    AxisAlignedBB box = player.boundingBox.expand(16.0D, 8.0D, 16.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 22.0F);
                            ent.motionY = 0.8D;
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("cloudDragonRoar").setTextureName("dragon_egg").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(cloudDragonRoar, "cloudDragonRoar");

        vinePrison = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    AxisAlignedBB box = player.boundingBox.expand(12.0D, 6.0D, 12.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 6));
                            ent.addPotionEffect(new PotionEffect(Potion.wither.id, 160, 1));
                            int x = MathHelper.floor_double(ent.posX);
                            int y = MathHelper.floor_double(ent.posY);
                            int z = MathHelper.floor_double(ent.posZ);
                            if (world.isAirBlock(x, y, z)) {
                                world.setBlock(x, y, z, Blocks.packed_ice);
                            }
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("vinePrison").setTextureName("vine").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(vinePrison, "vinePrison");
    }


    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandBase() {
            @Override
            public String getCommandName() {
                return "kumoko";
            }

            @Override
            public String getCommandUsage(ICommandSender sender) {
                return "/kumoko [1|2|3|4|5]";
            }

            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                if (sender instanceof EntityPlayer && args.length != 0) {
                    EntityPlayer player = (EntityPlayer) sender;
                    int f = parseIntBounded(sender, args[0], 1, 5);
                    setForma(player, f);
                    player.addChatMessage(new ChatComponentText("Transformado en: " + getNombreForma(f)));
                }
            }
        });
    }

    public static String getNombreForma(int forma) {
        if (forma == 1) return "Spider Queen";
        if (forma == 2) return "Reina Abeja";
        if (forma == 3) return "Dragona Oriental";
        if (forma == 4) return "Ave del Paraiso";
        if (forma == 5) return "Diosa de la Tempestad Carmesi";
        return "Spider Queen";
    }

    public static boolean tieneOjoNether(EntityPlayer player) {
        if (player == null || netherSightEye == null) return false;
        return player.inventory.hasItem(netherSightEye);
    }

    public static void inicializarDataWatcher(EntityPlayer player) {
        if (player == null) return;
        try {
            player.getDataWatcher().addObject(29, Integer.valueOf(1));
        } catch (IllegalArgumentException e) {
        }
    }

    public static int getForma(EntityPlayer player) {
        if (player == null) return 1;
        inicializarDataWatcher(player);
        if (player.worldObj != null && !player.worldObj.isRemote) {
            NBTTagCompound data = player.getEntityData();
            if (!data.hasKey("KumokoForma")) {
                data.setInteger("KumokoForma", 1);
            }
            int guardada = data.getInteger("KumokoForma");
            if (guardada == 0) guardada = 1;
            try {
                if (player.getDataWatcher().getWatchableObjectInt(29) != guardada) {
                    player.getDataWatcher().updateObject(29, Integer.valueOf(guardada));
                }
            } catch (Exception e) {
            }
            return guardada;
        }
        try {
            int f = player.getDataWatcher().getWatchableObjectInt(29);
            return f == 0 ? 1 : f;
        } catch (Exception e) {
            return 1;
        }
    }

    public static void setForma(EntityPlayer player, int valor) {
        if (player == null) return;
        inicializarDataWatcher(player);
        if (player.worldObj != null && !player.worldObj.isRemote) {
            player.getEntityData().setInteger("KumokoForma", valor);
        }
        try {
            player.getDataWatcher().updateObject(29, Integer.valueOf(valor));
        } catch (Exception e) {
        }
    }

    public static boolean esAracne(EntityPlayer player) {
        return getForma(player) != 0;
    }

    @SubscribeEvent
    public void onPlayerSleep(PlayerSleepInBedEvent event) {
        if (event.entityPlayer != null && !event.entityPlayer.worldObj.isRemote) {
            NBTTagCompound data = event.entityPlayer.getEntityData();
            data.setDouble("KumokoBedX", event.x + 0.5D);
            data.setDouble("KumokoBedY", event.y + 1.0D);
            data.setDouble("KumokoBedZ", event.z + 0.5D);
            event.entityPlayer.addChatMessage(new ChatComponentText("Ubicacion de cama guardada para la Pluma del Hogar."));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (player == null) return;

        int forma = getForma(player);
        player.fallDistance = 0.0F;

        if (!player.capabilities.isCreativeMode) {
            if (forma == 2 || forma == 3 || forma == 4 || forma == 5) {
                if (!player.capabilities.allowFlying) {
                    player.capabilities.allowFlying = true;
                    player.sendPlayerAbilities();
                }
            } else {
                if (player.capabilities.allowFlying) {
                    player.capabilities.allowFlying = false;
                    player.capabilities.isFlying = false;
                    player.sendPlayerAbilities();
                }
            }
        }

        if (!player.worldObj.isRemote) {
            NBTTagCompound data = player.getEntityData();
            int px = MathHelper.floor_double(player.posX);
            int py = MathHelper.floor_double(player.posY);
            int pz = MathHelper.floor_double(player.posZ);
            if (player.worldObj.getBlock(px, py, pz) == Blocks.portal || player.worldObj.getBlock(px, py + 1, pz) == Blocks.portal) {
                data.setDouble("KumokoPortalX", player.posX);
                data.setDouble("KumokoPortalY", player.posY);
                data.setDouble("KumokoPortalZ", player.posZ);
            }

            int acidTimer = data.getInteger("AcidRainTimer");
            if (acidTimer != 0) {
                data.setInteger("AcidRainTimer", acidTimer - 1);
                double ax = data.getDouble("AcidRainX");
                double ay = data.getDouble("AcidRainY");
                double az = data.getDouble("AcidRainZ");
                if (acidTimer % 10 == 0) {
                    AxisAlignedBB acidBox = AxisAlignedBB.getBoundingBox(ax - 7.0D, ay - 8.0D, az - 7.0D, ax + 7.0D, ay + 1.0D, az + 7.0D);
                    List lista = player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, acidBox);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.attackEntityFrom(DamageSource.magic, 5.0F);
                            ent.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 2));
                        }
                    }
                }
            }

            if (player.isPotionActive(Potion.poison)) {
                player.removePotionEffect(Potion.poison.id);
            }
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0, true));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));

            if (forma == 2) {
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 0, true));
            }
            if (forma == 3 || forma == 5) {
                player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 60, 0, true));
                player.extinguish();
            }
            if (forma == 5) {
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 1, true));
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 1, true));
            }
        }

        if (player.isCollidedHorizontally) {
            player.motionY = 0.25D;
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entityLiving;
            int forma = getForma(player);
            if (event.source == DamageSource.fall) {
                event.setCanceled(true);
            }
            if ((forma == 3 || forma == 5) && event.source.isFireDamage()) {
                event.setCanceled(true);
            }
            if (forma == 5 && event.source == DamageSource.inFire) {
                event.setCanceled(true);
            }
            if (player.riddenByEntity != null && event.source.getEntity() == player.riddenByEntity) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.source != null && event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            if (!player.worldObj.isRemote) {
                player.heal(4.0F);
                player.getFoodStats().addStats(4, 0.5F);
                if (getForma(player) == 3) {
                    event.entityLiving.dropItem(dragonScale, 1);
                }
            }
        }
    }
    public static void registrarItemsFinales() {



        darkCloudMeteor = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    MovingObjectPosition mop = getMovingObjectPositionFromPlayer(world, player, false);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        world.createExplosion(player, mop.blockX + 0.5D, mop.blockY + 1.0D, mop.blockZ + 0.5D, 3.5F, false);
                        stack.damageItem(1, player);
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("darkCloudMeteor").setTextureName("fireball").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
        GameRegistry.registerItem(darkCloudMeteor, "darkCloudMeteor");

        soulDrainMist = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    AxisAlignedBB box = player.boundingBox.expand(10.0D, 6.0D, 10.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            ent.attackEntityFrom(DamageSource.magic, 12.0F);
                            player.heal(4.0F);
                        }
                    }
                    player.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 300, 2));
                    player.addChatMessage(new ChatComponentText("Niebla Drenadora absorbio energia vital."));
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("soulDrainMist").setTextureName("redstone").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(soulDrainMist, "soulDrainMist");

        dragonWingGale = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (getForma(player) != 5) {
                    if (!world.isRemote) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                    }
                    return stack;
                }
                Vec3 mira = player.getLookVec();
                player.motionX = mira.xCoord * 2.4D;
                player.motionY = mira.yCoord * 1.4D + 0.4D;
                player.motionZ = mira.zCoord * 2.4D;
                player.fallDistance = 0.0F;
                if (!world.isRemote) {
                    world.addWeatherEffect(new EntityLightningBolt(world, player.posX, player.posY, player.posZ));
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("dragonWingGale").setTextureName("feather").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(128);
        GameRegistry.registerItem(dragonWingGale, "dragonWingGale");

        tempestEclipse = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                player.swingItem();
                if (!world.isRemote) {
                    if (getForma(player) != 5) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Diosa de la Tempestad."));
                        return stack;
                    }
                    player.getEntityData().setInteger("AcidRainTimer", 240);
                    player.getEntityData().setDouble("AcidRainX", player.posX);
                    player.getEntityData().setDouble("AcidRainY", player.posY + 6.0D);
                    player.getEntityData().setDouble("AcidRainZ", player.posZ);
                    AxisAlignedBB box = player.boundingBox.expand(18.0D, 10.0D, 18.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion) && !(ent instanceof EntityAracneMate)) {
                            world.addWeatherEffect(new EntityLightningBolt(world, ent.posX, ent.posY, ent.posZ));
                            ent.motionY = 1.8D;
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 24.0F);
                        }
                    }
                    player.addChatMessage(new ChatComponentText("ECLIPSE DE LA TEMPESTAD DESATADO."));
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("tempestEclipse").setTextureName("nether_star").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
        GameRegistry.registerItem(tempestEclipse, "tempestEclipse");

        netherSightEye = new Item().setUnlocalizedName("netherSightEye").setTextureName("ender_eye").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(netherSightEye, "netherSightEye");

        portalReturnStone = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    NBTTagCompound data = player.getEntityData();
                    if (data.hasKey("KumokoPortalX")) {
                        double px = data.getDouble("KumokoPortalX");
                        double py = data.getDouble("KumokoPortalY");
                        double pz = data.getDouble("KumokoPortalZ");
                        player.setPositionAndUpdate(px, py, pz);
                        player.fallDistance = 0.0F;
                        player.addChatMessage(new ChatComponentText("Teletransportado a tu ultimo portal."));
                    } else {
                        player.addChatMessage(new ChatComponentText("Aun no has pasado cerca de ningun portal."));
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("portalReturnStone").setTextureName("ender_pearl").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(portalReturnStone, "portalReturnStone");

        homeBedFeather = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    NBTTagCompound data = player.getEntityData();
                    if (data.hasKey("KumokoBedX")) {
                        double bx = data.getDouble("KumokoBedX");
                        double by = data.getDouble("KumokoBedY");
                        double bz = data.getDouble("KumokoBedZ");
                        player.setPositionAndUpdate(bx, by, bz);
                        player.fallDistance = 0.0F;
                        player.addChatMessage(new ChatComponentText("Teletransportado a tu cama."));
                    } else {
                        player.addChatMessage(new ChatComponentText("Aun no has dormido en ninguna cama."));
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("homeBedFeather").setTextureName("feather").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(homeBedFeather, "homeBedFeather");
    }
}
