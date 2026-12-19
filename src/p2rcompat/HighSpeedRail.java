package p2rcompat;

/**
 * Recognises the high-speed rail of Useful Railroads by the name of its class, so 2P2Rcompat needs nothing from that mod.
 */
public final class HighSpeedRail {

    private HighSpeedRail() {
    }

    public static boolean is(Object block) {
        return block.getClass().getName().equals("info.u_team.useful_railroads.block.BlockRailHighSpeed");
    }
}
