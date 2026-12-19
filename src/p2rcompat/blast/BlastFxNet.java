package p2rcompat.blast;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Tells clients about a big blast (size FX_MIN and up) so they can hide its crater while it is being made: a dust
 * cloud that stays until the server has finished the blast (its wave, the light pass and the resent sections) and the
 * client has redrawn the chunks, and for the larger ones a flash, a shaking camera and a mushroom cloud (BlastFxClient).
 * START carries the centre, the size and the crater's radius; SETTLED (same id) says the server is done; DONE_AT_ONCE
 * is a START for a blast that needed no wave.
 */
public final class BlastFxNet {

    /** Blasts from this size up get effects (Fun TNT 8 and up; vanilla TNT is 4 and has its own puff). */
    public static final float FX_MIN = 8.0F;
    static final byte START = 0, SETTLED = 1, DONE_AT_ONCE = 2;

    private static SimpleNetworkWrapper channel;
    private static int nextId;

    private BlastFxNet() {
    }

    public static void init() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel("p2rblast");
        channel.registerMessage(Handler.class, Msg.class, 0, Side.CLIENT);
    }

    /** How far away players get told: far enough to see the cloud over the horizon of a 16-chunk view. */
    private static double reach(float radius) {
        return Math.max(320.0, radius * 24.0);
    }

    /** A blast went off; returns its id for SETTLED. */
    static int start(World world, double x, double y, double z, float size, float radius, boolean waved) {
        int id = ++nextId;
        send(world, new Msg(waved ? START : DONE_AT_ONCE, id, x, y, z, size, radius));
        return id;
    }

    static void settled(World world, int id, double x, double y, double z, float size, float radius) {
        send(world, new Msg(SETTLED, id, x, y, z, size, radius));
    }

    private static void send(World world, Msg m) {
        if (channel == null) return;
        double r = reach(m.radius);
        for (EntityPlayer p : world.playerEntities) {
            if (p instanceof EntityPlayerMP && p.getDistanceSq(m.x, m.y, m.z) < r * r) {
                channel.sendTo(m, (EntityPlayerMP) p);
            }
        }
    }

    public static final class Msg implements IMessage {
        byte kind;
        int id;
        double x, y, z;
        float size, radius;

        public Msg() {
        }

        Msg(byte kind, int id, double x, double y, double z, float size, float radius) {
            this.kind = kind;
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
            this.size = size;
            this.radius = radius;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            kind = buf.readByte();
            id = buf.readInt();
            x = buf.readDouble();
            y = buf.readDouble();
            z = buf.readDouble();
            size = buf.readFloat();
            radius = buf.readFloat();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeByte(kind);
            buf.writeInt(id);
            buf.writeDouble(x);
            buf.writeDouble(y);
            buf.writeDouble(z);
            buf.writeFloat(size);
            buf.writeFloat(radius);
        }
    }

    public static final class Handler implements IMessageHandler<Msg, IMessage> {
        @Override
        public IMessage onMessage(Msg m, MessageContext ctx) {
            // client classes only from here on, and only on the client
            BlastFxClient.receive(m.kind, m.id, m.x, m.y, m.z, m.size, m.radius);
            return null;
        }
    }
}
