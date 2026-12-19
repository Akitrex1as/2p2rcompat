package p2rcompat.mixin;

import com.kamesuta.mc.signpic.http.upload.UploadCallback;
import com.kamesuta.mc.signpic.http.upload.UploadRequest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.signpic.PicStore;

/**
 * SignPicture's "Upload" button sends a picture from the computer to Gyazo or Imgur with built-in keys that no longer
 * work ("Bad Response"). Send the file to the 2P2R picture store on the game server instead.
 */
@Mixin(targets = "com.kamesuta.mc.signpic.http.upload.UploadApiUtil", remap = false)
public abstract class SignPicUploadMixin {

    @Inject(method = "upload(Lcom/kamesuta/mc/signpic/http/upload/UploadRequest;Lcom/kamesuta/mc/signpic/http/upload/UploadCallback;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$uploadToServer(UploadRequest request, UploadCallback onDone, CallbackInfoReturnable<Boolean> cir) {
        PicStore.send("Вивантажую картинку на сервер...", "Картинку вивантажено: ", "/upload", "application/octet-stream",
                () -> PicStore.readAll(request.getStream()),
                link -> {
                    if (link != null && onDone != null) {
                        onDone.onDone(link);
                    }
                });
        cir.setReturnValue(true);
    }
}
