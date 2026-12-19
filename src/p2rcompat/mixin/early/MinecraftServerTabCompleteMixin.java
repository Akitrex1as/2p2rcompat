package p2rcompat.mixin.early;

import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collections;
import java.util.List;

// Some mod command returns null from getTabCompletions, and the server calls isEmpty on the result without a check
@Mixin(targets = "net.minecraft.server.MinecraftServer", remap = false)
public abstract class MinecraftServerTabCompleteMixin {

    @Redirect(method = "getTabCompletions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/command/ICommandManager;getTabCompletions(Lnet/minecraft/command/ICommandSender;Ljava/lang/String;Lnet/minecraft/util/math/BlockPos;)Ljava/util/List;"))
    private List<String> p2rcompat$ignoreNullCompletions(ICommandManager manager, ICommandSender sender, String input, BlockPos pos) {
        List<String> completions = manager.getTabCompletions(sender, input, pos);
        return completions != null ? completions : Collections.emptyList();
    }
}
