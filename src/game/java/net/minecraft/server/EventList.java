package net.minecraft.server;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.EaglercraftUUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.DamageSource;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;

public class EventList {

    private static final Random random = new Random();
    private static final Map<EaglercraftUUID, Integer> playerTickCounters = new HashMap<>();
    private static final Map<EaglercraftUUID, Integer> nextEventThreshold = new HashMap<>();
    private static final Map<EaglercraftUUID, List<Achievement>> playerAchievements = new HashMap<>();
    private static final Map<EaglercraftUUID, Integer> playerTotalPlaytime = new HashMap<>();
    private static final int INTERVAL = 1000;

    public static void onServerTick(EntityPlayerMP player) {
        EaglercraftUUID id = player.getUniqueID();
        int currentTicks = playerTickCounters.getOrDefault(id, 0) + 1;
        int totalTime = playerTotalPlaytime.getOrDefault(id, 0) + 1;
        playerTotalPlaytime.put(id, totalTime);
        
        int reduction = (int)((long)totalTime * 1800L / 60000L);
        int dynamicMin = Math.max(600, 2400 - reduction);
        int dynamicMax = Math.max(601, 2401 - reduction);

        if (!FakePlayerEvents.isNullActive()) {
            dynamicMin *= 2;
            dynamicMax *= 2;
        }

        final int min = dynamicMin;
        final int bound = dynamicMax - dynamicMin;
        int threshold = nextEventThreshold.computeIfAbsent(id, k -> min + (bound > 0 ? random.nextInt(bound) : 0));

        if (currentTicks >= threshold) {
            triggerRandomEvent(player, -1);
            playerTickCounters.put(id, 0);
            nextEventThreshold.put(id, min + (bound > 0 ? random.nextInt(bound) : 0));
        } else {
            playerTickCounters.put(id, currentTicks);
        }
    }

    public static void removePlayer(EntityPlayerMP player) {
        EaglercraftUUID id = player.getUniqueID();
        playerTickCounters.remove(id);
        nextEventThreshold.remove(id);
        playerAchievements.remove(id);
        playerTotalPlaytime.remove(id);
    }

    public static void triggerRandomEvent(final EntityPlayerMP player, int forceEvent) {
        int event = (forceEvent != -1) ? forceEvent : random.nextInt(25);
        switch (event) {
            case 0: player.attackEntityFrom(DamageSource.generic, 1.0F); break;
            case 1: 
                int xpChange = random.nextInt(10) + 1;
                if (random.nextBoolean()) player.addExperience(xpChange);
                else player.removeExperienceLevel(xpChange);
                break;
            case 2: player.getFoodStats().setFoodLevel(random.nextInt(10) + 1); break;
            case 3: triggerOpenGLErrorSequence(player); break;
            case 4: player.setFire(3); break;
            case 5: player.worldObj.setWorldTime(13000); break;
            case 6: triggerMessageEvent(player); break;
            case 7: triggerNullBook(player); break;
            case 8: player.inventory.addItemStackToInventory(new ItemStack(Items.record_11)); break;
            case 9: triggerAchievementEvent(player, AchievementList.goAway); break;
            case 10: triggerAchievementEvent(player, AchievementList.nullnullnull); break;
            case 11: triggerAchievementEvent(player, AchievementList.hereIAm); break;
            case 12: triggerHeartbeatEvent(player); break;
            case 13: triggerLightningEvent(player); break;
            case 14: triggerDoorEvent(player); break;
            case 15: break;
            case 16: player.inventory.addItemStackToInventory(new ItemStack(Items.record_13)); break;
            case 17: triggerWalkingSoundEvent(player); break;
            case 18: triggerBedrockFloatingEvent(player); break;
            case 19: triggerTeleportAreaEvent(player); break;
            case 20: triggerFlingUpEvent(player); break;
            case 21: triggerReplaceBlocksAirEvent(player); break;
            case 22: triggerDeleteChunkEvent(player); break;
            case 23: player.worldObj.getWorldInfo().setRaining(true); break;
        }
    }

    private static void triggerWalkingSoundEvent(EntityPlayerMP player) {
        double offsetX = (random.nextDouble() - 0.5D) * 10.0D;
        double offsetZ = (random.nextDouble() - 0.5D) * 10.0D;
        player.worldObj.playSoundEffect(player.posX + offsetX, player.posY, player.posZ + offsetZ, "minecraft:step.stone", 1.0F, 0.5F);
    }

