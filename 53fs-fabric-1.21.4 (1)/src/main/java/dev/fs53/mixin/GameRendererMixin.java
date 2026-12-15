package dev.fs53.mixin;
import dev.fs53.Config;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public class GameRendererMixin {
  @Inject(method="findCrosshairTarget", at=@At("RETURN"), cancellable=true)
  private void fs53$through(Entity cam, double blockRange, double entityRange, float delta, CallbackInfoReturnable<HitResult> ci) {
    MinecraftClient mc = MinecraftClient.getInstance();
    if (mc.player == null || !(ci.getReturnValue() instanceof EntityHitResult e) || !(e.getEntity() instanceof PlayerEntity)) return;
    if (!(cam.raycast(blockRange, delta, false) instanceof BlockHitResult b) || b.getType() == HitResult.Type.MISS) return;
    BlockState s = mc.world.getBlockState(b.getBlockPos());
    if (match(mc, s, Config.COBWEB, Blocks.COBWEB) || match(mc, s, Config.OBSIDIAN, Blocks.OBSIDIAN)) ci.setReturnValue(b);
  }
  private static boolean match(MinecraftClient mc, BlockState s, Config.Module m, Block block) {
    if (!m.on) return false;
    var h = mc.player.getMainHandStack();
    if (m.opt && (h.isOf(Items.STICK) || h.isIn(ItemTags.SWORDS))) return false;
    return (s.isOf(block) || mc.player.getMainHandStack().isOf(block.asItem()) || mc.player.getOffHandStack().isOf(block.asItem()));
  }
}
