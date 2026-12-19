package p2rcompat;

public final class TimeCommand {
   private static volatile boolean running;

   private TimeCommand() {
   }

   public static boolean running() {
      return running;
   }

   public static void set(boolean var0) {
      running = var0;
   }
}