    private static void triggerBedrockFloatingEvent(EntityPlayerMP player) {
        BlockPos pos = new BlockPos(player.posX, player.posY + 20.0D, player.posZ);
        player.worldObj.setBlockState(pos, Blocks.bedrock.getDefaultState());
    }

    private static void triggerTeleportAreaEvent(final EntityPlayerMP player) {
        final double originalX = player.posX;
        final double originalY = player.posY;
        final double originalZ = player.posZ;

        new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    boolean safeFound = false;
                    double targetX = originalX;
                    double targetY = originalY;
                    double targetZ = originalZ;

                    for (int attempt = 0; attempt < 3; attempt++) {
                        double testX = originalX + (random.nextInt(16) - 8);
                        double testZ = originalZ + (random.nextInt(16) - 8);
                        BlockPos testPos = player.worldObj.getTopSolidOrLiquidBlock(new BlockPos(testX, 0, testZ));
                        
                        if (player.worldObj.getBlockState(testPos.down()).getBlock() != Blocks.lava && 
                            player.worldObj.getBlockState(testPos.down()).getBlock() != Blocks.fire) {
                            targetX = testPos.getX() + 0.5D;
                            targetY = testPos.getY();
                            targetZ = testPos.getZ() + 0.5D;
                            safeFound = true;
                            break;
                        }
                    }

                    if (!safeFound) {
                        targetX = originalX;
                        targetY = originalY;
                        targetZ = originalZ;
                    }

                    final double finalX = targetX;
                    final double finalY = targetY;
                    final double finalZ = targetZ;

                    player.getServerForPlayer().addScheduledTask(() -> {
                        player.playerNetServerHandler.setPlayerLocation(finalX, finalY, finalZ, player.rotationYaw, player.rotationPitch);
                        player.setPositionAndUpdate(finalX, finalY, finalZ);
                    });

                    Thread.sleep(400);
                }

