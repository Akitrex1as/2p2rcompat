package p2rcompat.mixin;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.kamesuta.mc.signpic.http.shortening.ShorteningRequest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.signpic.PicStore;

/**
 * SignPicture shortens links that do not fit on a sign through goo.gl or bit.ly, both long dead. Instead the long link
 * goes to the 2P2R picture store on the game server: it downloads the image once, keeps it, and answers with a short
 * link like 46.172.141.160:25580/1a2b3c4d.png. This also keeps Discord images, whose links expire after about a day.
 */
@Mixin(targets = "com.kamesuta.mc.signpic.http.shortening.ShortenerApiUtil", remap = false)
public abstract class SignPicHostMixin {

    @Inject(method = "shortening(Lcom/kamesuta/mc/signpic/http/shortening/ShorteningRequest;Ljava/lang/Runnable;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$storeOnServer(ShorteningRequest request, Runnable onDone, CallbackInfoReturnable<Boolean> cir) {
        final String longUrl = request.getLongURL();
        PicStore.send("Зберігаю картинку на сервері...", "Картинку збережено: ", "/add",
                "application/x-www-form-urlencoded; charset=utf-8",
                () -> ("url=" + URLEncoder.encode(longUrl, "UTF-8")).getBytes(StandardCharsets.UTF_8),
                link -> {
                    if (onDone != null) {
                        onDone.run();
                    }
                });
        cir.setReturnValue(true);
    }
}
