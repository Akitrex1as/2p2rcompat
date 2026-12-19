package p2rcompat.ruins;

import java.util.Random;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

/**
 * /p2rruin <outpost|crash|bunker|ship|satellite|all> [world] — builds the space ruins right where you stand, to look at them in a
 * creative test world. [world] picks whose stone to use (europa, titan, pluto, ...); by default the current world's,
 * or Europa's elsewhere. "all" builds all five side by side, 28 blocks apart. Operators / cheats only.
 */
public final class RuinCommand extends CommandBase {

    @Override public String getName() { return "p2rruin"; }
    @Override public String getUsage(ICommandSender sender) { return "/p2rruin <outpost|crash|bunker|ship|satellite|all> [europa|ganymede|callisto|titan|enceladus|miranda|triton|pluto|haumea|proxima|tauceti]"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) throw new WrongUsageException(getUsage(sender));
        World world = sender.getEntityWorld();
        Integer dim = args.length > 1 ? SpaceRuins.WORLDS.get(args[1].toLowerCase()) : Integer.valueOf(world.provider.getDimension());
        if (args.length > 1 && dim == null) throw new WrongUsageException(getUsage(sender));
        int kind = -1;
        for (int i = 0; i < SpaceRuins.KINDS.length; i++) if (SpaceRuins.KINDS[i].equalsIgnoreCase(args[0])) kind = i;
        if (kind < 0 && !"all".equalsIgnoreCase(args[0])) throw new WrongUsageException(getUsage(sender));
        BlockPos p = sender.getPosition();
        Random r = new Random();
        int built = 0;
        for (int k = 0; k < SpaceRuins.KINDS.length; k++) {
            if (kind >= 0 && k != kind) continue;
            int dx = kind >= 0 ? 2 : 2 + k * 28;               // all: side by side along x, 28 apart
            if (SpaceRuins.build(world, r, k, p.getX() + dx, p.getY(), p.getZ() + 2, dim)) built++;
        }
        sender.sendMessage(new TextComponentString(built > 0
                ? "Збудовано руїн: " + built + " (камінь і метал світу " + dim + ")"
                : "Не вдалося: немає потрібних блоків Galacticraft чи GalaxySpace"));
    }
}
