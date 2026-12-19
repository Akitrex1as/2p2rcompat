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
    @Override public String func_71517_b() { return "p2rgen"; }
    @Override public String func_71518_a(ICommandSender sender) { return "/p2rgen <x> <z> <радіус у чанках, до 32>"; }
    @Override public int func_82362_a() { return 4; }

    @Override
    public void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 3) throw new WrongUsageException(func_71518_a(sender));
        int x = func_175755_a(args[0]) >> 4, z = func_175755_a(args[1]) >> 4, r = Math.min(32, func_175755_a(args[2]));
        World w = server.func_71218_a(0);
        int made = 0;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            boolean had = w.func_72863_F().func_191062_e(x + dx, z + dz);
            w.func_72964_e(x + dx, z + dz);
            if (!had) made++;
        }
        sender.func_145747_a(new TextComponentString("Згенеровано нових чанків: " + made + " з " + (2 * r + 1) * (2 * r + 1)));
    }
}
