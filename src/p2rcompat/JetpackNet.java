package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * The flying client tells the server the jetpack's state (off, drive running, or gliding on the wings with the battery
 * empty) and the power the drive draws or gives back (the client moves its own player, so only it knows the force and
 * the power): at once when the state changes, and every half second in between with the average power of those ticks, so a
 * flight costs two small packets a second. The server turns GalaxySpace's "activated" state on and off (the flame other
 * players see), keeps fall damage off while flying or gliding, drains or recharges the battery by that power, and applies the
 * damage of a hard landing (walls are CollisionDamage's).
 *
 * <p>A crash (the speed a block took away in one tick) over CRASH_SAFE breaks the drive's field open, and the battery
 * lets go at once. Severity grows from nothing at CRASH_SAFE to 1 at CRASH_FULL (cruise speed); charge is the battery's
 * share left. With chance = severity x charge the drive explodes: the jetpack is gone, blocks are broken as by TNT
 * (strength 1 to 4, a TNT block at the worst) and the wearer, with the battery on the back, takes 75 % to 125 % of the
 * full health straight through the armour (potions and absorption still help): nearly dead or dead. Otherwise the
 * field just collapses: the charge drops to nothing, and the wearer takes the crash's own damage (CollisionDamage for
 * walls, the landing damage here). A full battery is 100000 gJ = 20.9 MJ, about 5 kg of TNT. At 30 m/s with a full
 * battery: an explosion half the time; under 20 m/s, or with an empty battery, never.
 */
public final class JetpackNet {

    /**
     * Battery units a tick per kW the drive draws (1 unit = 209 J). Hovering on Earth draws 20.9 kW (see
     * JetpackPhysics.power), 5 units a tick as GalaxySpace's own jetpack: the 100000 units last 17 minutes of hover.
     */
    static final float DRAIN_PER_KW = 0.2395F;
    /** Most a client may report (kW): the overload limit is 60 kW; and most it may recharge, the 10 kW of recovery. */
    static final float MAX_KW = 100.0F;
    static final float MIN_KW = -10.0F;
    /** Landing speed (m/s) below which nothing happens, as CollisionDamage does for walls: 4 damage points per m/s above. */
    static final float SAFE_SPEED = 12.0F;
    /** Crash speeds (m/s): below CRASH_SAFE the field holds; at CRASH_FULL (cruise speed) the severity is full. */
    static final float CRASH_SAFE = 20.0F;
    static final float CRASH_FULL = 40.0F;
    /** Vanilla TNT's blast strength: the most a crash lets out; the least is 1. */
    static final float TNT = 4.0F;
    /** The wearer's damage from an exploding drive, as a share of full health: from this, plus up to 0.5 more. */
    static final float WEARER_HURT = 0.75F;
    /** Death message "death.attack.p2rcompat_jetpack"; through armour, counts as an explosion. */
    private static final DamageSource JETPACK_BLAST = new DamageSource("p2rcompat_jetpack") {
        {
            func_76348_h();
            func_94540_d();
        }
    };

    private static SimpleNetworkWrapper channel;

    private JetpackNet() {
    }

