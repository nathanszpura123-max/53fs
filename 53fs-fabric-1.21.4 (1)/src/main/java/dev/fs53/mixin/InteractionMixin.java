package dev.fs53.mixin;
import dev.fs53.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
  @Inject(method = "attackEntity", at = @At("HEAD"))
  private void fs53$pre(PlayerEntity p, Entity t, CallbackInfo ci) {
    if (Config.KNOCK.on && t instanceof PlayerEntity) send(p, p.getYaw() + Config.KNOCK.val);
  }
  @Inject(method = "attackEntity", at = @At("RETURN"))
  private void fs53$post(PlayerEntity p, Entity t, CallbackInfo ci) {
    if (Config.KNOCK.on && t instanceof PlayerEntity) send(p, p.getYaw());
  }
  private static void send(PlayerEntity p, float yaw) {
    var net = MinecraftClient.getInstance().getNetworkHandler();
    if (net != null) net.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, p.getPitch(), p.isOnGround(), p.horizontalCollision));
  }
}
