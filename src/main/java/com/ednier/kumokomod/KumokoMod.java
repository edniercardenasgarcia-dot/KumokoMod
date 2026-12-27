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
import net.minecraft.entity.projectile.EntitySnowball;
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
                    if (siguiente == 5) {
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

        venomStinger = new ItemSword(toolAracne) {
            @Override
            public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
                target.addPotionEffect(new PotionEffect(Potion.poison.id, 140, 1));
                return super.hitEntity(stack, target, attacker);
            }
                    

        }.setUnlocalizedName("venomStinger").setTextureName("iron_sword").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(venomStinger, "venomStinger");

        chitinCrown = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 1));
                }
                return stack;
            }
        }.setUnlocalizedName("chitinCrown").setTextureName("golden_helmet").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(chitinCrown, "chitinCrown");

        eggSac = crearInvocador("eggSac", 0, "Araña Cría Invocada");
        GameRegistry.registerItem(eggSac, "eggSac");

        puppetThreads = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    AxisAlignedBB box = player.boundingBox.expand(10.0D, 6.0D, 10.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                            ent.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 160, 4));
                        }
                    }
                    stack.damageItem(1, player);
                }
                return stack;
            }
        }.setUnlocalizedName("puppetThreads").setTextureName("lead").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
        GameRegistry.registerItem(puppetThreads, "puppetThreads");

        bondRing = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 300, 0));
                    player.addChatMessage(new ChatComponentText("Vínculo Aracne activado."));
                }
                return stack;
            }
        }.setUnlocalizedName("bondRing").setTextureName("gold_nugget").setCreativeTab(tabKumoko).setMaxStackSize(1);
        GameRegistry.registerItem(bondRing, "bondRing");

        summonMate = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    EntityAracneMate mate = new EntityAracneMate(world);
                    mate.setPosition(player.posX + 1.5D, player.posY, player.posZ + 1.5D);
                    world.spawnEntityInWorld(mate);
                    stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("summonMate").setTextureName("spawn_egg").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(summonMate, "summonMate");

        summonGuard = crearInvocador("summonGuard", 1, "Araña Guardiana Blindada Invocada");
        GameRegistry.registerItem(summonGuard, "summonGuard");

        summonVenom = crearInvocador("summonVenom", 2, "Araña Venenosa Invocada");
        GameRegistry.registerItem(summonVenom, "summonVenom");

        summonWeaver = crearInvocador("summonWeaver", 3, "Araña Tejedora Invocada");
        GameRegistry.registerItem(summonWeaver, "summonWeaver");
        skyFeather = new Item().setUnlocalizedName("skyFeather").setTextureName("feather").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(skyFeather, "skyFeather");

        birdLaser = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    if (getForma(player) != 4) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Ave del Paraiso."));
                        return stack;
                    }
                    Vec3 inicio = Vec3.createVectorHelper(player.posX, player.posY + 0.6D, player.posZ);
                    Vec3 mira = player.getLookVec();
                    Vec3 fin = inicio.addVector(mira.xCoord * 24.0D, mira.yCoord * 24.0D, mira.zCoord * 24.0D);
                    AxisAlignedBB area = player.boundingBox.addCoord(mira.xCoord * 24.0D, mira.yCoord * 24.0D, mira.zCoord * 24.0D).expand(1.5D, 1.5D, 1.5D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                            if (ent.boundingBox.calculateIntercept(inicio, fin) != null) {
                                ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 12.0F);
                                ent.setFire(5);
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
                if (!world.isRemote) {
                    if (getForma(player) != 4) {
                        player.addChatMessage(new ChatComponentText("Solo usable en forma Ave del Paraiso."));
                        return stack;
                    }
                    if (player.riddenByEntity != null) {
                        Entity presa = player.riddenByEntity;
                        presa.mountEntity(null);
                        presa.motionY = -1.2D;
                        player.addChatMessage(new ChatComponentText("Presa soltada desde las alturas."));
                    } else {
                        AxisAlignedBB box = player.boundingBox.expand(3.0D, 3.0D, 3.0D);
                        List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                        for (int i = 0; i != lista.size(); i++) {
                            EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                            if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                                ent.mountEntity(player);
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
                    AxisAlignedBB box = player.boundingBox.expand(12.0D, 8.0D, 12.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntitySpeciesBaby) && !(ent instanceof EntitySpiderMinion)) {
                            ent.motionY = 0.9D;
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
        }.setUnlocalizedName("dragonOrb").setTextureName("ender_pearl").setCreativeTab(tabKumoko).setMaxStackSize(1).setMaxDamage(64);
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
    }

    private Item crearInvocador(String nombre, final int tipo, final String titulo) {

        Item item = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    EntitySpiderMinion minion = new EntitySpiderMinion(world);
                            GameRegistry.addShapedRecipe(new ItemStack(morphSelector, 1), new Object[]{ " I ", "IOI", " I ", Character.valueOf('I'), Items.iron_ingot, Character.valueOf('O'), Items.spider_eye });
        GameRegistry.addShapedRecipe(new ItemStack(reinforcedSilk, 2), new Object[]{ "SS", "SS", Character.valueOf('S'), Items.string });
        GameRegistry.addShapedRecipe(new ItemStack(arachnidNectar, 1), new Object[]{ " S ", "SFS", " B ", Character.valueOf('S'), Items.sugar, Character.valueOf('F'), Items.fermented_spider_eye, Character.valueOf('B'), Items.glass_bottle });
        GameRegistry.addShapedRecipe(new ItemStack(webLauncher, 1), new Object[]{ " R ", "RIR", " S ", Character.valueOf('R'), reinforcedSilk, Character.valueOf('I'), Items.iron_ingot, Character.valueOf('S'), Items.string });
        GameRegistry.addShapedRecipe(new ItemStack(spatialEye, 1), new Object[]{ " R ", "RER", " R ", Character.valueOf('R'), reinforcedSilk, Character.valueOf('E'), Items.ender_eye });
        GameRegistry.addShapedRecipe(new ItemStack(dragonBreath, 1), new Object[]{ " R ", "RFR", " B ", Character.valueOf('R'), Items.redstone, Character.valueOf('F'), Items.fire_charge, Character.valueOf('B'), Items.blaze_rod });
        GameRegistry.addShapedRecipe(new ItemStack(evolutionOrb, 1), new Object[]{ " N ", "NDN", " N ", Character.valueOf('N'), arachnidNectar, Character.valueOf('D'), Items.diamond });
        GameRegistry.addShapedRecipe(new ItemStack(venomStinger, 1), new Object[]{ "  F", " N ", "S  ", Character.valueOf('F'), Items.fermented_spider_eye, Character.valueOf('N'), arachnidNectar, Character.valueOf('S'), Items.stick });
        GameRegistry.addShapedRecipe(new ItemStack(chitinCrown, 1), new Object[]{ "RRR", "RGR", Character.valueOf('R'), reinforcedSilk, Character.valueOf('G'), Items.gold_ingot });
        GameRegistry.addShapedRecipe(new ItemStack(eggSac, 1), new Object[]{ " R ", "RER", " R ", Character.valueOf('R'), reinforcedSilk, Character.valueOf('E'), Items.egg });
        GameRegistry.addShapedRecipe(new ItemStack(puppetThreads, 1), new Object[]{ "R R", " R ", "R R", Character.valueOf('R'), reinforcedSilk });
        GameRegistry.addShapedRecipe(new ItemStack(bondRing, 1), new Object[]{ " G ", "GNG", " G ", Character.valueOf('G'), Items.gold_ingot, Character.valueOf('N'), arachnidNectar });
        GameRegistry.addShapedRecipe(new ItemStack(summonMate, 1), new Object[]{ " N ", "BDB", " N ", Character.valueOf('N'), arachnidNectar, Character.valueOf('B'), bondRing, Character.valueOf('D'), Items.diamond });
        GameRegistry.addShapedRecipe(new ItemStack(summonGuard, 1), new Object[]{ " I ", "IEI", " I ", Character.valueOf('I'), Items.iron_ingot, Character.valueOf('E'), eggSac });
        GameRegistry.addShapedRecipe(new ItemStack(summonVenom, 1), new Object[]{ " O ", "OEO", " O ", Character.valueOf('O'), Items.spider_eye, Character.valueOf('E'), eggSac });
        GameRegistry.addShapedRecipe(new ItemStack(summonWeaver, 1), new Object[]{ " R ", "RER", " R ", Character.valueOf('R'), reinforcedSilk, Character.valueOf('E'), eggSac });
        GameRegistry.addShapedRecipe(new ItemStack(skyFeather, 2), new Object[]{ "FF", "FF", Character.valueOf('F'), Items.feather });
        GameRegistry.addShapedRecipe(new ItemStack(birdLaser, 1), new Object[]{ " R ", "RDR", " B ", Character.valueOf('R'), Items.redstone, Character.valueOf('D'), Items.diamond, Character.valueOf('B'), Items.blaze_rod });
        GameRegistry.addShapedRecipe(new ItemStack(birdTalons, 1), new Object[]{ "I I", "F F", " I ", Character.valueOf('I'), Items.iron_ingot, Character.valueOf('F'), skyFeather });
        GameRegistry.addShapedRecipe(new ItemStack(sonicScreech, 1), new Object[]{ " F ", "FGF", " F ", Character.valueOf('F'), skyFeather, Character.valueOf('G'), Items.ghast_tear });
        GameRegistry.addShapedRecipe(new ItemStack(eggBeeBaby, 1), new Object[]{ " S ", "SES", " S ", Character.valueOf('S'), Items.sugar, Character.valueOf('E'), Items.egg });
        GameRegistry.addShapedRecipe(new ItemStack(eggDragonBaby, 1), new Object[]{ " B ", "BEB", " B ", Character.valueOf('B'), Items.blaze_powder, Character.valueOf('E'), Items.egg });
        GameRegistry.addShapedRecipe(new ItemStack(eggBirdBaby, 1), new Object[]{ " F ", "FEF", " F ", Character.valueOf('F'), skyFeather, Character.valueOf('E'), Items.egg });
        GameRegistry.addShapedRecipe(new ItemStack(babyWhistle, 1), new Object[]{ " G ", "GSG", " G ", Character.valueOf('G'), Items.gold_nugget, Character.valueOf('S'), Items.string });
        GameRegistry.addShapedRecipe(new ItemStack(royalJelly, 1), new Object[]{ " S ", "SGS", " B ", Character.valueOf('S'), Items.sugar, Character.valueOf('G'), Items.gold_ingot, Character.valueOf('B'), Items.glass_bottle });
        GameRegistry.addShapedRecipe(new ItemStack(beeStingerBlade, 1), new Object[]{ "  G", " J ", "S  ", Character.valueOf('G'), Items.gold_ingot, Character.valueOf('J'), royalJelly, Character.valueOf('S'), Items.stick });
        GameRegistry.addShapedRecipe(new ItemStack(honeyShield, 1), new Object[]{ "J J", "JIJ", " J ", Character.valueOf('J'), royalJelly, Character.valueOf('I'), Items.iron_ingot });
        GameRegistry.addShapedRecipe(new ItemStack(dragonScale, 2), new Object[]{ " E ", "EIE", " E ", Character.valueOf('E'), Items.emerald, Character.valueOf('I'), Items.iron_ingot });
        GameRegistry.addShapedRecipe(new ItemStack(jadeClaw, 1), new Object[]{ "  D", " D ", "S  ", Character.valueOf('D'), dragonScale, Character.valueOf('S'), Items.stick });
        GameRegistry.addShapedRecipe(new ItemStack(dragonOrb, 1), new Object[]{ " D ", "DPD", " D ", Character.valueOf('D'), dragonScale, Character.valueOf('P'), Items.ender_pearl });
        GameRegistry.addShapedRecipe(new ItemStack(webBomb, 2), new Object[]{ " R ", "RGR", " R ", Character.valueOf('R'), reinforcedSilk, Character.valueOf('G'), Items.gunpowder });
        GameRegistry.addShapedRecipe(new ItemStack(queenElixir, 1), new Object[]{ " J ", "MNM", " B ", Character.valueOf('J'), royalJelly, Character.valueOf('M'), Items.golden_apple, Character.valueOf('N'), arachnidNectar, Character.valueOf('B'), Items.glass_bottle });
        GameRegistry.addShapedRecipe(new ItemStack(chitinCore, 1), new Object[]{ "ORO", "RDR", "ORO", Character.valueOf('O'), Blocks.obsidian, Character.valueOf('R'), reinforcedSilk, Character.valueOf('D'), Items.diamond });

        FMLCommonHandler.instance().bus().register(this);
        proxy.registerRenderers();

        GameRegistry.addRecipe(new ItemStack(morphSelector, 1), " I ", "IOI", " I ", 'I', Items.iron_ingot, 'O', Items.spider_eye);
        GameRegistry.addRecipe(new ItemStack(reinforcedSilk, 2), "SS", "SS", 'S', Items.string);
        GameRegistry.addRecipe(new ItemStack(arachnidNectar, 1), " S ", "SFS", " B ", 'S', Items.sugar, 'F', Items.fermented_spider_eye, 'B', Items.glass_bottle);
        GameRegistry.addRecipe(new ItemStack(webLauncher, 1), " R ", "RIR", " S ", 'R', reinforcedSilk, 'I', Items.iron_ingot, 'S', Items.string);
        GameRegistry.addRecipe(new ItemStack(spatialEye, 1), " R ", "RER", " R ", 'R', reinforcedSilk, 'E', Items.ender_eye);
        GameRegistry.addRecipe(new ItemStack(dragonBreath, 1), " R ", "RFR", " B ", 'R', Items.redstone, 'F', Items.fire_charge, 'B', Items.blaze_rod);
        GameRegistry.addRecipe(new ItemStack(evolutionOrb, 1), " N ", "NDN", " N ", 'N', arachnidNectar, 'D', Items.diamond);
        GameRegistry.addRecipe(new ItemStack(venomStinger, 1), "  F", " N ", "S  ", 'F', Items.fermented_spider_eye, 'N', arachnidNectar, 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(chitinCrown, 1), "RRR", "RGR", 'R', reinforcedSilk, 'G', Items.gold_ingot);
        GameRegistry.addRecipe(new ItemStack(eggSac, 1), " R ", "RER", " R ", 'R', reinforcedSilk, 'E', Items.egg);
        GameRegistry.addRecipe(new ItemStack(puppetThreads, 1), "R R", " R ", "R R", 'R', reinforcedSilk);
        GameRegistry.addRecipe(new ItemStack(bondRing, 1), " G ", "GNG", " G ", 'G', Items.gold_ingot, 'N', arachnidNectar);
        GameRegistry.addRecipe(new ItemStack(summonMate, 1), " N ", "BDB", " N ", 'N', arachnidNectar, 'B', bondRing, 'D', Items.diamond);
        GameRegistry.addRecipe(new ItemStack(summonGuard, 1), " I ", "IEI", " I ", 'I', Items.iron_ingot, 'E', eggSac);
        GameRegistry.addRecipe(new ItemStack(summonVenom, 1), " O ", "OEO", " O ", 'O', Items.spider_eye, 'E', eggSac);
        GameRegistry.addRecipe(new ItemStack(summonWeaver, 1), " R ", "RER", " R ", 'R', reinforcedSilk, 'E', eggSac);
        GameRegistry.addRecipe(new ItemStack(skyFeather, 2), "FF", "FF", 'F', Items.feather);
        GameRegistry.addRecipe(new ItemStack(birdLaser, 1), " R ", "RDR", " B ", 'R', Items.redstone, 'D', Items.diamond, 'B', Items.blaze_rod);
        GameRegistry.addRecipe(new ItemStack(birdTalons, 1), "I I", "F F", " I ", 'I', Items.iron_ingot, 'F', skyFeather);
        GameRegistry.addRecipe(new ItemStack(sonicScreech, 1), " F ", "FGF", " F ", 'F', skyFeather, 'G', Items.ghast_tear);
        GameRegistry.addRecipe(new ItemStack(eggBeeBaby, 1), " S ", "SES", " S ", 'S', Items.sugar, 'E', Items.egg);
        GameRegistry.addRecipe(new ItemStack(eggDragonBaby, 1), " B ", "BEB", " B ", 'B', Items.blaze_powder, 'E', Items.egg);
        GameRegistry.addRecipe(new ItemStack(eggBirdBaby, 1), " F ", "FEF", " F ", 'F', skyFeather, 'E', Items.egg);
        GameRegistry.addRecipe(new ItemStack(babyWhistle, 1), " G ", "GSG", " G ", 'G', Items.gold_nugget, 'S', Items.string);
        GameRegistry.addRecipe(new ItemStack(royalJelly, 1), " S ", "SGS", " B ", 'S', Items.sugar, 'G', Items.gold_ingot, 'B', Items.glass_bottle);
        GameRegistry.addRecipe(new ItemStack(beeStingerBlade, 1), "  G", " J ", "S  ", 'G', Items.gold_ingot, 'J', royalJelly, 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(honeyShield, 1), "J J", "JIJ", " J ", 'J', royalJelly, 'I', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(dragonScale, 2), " E ", "EIE", " E ", 'E', Items.emerald, 'I', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(jadeClaw, 1), "  D", " D ", "S  ", 'D', dragonScale, 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(dragonOrb, 1), " D ", "DPD", " D ", 'D', dragonScale, 'P', Items.ender_pearl);
        GameRegistry.addRecipe(new ItemStack(webBomb, 2), " R ", "RGR", " R ", 'R', reinforcedSilk, 'G', Items.gunpowder);
        GameRegistry.addRecipe(new ItemStack(queenElixir, 1), " J ", "MNM", " B ", 'J', royalJelly, 'M', Items.golden_apple, 'N', arachnidNectar, 'B', Items.glass_bottle);
        GameRegistry.addRecipe(new ItemStack(chitinCore, 1), "ORO", "RDR", "ORO", 'O', Blocks.obsidian, 'R', reinforcedSilk, 'D', Items.diamond);
    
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
                return "/kumoko <1|2|3|4>";
            }

            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                if (sender instanceof EntityPlayer && args.length != 0) {
                    EntityPlayer player = (EntityPlayer) sender;
                    int f = parseIntBounded(sender, args[0], 1, 4);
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
        return "Spider Queen";
    }

    public static int getForma(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey("KumokoForma")) {
            data.setInteger("KumokoForma", 1);
        }
        return data.getInteger("KumokoForma");
    }

    public static void setForma(EntityPlayer player, int valor) {
        player.getEntityData().setInteger("KumokoForma", valor);
    }

    public static boolean esAracne(EntityPlayer player) {
        return getForma(player) >= 1 && getForma(player) <= 4;
    }
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (player == null) return;

        int forma = getForma(player);
        player.fallDistance = 0.0F;

        if (!player.capabilities.isCreativeMode) {
            if (forma == 2 || forma == 3 || forma == 4) {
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
            if (player.isPotionActive(Potion.poison)) {
                player.removePotionEffect(Potion.poison.id);
            }
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0, true));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
        }

        if (player.isCollidedHorizontally) {
            player.motionY = 0.25D;
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.entityLiving instanceof EntityPlayer) {
            if (event.source == DamageSource.fall) {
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
            }
        }
    }
}
                  
        
    

      


