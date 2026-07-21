package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.EventList;

public class CommandEvent extends CommandBase {

    @Override
    public String getCommandName() {
        return "event";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/event <id>";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws WrongUsageException, NumberInvalidException {
        if (sender instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) sender;
            int eventId = args.length > 0 ? parseInt(args[0]) : -1;
            EventList.triggerRandomEvent(player, eventId);
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}