    public static void init() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel("p2rjetpack");
        channel.registerMessage(Handler.class, Msg.class, 0, Side.SERVER);
    }

    static void send(int state, float kw, int ticks, float impact, float crash) {
        if (channel != null) {
            channel.sendToServer(new Msg(state, kw, ticks, impact, crash));
        }
    }

    public static final class Msg implements IMessage {
        /** JetpackFlight.OFF, ENGINE or GLIDE. */
        int state;
        float power;
        int ticks;
        float impact;
        /** Speed a block took away in one tick (m/s), any direction; 0 when there was no crash. */
        float crash;

        public Msg() {
        }

        Msg(int state, float power, int ticks, float impact, float crash) {
            this.state = state;
            this.power = power;
            this.ticks = ticks;
            this.impact = impact;
            this.crash = crash;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            state = buf.readUnsignedByte();
            power = buf.readFloat();
            ticks = buf.readUnsignedByte();
            impact = buf.readFloat();
            crash = buf.readFloat();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeByte(state);
            buf.writeFloat(power);
            buf.writeByte(ticks);
            buf.writeFloat(impact);
            buf.writeFloat(crash);
        }
    }

    public static final class Handler implements IMessageHandler<Msg, IMessage> {
        @Override
        public IMessage onMessage(Msg msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
            if (player != null) {
                player.func_184102_h().func_152344_a(() -> apply(player, msg));
            }
            return null;
        }
    }

    private static void apply(EntityPlayerMP player, Msg msg) {
        float kw = Math.max(MIN_KW, Math.min(MAX_KW, msg.power));
        // the client reports every 10 ticks; more than 20 in one report is not believed
        int ticks = Math.max(0, Math.min(20, msg.ticks));
        ItemStack chest = player.func_184582_a(EntityEquipmentSlot.CHEST);
        if (msg.crash > CRASH_SAFE && msg.crash < 200.0F) {
            crash(player, chest, msg.crash);
        }
        if (chest != null && !chest.func_190926_b() && chest.func_77973_b() instanceof IJetpackArmor) {
            IJetpackArmor jetpack = (IJetpackArmor) chest.func_77973_b();
            boolean engine = msg.state == JetpackFlight.ENGINE && jetpack.canFly(chest, player);
            if (jetpack.isActivated(chest) != engine) {
                jetpack.switchState(chest, engine);
            }
            if (engine || msg.state == JetpackFlight.GLIDE) {
                player.field_70143_R = 0.0F;
            }
            if (kw != 0.0F && ticks > 0 && chest.func_77973_b() instanceof IItemElectric) {
                IItemElectric battery = (IItemElectric) chest.func_77973_b();
                if (kw > 0.0F) {
                    battery.discharge(chest, DRAIN_PER_KW * kw * ticks, true);
                } else {
                    // sinking and braking give some energy back, as regenerative braking does
                    battery.recharge(chest, DRAIN_PER_KW * -kw * ticks, true);
                }
            }
        }
        if (msg.impact > SAFE_SPEED && msg.impact < 200.0F && !player.field_70128_L) {
            float damage = Math.round((msg.impact - SAFE_SPEED) * 4.0F) / 4.0F;
            player.func_70097_a(DamageSource.field_76379_h, damage);
        }
    }

    /** A crash at this speed (m/s): the drive's field breaks open (see the class comment). */
    private static void crash(EntityPlayerMP player, ItemStack chest, float speed) {
        if (chest == null || chest.func_190926_b() || !(chest.func_77973_b() instanceof IJetpackArmor)
                || !(chest.func_77973_b() instanceof IItemElectric)) {
            return;
        }
        IItemElectric battery = (IItemElectric) chest.func_77973_b();
        float max = battery.getMaxElectricityStored(chest);
        float stored = battery.getElectricityStored(chest);
        if (max <= 0.0F || stored <= 0.0F) {
            return;
        }
        float charge = Math.min(1.0F, stored / max);
        float severity = Math.min(1.0F, (speed - CRASH_SAFE) / (CRASH_FULL - CRASH_SAFE));
        float risk = severity * charge;
        // the field collapses either way: the whole charge is gone
        battery.discharge(chest, stored, true);
        IJetpackArmor jetpack = (IJetpackArmor) chest.func_77973_b();
        if (jetpack.isActivated(chest)) {
            jetpack.switchState(chest, false);
        }
        if (player.field_70170_p.field_73012_v.nextFloat() >= risk) {
            return;
        }
        // the drive explodes: the jetpack is gone, the blast breaks blocks and hurts everyone near (the wearer is
        // the exploder, so the blast itself passes over them: their wound is the battery on their back, below)
        player.func_184201_a(EntityEquipmentSlot.CHEST, ItemStack.field_190927_a);
        player.field_70170_p.func_72885_a(player, player.field_70165_t, player.field_70163_u + 0.9,
                player.field_70161_v, 1.0F + (TNT - 1.0F) * risk, false, true);
        player.func_70097_a(JETPACK_BLAST, player.func_110138_aP() * (WEARER_HURT + 0.5F * risk));
    }
}
