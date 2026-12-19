package p2rcompat;

import java.util.HashMap;
import java.util.Map;

public final class DeepSky {
   private static final Map<Integer, String[]> VISIBLE = new HashMap<>();

   private DeepSky() {
   }

   public static String[] visibleFrom(int var0) {
      return VISIBLE.get(var0);
   }

   static {
      String[] var0 = new String[]{"proxima_b", "centauri_b"};
      VISIBLE.put(-1008, var0);
      VISIBLE.put(-1009, var0);
      VISIBLE.put(-1023, var0);
      VISIBLE.put(-1025, new String[]{"tauceti_f"});
   }
}
