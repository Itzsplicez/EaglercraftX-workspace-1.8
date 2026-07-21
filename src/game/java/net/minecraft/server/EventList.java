package net.minecraft.server;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.EaglercraftUUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.effect.EntityLightningBolt;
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
    private static final int INTERVAL = 1000;

    public static void onServerTick(EntityPlayerMP player) {
        if (!FakePlayerEvents.isNullActive()) {
            playerTickCounters.remove(player.getUniqueID());
            nextEventThreshold.remove(player.getUniqueID());
            return;
        }

        EaglercraftUUID id = player.getUniqueID();
        int currentTicks = playerTickCounters.getOrDefault(id, 0) + 1;
        int threshold = nextEventThreshold.computeIfAbsent(id, k -> 1200 + random.nextInt(1201));

        if (currentTicks >= threshold) {
            triggerRandomEvent(player, -1);
            playerTickCounters.put(id, 0);
            nextEventThreshold.put(id, 1200 + random.nextInt(1201));
        } else {
            playerTickCounters.put(id, currentTicks);
        }
    }

    public static void removePlayer(EntityPlayerMP player) {
        EaglercraftUUID id = player.getUniqueID();
        playerTickCounters.remove(id);
        nextEventThreshold.remove(id);
        playerAchievements.remove(id);
    }

    public static void triggerRandomEvent(final EntityPlayerMP player, int forceEvent) {
        int event = (forceEvent != -1) ? forceEvent : random.nextInt(15);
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