package p2rcompat.missile;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * The «Пуск» tab's traffic. ToClient: what the station sees (its missiles, its energy, the bodies their tiers reach,
 * the answer to the last order); the client opens or refreshes ControlGui with it. ToServer: an order (set a target,
 * launch, refresh, switch tabs); the server checks everything again and answers with a fresh ToClient. ThreatList:
 * the missiles in the air, for the radar screens (Threats).
 */
public final class MissileNet {

    private MissileNet() {
    }

    /** One missile as the station shows it. */
    public static final class Entry {
        public int id, tier, fuel, capacity, need, energy, dim, x, z;
        public boolean hasTarget, launched;
        public String warhead = "";
    }

    /** A body a target can be on; minTier: the lowest missile tier that reaches it. */
    public static final class Body {
        public int dim, minTier;
        public String key = "";
    }

    public static final class ToClient implements IMessage {
        public long pos;
        public int here;
        /** Energy stored in the station, gJ; -1 if it keeps none. */
        public int power = -1;
        public String status = "";
        public List<String> args = new ArrayList<>();
        public List<Entry> missiles = new ArrayList<>();
        public List<Body> bodies = new ArrayList<>();

        @Override
        public void fromBytes(ByteBuf buf) {
            pos = buf.readLong();
            here = buf.readInt();
            power = buf.readInt();
            status = ByteBufUtils.readUTF8String(buf);
            int n = buf.readByte();
            for (int i = 0; i < n; i++) args.add(ByteBufUtils.readUTF8String(buf));
            n = buf.readShort();
            for (int i = 0; i < n; i++) {
                Entry e = new Entry();
                e.id = buf.readInt();
                e.tier = buf.readByte();
                e.fuel = buf.readInt();
                e.capacity = buf.readInt();
                e.need = buf.readInt();
                e.energy = buf.readInt();
                e.hasTarget = buf.readBoolean();
                e.launched = buf.readBoolean();
                e.dim = buf.readInt();
                e.x = buf.readInt();
                e.z = buf.readInt();
                e.warhead = ByteBufUtils.readUTF8String(buf);
                missiles.add(e);
            }
            n = buf.readShort();
            for (int i = 0; i < n; i++) {
                Body b = new Body();
                b.dim = buf.readInt();
                b.minTier = buf.readByte();
                b.key = ByteBufUtils.readUTF8String(buf);
                bodies.add(b);
            }
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(pos);
            buf.writeInt(here);
            buf.writeInt(power);
            ByteBufUtils.writeUTF8String(buf, status);
            buf.writeByte(args.size());
            for (String a : args) ByteBufUtils.writeUTF8String(buf, a);
            buf.writeShort(missiles.size());
            for (Entry e : missiles) {
                buf.writeInt(e.id);
                buf.writeByte(e.tier);
                buf.writeInt(e.fuel);
                buf.writeInt(e.capacity);
                buf.writeInt(e.need);
                buf.writeInt(e.energy);
                buf.writeBoolean(e.hasTarget);
                buf.writeBoolean(e.launched);
                buf.writeInt(e.dim);
                buf.writeInt(e.x);
                buf.writeInt(e.z);
                ByteBufUtils.writeUTF8String(buf, e.warhead);
            }
            buf.writeShort(bodies.size());
            for (Body b : bodies) {
                buf.writeInt(b.dim);
                buf.writeByte(b.minTier);
                ByteBufUtils.writeUTF8String(buf, b.key);
            }
        }
    }

    public static final class ToServer implements IMessage {
        public static final byte TARGET = 0, LAUNCH = 1, REFRESH = 2, OPEN = 3, MISSIONS = 4, LOCATOR = 5;
        public byte kind;
        public long pos;
        public int id, dim, x, z;

        public ToServer() {
        }

        public ToServer(byte kind, long pos, int id, int dim, int x, int z) {
            this.kind = kind;
            this.pos = pos;
            this.id = id;
            this.dim = dim;
            this.x = x;
            this.z = z;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            kind = buf.readByte();
            pos = buf.readLong();
            id = buf.readInt();
            dim = buf.readInt();
            x = buf.readInt();
            z = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeByte(kind);
            buf.writeLong(pos);
            buf.writeInt(id);
            buf.writeInt(dim);
            buf.writeInt(x);
            buf.writeInt(z);
        }
    }

    public static final class ServerHandler implements IMessageHandler<ToServer, IMessage> {
        @Override
        public IMessage onMessage(ToServer m, MessageContext ctx) {
            net.minecraft.entity.player.EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
            player.func_71121_q().func_152344_a(() -> Control.request(player, m));
            return null;
        }
    }

    public static final class ClientHandler implements IMessageHandler<ToClient, IMessage> {
        @Override
        public IMessage onMessage(ToClient m, MessageContext ctx) {
            ControlGui.receive(m);
            return null;
        }
    }

    /** Missiles in the air: {dim, x, z} of each target, for the display screen maps (Threats). */
    public static final class ThreatList implements IMessage {
        final List<int[]> list = new ArrayList<>();

        public ThreatList() {
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            int n = Math.min(buf.readInt(), 256);
            for (int i = 0; i < n; i++) list.add(new int[] {buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()});
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(list.size());
            for (int[] t : list) {
                buf.writeInt(t[0]);
                buf.writeInt(t[1]);
                buf.writeInt(t[2]);
                buf.writeInt(t[3]);
            }
        }
    }

    public static final class ThreatHandler implements IMessageHandler<ThreatList, IMessage> {
        @Override
        public IMessage onMessage(ThreatList m, MessageContext ctx) {
            Threats.clientReceived = System.currentTimeMillis();
            Threats.client = m.list;
            return null;
        }
    }
}
