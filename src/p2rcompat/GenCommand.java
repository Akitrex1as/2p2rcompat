package p2rcompat;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

/**
 * /p2rgen <x> <z> <radius> — generates the overworld chunks in a square of radius chunks around block x z, without a
 * player there. For checking the seam of TerrainBlend on a test copy, and for pre-generating an area.
 * Operators and the server console only.
 */
public final class GenCommand extends CommandBase {
    @Override public String getName() { return "p2rgen"; }
    @Override public String getUsage(ICommandSender sender) { return "/p2rgen <x> <z> <радіус у чанках, до 32>"; }
    @Override public int getRequiredPermissionLevel() { return 4; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 3) throw new WrongUsageException(getUsage(sender));
        int x = parseInt(args[0]) >> 4, z = parseInt(args[1]) >> 4, r = Math.min(32, parseInt(args[2]));
        World w = server.getWorld(0);
        int made = 0;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            boolean had = w.getChunkProvider().isChunkGeneratedAt(x + dx, z + dz);
            w.getChunk(x + dx, z + dz);
            if (!had) made++;
        }
        sender.sendMessage(new TextComponentString("Згенеровано нових чанків: " + made + " з " + (2 * r + 1) * (2 * r + 1)));
    }
}