                player.getServerForPlayer().addScheduledTask(() -> {
                    player.playerNetServerHandler.setPlayerLocation(originalX, originalY, originalZ, player.rotationYaw, player.rotationPitch);
                    player.setPositionAndUpdate(originalX, originalY, originalZ);
                });
            } catch (Exception e) {}
        }).start();
    }

    private static void triggerFlingUpEvent(EntityPlayerMP player) {
        player.playerNetServerHandler.setPlayerLocation(player.posX, player.posY + 15.0D, player.posZ, player.rotationYaw, player.rotationPitch);
        player.setPositionAndUpdate(player.posX, player.posY + 15.0D, player.posZ);
    }

    private static void triggerReplaceBlocksAirEvent(EntityPlayerMP player) {
        BlockPos playerPos = new BlockPos(player);
        int radius = 4;
        for (BlockPos pos : BlockPos.getAllInBox(playerPos.add(-radius, -1, -radius), playerPos.add(radius, 2, radius))) {
            IBlockState state = player.worldObj.getBlockState(pos);
            if (random.nextFloat() < 0.3F && state.getBlock() != Blocks.air) {
                player.worldObj.setBlockToAir(pos);
            }
        }
    }

    private static void triggerDeleteChunkEvent(EntityPlayerMP player) {
        int playerChunkX = (int)player.posX >> 4;
        int playerChunkZ = (int)player.posZ >> 4;

        int targetChunkX = playerChunkX + (random.nextBoolean() ? 1 : -1) * (random.nextInt(2) + 1);
        int targetChunkZ = playerChunkZ + (random.nextBoolean() ? 1 : -1) * (random.nextInt(2) + 1);

        int startX = targetChunkX << 4;
        int startZ = targetChunkZ << 4;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 256; y++) {
                    BlockPos pos = new BlockPos(startX + x, y, startZ + z);
                    if (player.worldObj.getBlockState(pos).getBlock() != Blocks.air) {
                        player.worldObj.setBlockToAir(pos);
                    }
                }
            }
        }
    }

    private static void triggerLightningEvent(EntityPlayerMP player) {
        for (int i = 0; i < 5; i++) {
            double x = player.posX + (random.nextInt(20) - 10);
            double z = player.posZ + (random.nextInt(20) - 10);
            BlockPos pos = player.worldObj.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            player.worldObj.addWeatherEffect(new EntityLightningBolt(player.worldObj, pos.getX(), pos.getY(), pos.getZ()));
        }
    }

    private static void triggerHeartbeatEvent(EntityPlayerMP player) {
        player.worldObj.playSoundAtEntity(player, "custom.heartbeat", 1.0F, 1.0F);
        player.addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 0));
    }

    private static void triggerAchievementEvent(EntityPlayerMP player, Achievement achievement) {
        EaglercraftUUID id = player.getUniqueID();
        List<Achievement> earned = playerAchievements.computeIfAbsent(id, k -> new ArrayList<>());

        if (achievement == AchievementList.goAway) {
            if (!earned.contains(AchievementList.goAway)) {
                player.triggerAchievement(achievement);
                earned.add(achievement);
            }
        } else if (achievement == AchievementList.nullnullnull) {
            if (earned.contains(AchievementList.goAway) && !earned.contains(AchievementList.nullnullnull)) {
                player.triggerAchievement(achievement);
                earned.add(achievement);
            }
        } else if (achievement == AchievementList.hereIAm) {
            if (earned.contains(AchievementList.goAway) && earned.contains(AchievementList.nullnullnull) && !earned.contains(AchievementList.hereIAm)) {
                player.triggerAchievement(achievement);
                earned.add(achievement);
            }
        }
    }

    private static void triggerMessageEvent(EntityPlayerMP player) {
        String[] allMsgs = {
            EnumChatFormatting.WHITE + "I can see you.", EnumChatFormatting.WHITE + "Can you see me?", 
            EnumChatFormatting.WHITE + "It was your fault.", EnumChatFormatting.WHITE + "Help us.", 
            EnumChatFormatting.WHITE + "000", EnumChatFormatting.RED + "I am right behind you.", 
            EnumChatFormatting.WHITE + "I am right behind you.", EnumChatFormatting.WHITE + "nullnull.err", 
            EnumChatFormatting.WHITE.toString() + EnumChatFormatting.OBFUSCATED.toString() + "000AAAAAAAAA",
            EnumChatFormatting.RED + "I am right behind you.", EnumChatFormatting.YELLOW + "joined the game"
        };
        player.addChatMessage(new ChatComponentText(allMsgs[random.nextInt(allMsgs.length)]));
    }

    private static void triggerNullBook(EntityPlayerMP player) {
        ItemStack book = new ItemStack(Items.written_book);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("title", "null");
        tag.setString("author", "null");
        NBTTagList pages = new NBTTagList();
        pages.appendTag(new net.minecraft.nbt.NBTTagString("null.err.object.err.null.object.alone.3.not.behind.entitytype:player.receiveddata.invalid.reboot.failed.reset.play"));
        tag.setTag("pages", pages);
        book.setTagCompound(tag);
        player.inventory.addItemStackToInventory(book);
    }

    private static void triggerDoorEvent(EntityPlayerMP player) {
        BlockPos playerPos = new BlockPos(player);
        int radius = 20;
        for (BlockPos pos : BlockPos.getAllInBox(playerPos.add(-radius, -radius, -radius), playerPos.add(radius, radius, radius))) {
            IBlockState state = player.worldObj.getBlockState(pos);
            Block block = state.getBlock();
            if (block instanceof BlockDoor && block.getMaterial() == net.minecraft.block.material.Material.wood) {
                if (state.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER) {
                    boolean isOpen = (Boolean) state.getValue(BlockDoor.OPEN);
                    ((BlockDoor) block).toggleDoor(player.worldObj, pos, !isOpen);
                }
            }
        }
    }

    private static void triggerOpenGLErrorSequence(final EntityPlayerMP player) {
        new Thread(() -> {
            try {
                for (int i = 0; i < 4; i++) {
                    player.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "OpenGL Error: " + EnumChatFormatting.WHITE + "1282 (Invalid Operation)"));
                    Thread.sleep(1000);
                }
                Thread.sleep(5000);
                player.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "OpenGL Error: " + EnumChatFormatting.WHITE + "0 (Here I am.)"));
                player.worldObj.playSoundAtEntity(player, "ambient.cave.cave", 1.0F, 0.5F);
            } catch (Exception e) {}
        }).start();
    }
}