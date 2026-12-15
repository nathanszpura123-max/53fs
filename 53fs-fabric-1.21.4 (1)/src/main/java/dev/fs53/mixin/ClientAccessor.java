package dev.fs53.mixin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(MinecraftClient.class)
public interface ClientAccessor {
  @Accessor("itemUseCooldown") int fs53$cooldown();
  @Accessor("itemUseCooldown") void fs53$setCooldown(int v);
}
