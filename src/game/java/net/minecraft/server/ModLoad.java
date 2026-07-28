package net.minecraft.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class ModLoad {

    public static void onPlayerJoin(EntityPlayerMP player) {
        if (player == null) return;

        player.addChatMessage(new ChatComponentText("§f--------------------------------------------------"));
        player.addChatMessage(new ChatComponentText("§f"));
        player.addChatMessage(new ChatComponentText("§cWebForgeX§f mods loaded:"));
        player.addChatMessage(new ChatComponentText("§fTotal: §a1"));
        player.addChatMessage(new ChatComponentText("§fThe Broken Script 1.10.1"));
        player.addChatMessage(new ChatComponentText("§f"));
        player.addChatMessage(new ChatComponentText("§f--------------------------------------------------"));
    }
}