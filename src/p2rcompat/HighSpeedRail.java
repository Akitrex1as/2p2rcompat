package p2rcompat;

public final class HighSpeedRail {
    private HighSpeedRail() {
    }

    public static boolean is(Object block) {
        return block.getClass().getName().equals("info.u_team.useful_railroads.block.BlockRailHighSpeed");
    }
}
