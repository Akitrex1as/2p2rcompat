package p2rcompat;

/** True while the /time command runs (see CommandTimeFlagMixin and WorldEngineTimeMixin). */
public final class TimeCommand {

    private static volatile boolean running;

    private TimeCommand() {
    }

    public static boolean running() {
        return running;
    }

    public static void set(boolean value) {
        running = value;
    }
}
