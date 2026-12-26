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
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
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

    @SidedProxy(clientSide = "com.ednier.kumokomod.ClientProxy", serverSide = "com.ednier.kumokomod.KumokoMod$CommonProxy")
    public static CommonProxy proxy;

    public static class CommonProxy {
        public void registerRenderers() {
        }
    }

    public static CreativeTabs tabKumoko;
    public static Item morphSelector;
    public static Item dragonBreath;
    public static Item webLauncher;
    public static Item spatialEye;
    public static Item evolutionOrb;
    public static Item venomStinger;
    public static Item eggSac;
    public static Item puppetThreads;
    public static Item bondRing;
    public static Item arachnidNectar;
    public static Item nectarAracnido;
    public static Item reinforcedSilk;
    public static Item chitinCrown;
    public static Item summonMate;
    public static Item summonGuard;
    public static Item summonVenom;
    public static Item summonWeaver;
    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        tabKumoko = new CreativeTabs("tabKumoko") {
            @Override
            public Item getTabIconItem() {
                return Items.spider_eye;
            }
        };

        morphSelector = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    int siguiente = (getForma(player) + 1) % 5;
                    setForma(player, siguiente);
                    player.addChatMessage(new ChatComponentText("\u00a7d[Metamorfosis]\u00a7f Forma activa: " + getNombreForma(siguiente)));
                }
                return stack;
            }
        }.setUnlocalizedName("morphSelector").setTextureName("nether_star").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(morphSelector, "morphSelector");

        dragonBreath = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    Vec3 look = player.getLookVec();
                    EntitySmallFireball fireball = new EntitySmallFireball(world, player, look.xCoord * 2.0D, look.yCoord * 2.0D, look.zCoord * 2.0D);
                    fireball.posY = player.posY + player.getEyeHeight() - 0.1D;
                    world.spawnEntityInWorld(fireball);
                    world.playSoundAtEntity(player, "mob.ghast.fireball", 1.0F, 1.0F);
                }
                return stack;
            }
        }.setUnlocalizedName("dragonBreath").setTextureName("fire_charge").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(dragonBreath, "dragonBreath");

        webLauncher = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!esAracne(player)) return stack;
                world.playSoundAtEntity(player, "random.bow", 0.7F, 1.2F);
                if (!world.isRemote) {
                    world.spawnEntityInWorld(new EntitySnowball(world, player) {
                        @Override
                        protected void onImpact(MovingObjectPosition mop) {
                            if (!this.worldObj.isRemote) {
                                int x = (int) Math.floor(this.posX);
                                int y = (int) Math.floor(this.posY);
                                int z = (int) Math.floor(this.posZ);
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
        }.setUnlocalizedName("webLauncher").setTextureName("string").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(webLauncher, "webLauncher");

        spatialEye = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!esAracne(player)) return stack;
                if (!world.isRemote) {
                    Vec3 pos = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
                    Vec3 look = player.getLookVec();
                    Vec3 end = pos.addVector(look.xCoord * 35.0D, look.yCoord * 35.0D, look.zCoord * 35.0D);
                    MovingObjectPosition mop = world.rayTraceBlocks(pos, end);
                    if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                        player.setPositionAndUpdate(mop.blockX + 0.5D, mop.blockY + 1.0D, mop.blockZ + 0.5D);
                        world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
                        player.addChatMessage(new ChatComponentText("\u00a7d[Ojo Espacial]\u00a7f Teletransportado."));
                    }
                }
                return stack;
            }
        }.setUnlocalizedName("spatialEye").setTextureName("ender_eye").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(spatialEye, "spatialEye");

        evolutionOrb = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    int siguiente = (getForma(player) + 1) % 5;
                    setForma(player, siguiente);
                    player.addChatMessage(new ChatComponentText("\u00a75[Orbe]\u00a7f Transformacion: " + getNombreForma(siguiente)));
                }
                return stack;
            }
        }.setUnlocalizedName("evolutionOrb").setTextureName("magma_cream").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(evolutionOrb, "evolutionOrb");
        reinforcedSilk = new Item().setUnlocalizedName("reinforcedSilk").setTextureName("string").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(reinforcedSilk, "reinforcedSilk");

        arachnidNectar = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.heal(8.0F);
                    player.getFoodStats().addStats(6, 0.8F);
                    player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 160, 1));
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("arachnidNectar").setTextureName("potion_bottle_drinkable").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(arachnidNectar, "arachnidNectar");
        nectarAracnido = arachnidNectar;

        venomStinger = new Item() {
            @Override
            public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
                target.addPotionEffect(new PotionEffect(Potion.poison.id, 160, 2));
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
                target.attackEntityFrom(DamageSource.causeMobDamage(attacker), 7.0F);
                return true;
            }
        }.setUnlocalizedName("venomStinger").setTextureName("fermented_spider_eye").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(venomStinger, "venomStinger");

        chitinCrown = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    player.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 1));
                    player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, 1));
                    player.addChatMessage(new ChatComponentText("\u00a74[Corona de Quitina]\u00a7f Aura de Reina activada."));
                }
                return stack;
            }
        }.setUnlocalizedName("chitinCrown").setTextureName("golden_helmet").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(chitinCrown, "chitinCrown");

        eggSac = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    for (int i = 0; i != 3; i++) {
                        EntitySpiderMinion cria = new EntitySpiderMinion(world);
                        cria.setPosition(player.posX + (i - 1), player.posY, player.posZ + 1.0D);
                        cria.setupType(0, player.getCommandSenderName());
                        world.spawnEntityInWorld(cria);
                    }
                    player.addChatMessage(new ChatComponentText("\u00a7d[Saco de Huevos]\u00a7f Han nacido 3 Crias Aracne."));
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("eggSac").setTextureName("slime_ball").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(eggSac, "eggSac");

        puppetThreads = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    AxisAlignedBB box = player.boundingBox.expand(10.0D, 6.0D, 10.0D);
                    List lista = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityLivingBase ent = (EntityLivingBase) lista.get(i);
                        if (ent != player && !(ent instanceof EntityAracneMate) && !(ent instanceof EntitySpiderMinion)) {
                            ent.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 140, 4));
                            ent.attackEntityFrom(DamageSource.causePlayerDamage(player), 4.0F);
                        }
                    }
                    player.addChatMessage(new ChatComponentText("\u00a75[Hilos de Marioneta]\u00a7f Enemigos cercanos inmovilizados."));
                }
                return stack;
            }
        }.setUnlocalizedName("puppetThreads").setTextureName("lead").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(puppetThreads, "puppetThreads");

        bondRing = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    AxisAlignedBB box = player.boundingBox.expand(40.0D, 20.0D, 40.0D);
                    List lista = world.getEntitiesWithinAABB(EntityAracneMate.class, box);
                    for (int i = 0; i != lista.size(); i++) {
                        EntityAracneMate mate = (EntityAracneMate) lista.get(i);
                        mate.setPositionAndUpdate(player.posX + 1.0D, player.posY, player.posZ + 1.0D);
                        mate.heal(20.0F);
                    }
                    player.addChatMessage(new ChatComponentText("\u00a7d[Anillo de Vinculo]\u00a7f Llamaste a tu pareja Aracne."));
                }
                return stack;
            }
        }.setUnlocalizedName("bondRing").setTextureName("gold_nugget").setMaxStackSize(1).setCreativeTab(tabKumoko);
        GameRegistry.registerItem(bondRing, "bondRing");

        summonMate = new Item() {
            @Override
            public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
                if (!world.isRemote) {
                    EntityAracneMate mate = new EntityAracneMate(world);
                    mate.setPosition(player.posX + 1.5D, player.posY, player.posZ + 1.5D);
                    mate.setOwner(player);
                    world.spawnEntityInWorld(mate);
                    player.addChatMessage(new ChatComponentText("\u00a7d[KumokoMod]\u00a7f Pareja Aracne Macho invocada."));
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName("summonMate").setTextureName("spawn_egg").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(summonMate, "summonMate");

        summonGuard = crearInvocador("summonGuard", 1, "Arana Guardiana Blindada");
        summonVenom = crearInvocador("summonVenom", 2, "Arana de Aguijon Venenoso");
        summonWeaver = crearInvocador("summonWeaver", 3, "Arana Tejedora");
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
                    player.addChatMessage(new ChatComponentText("\u00a75[KumokoMod]\u00a7f Invocada: " + titulo));
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return stack;
            }
        }.setUnlocalizedName(nombre).setTextureName("spawn_egg").setCreativeTab(tabKumoko);
        GameRegistry.registerItem(item, nombre);
        return item;
    }
    @EventHandler
    public void init(FMLInitializationEvent event) {
        EntityRegistry.registerModEntity(EntityAracneMate.class, "AracneMate", 1, this, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySpiderMinion.class, "SpiderMinion", 2, this, 80, 3, true);

        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        proxy.registerRenderers();

        GameRegistry.addRecipe(new ItemStack(morphSelector), " G ", "GEG", " G ", 'G', Items.gold_ingot, 'E', Items.spider_eye);
        GameRegistry.addRecipe(new ItemStack(dragonBreath), " F ", "FEF", " F ", 'F', Items.blaze_powder, 'E', Items.fire_charge);
        GameRegistry.addRecipe(new ItemStack(webLauncher), "SS ", "S  ", "   ", 'S', Items.string);
        GameRegistry.addRecipe(new ItemStack(spatialEye), " S ", "SES", " S ", 'S', Items.string, 'E', Items.ender_pearl);
        GameRegistry.addRecipe(new ItemStack(evolutionOrb), "OSO", "SES", "OSO", 'O', Items.spider_eye, 'S', Items.string, 'E', Items.diamond);
        GameRegistry.addRecipe(new ItemStack(reinforcedSilk, 2), "SS", "SS", 'S', Items.string);
        GameRegistry.addRecipe(new ItemStack(arachnidNectar), " O ", "ASA", " B ", 'O', Items.spider_eye, 'A', Items.sugar, 'S', reinforcedSilk, 'B', Items.glass_bottle);
        GameRegistry.addRecipe(new ItemStack(venomStinger), "  O", " F ", "S  ", 'O', Items.spider_eye, 'F', Items.fermented_spider_eye, 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(chitinCrown), "O O", "SGS", 'O', Items.spider_eye, 'S', reinforcedSilk, 'G', Items.gold_ingot);
        GameRegistry.addRecipe(new ItemStack(eggSac), "SSS", "SNS", "SSS", 'S', reinforcedSilk, 'N', arachnidNectar);
        GameRegistry.addRecipe(new ItemStack(puppetThreads), "S S", " R ", "S S", 'S', reinforcedSilk, 'R', Items.redstone);
        GameRegistry.addRecipe(new ItemStack(bondRing), " G ", "GNG", " G ", 'G', Items.gold_ingot, 'N', arachnidNectar);
        GameRegistry.addRecipe(new ItemStack(summonMate), "ONO", "NGN", "ONO", 'O', Items.spider_eye, 'N', arachnidNectar, 'G', Items.diamond);
        GameRegistry.addRecipe(new ItemStack(summonGuard), " I ", "IEI", " I ", 'I', Items.iron_ingot, 'E', eggSac);
        GameRegistry.addRecipe(new ItemStack(summonVenom), " V ", "VEV", " V ", 'V', Items.fermented_spider_eye, 'E', eggSac);
        GameRegistry.addRecipe(new ItemStack(summonWeaver), " S ", "SES", " S ", 'S', reinforcedSilk, 'E', eggSac);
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
                    int siguiente = (getForma(p) + 1) % 5;
                    setForma(p, siguiente);
                    p.addChatMessage(new ChatComponentText("\u00a75Forma actual: " + getNombreForma(siguiente)));
                }
            }
        });
    }

    public static String getNombreForma(int forma) {
        if (forma == 1) return "Spider Queen (Reina Arana)";
        if (forma == 2) return "Reina Abeja";
        if (forma == 3) return "Dragona Oriental";
        if (forma == 4) return "Ave del Paraiso";
        return "Forma Humana";
    }

    public static int getForma(EntityPlayer player) {
        try {
            return player.getDataWatcher().getWatchableObjectByte(WATCHER_ARACNE);
        } catch (Exception e) {
            return 0;
        }
    }

    public static void setForma(EntityPlayer player, int valor) {
        try {
                @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != cpw.mods.fml.common.gameevent.TickEvent.Phase.END) return;
        EntityPlayer p = event.player;
        int forma = getForma(p);
        boolean puedeVolar = (forma == 2 || forma == 3 || forma == 4);

        if (!p.capabilities.isCreativeMode) {
            if (puedeVolar) {
                p.capabilities.allowFlying = true;
                if (!p.worldObj.isRemote) {
                    p.sendPlayerAbilities();
                }
                if (p.isJumping) {
                    p.capabilities.isFlying = true;
                    p.motionY = 0.42D;
                }
            } else if (p.capabilities.allowFlying || p.capabilities.isFlying) {
                p.capabilities.allowFlying = false;
                p.capabilities.isFlying = false;
                if (!p.worldObj.isRemote) {
                    p.sendPlayerAbilities();
                }
            }
        }

        if (forma == 0) return;

        p.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
        p.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0, true));

        if (forma == 1) {
            p.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
            if (p.isPotionActive(Potion.poison)) p.removePotionEffect(Potion.poison.id);
            if (p.isCollidedHorizontally) {
                p.motionY = 0.22D;
                p.fallDistance = 0.0F;
            }
        } else if (forma == 2) {
            p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 40, 0, true));
            p.fallDistance = 0.0F;
        } else if (forma == 3) {
            p.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 60, 0, true));
            p.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 40, 1, true));
            p.fallDistance = 0.0F;
        } else if (forma == 4) {
            p.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 2, true));
            p.fallDistance = 0.0F;
        }
    }

            }
        }

        if (forma == 0) return;

        p.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 1, true));
        p.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0, true));

        if (forma == 1) {
            p.addPotionEffect(new PotionEffect(Potion.jump.id, 40, 1, true));
            if (p.isPotionActive(Potion.poison)) p.removePotionEffect(Potion.poison.id);
            if (p.isCollidedHorizontally) {
                p.motionY = 0.22D;
                p.fallDistance = 0.0F;
            }
        } else if (forma == 2) {
            p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 40, 0, true));
            p.fallDistance = 0.0F;
        } else if (forma == 3) {
            p.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 60, 0, true));
            p.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 40, 1, true));
            p.fallDistance = 0.0F;
        } else if (forma == 4) {
            p.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 40, 2, true));
            p.fallDistance = 0.0F;
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) event.source.getEntity();
            int forma = getForma(p);
            if ((forma == 1 || forma == 2) && event.entityLiving != null) {
                event.entityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
            } else if (forma == 3 && event.entityLiving != null) {
                event.entityLiving.setFire(5);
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
